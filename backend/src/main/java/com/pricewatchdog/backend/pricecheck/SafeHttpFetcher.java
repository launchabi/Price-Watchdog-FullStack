package com.pricewatchdog.backend.pricecheck;

import com.pricewatchdog.backend.exception.HttpStatusException;
import com.pricewatchdog.backend.exception.UnsafeUrlException;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.InputStream;
import java.net.InetAddress;
import java.net.URI;
import java.net.UnknownHostException;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Set;

/**
 * The only place in the app that downloads user-supplied URLs.
 * Every request (including every redirect hop) is checked by validate() first.
 */
@Component
public class SafeHttpFetcher {

    private static final int MAX_REDIRECTS = 3;
    private static final int MAX_BYTES = 2 * 1024 * 1024; // 2 MB
    private static final Duration CONNECT_TIMEOUT = Duration.ofSeconds(5);
    private static final Duration REQUEST_TIMEOUT = Duration.ofSeconds(10);
    private static final String USER_AGENT = "PriceWatchdog/1.0";
    private static final Set<Integer> REDIRECT_CODES = Set.of(301, 302, 303, 307, 308);

    // Built once and reused. Redirects are NEVER followed automatically,
    // so we can re-validate each redirect target ourselves.
    private final HttpClient client = HttpClient.newBuilder()
            .connectTimeout(CONNECT_TIMEOUT)
            .followRedirects(HttpClient.Redirect.NEVER)
            .build();

    public String fetchHtml(URI uri) {
        URI current = uri;

        // 1 original request + up to MAX_REDIRECTS redirects
        for (int attempt = 0; attempt <= MAX_REDIRECTS; attempt++) {
            validate(current);

            HttpRequest request = HttpRequest.newBuilder(current)
                    .timeout(REQUEST_TIMEOUT)
                    .header("User-Agent", USER_AGENT)
                    .GET()
                    .build();

            HttpResponse<InputStream> response = send(request);
            int status = response.statusCode();

            try (InputStream body = response.body()) {
                if (REDIRECT_CODES.contains(status)) {
                    String location = response.headers().firstValue("Location")
                            .orElseThrow(() -> new UnsafeUrlException("Redirect without Location header"));
                    current = current.resolve(location); // handles relative redirects like "/item/2"
                    continue; // loop back around -> validate() the new URL
                }

                if (status != 200) {
                    throw new HttpStatusException(status, current.getHost());
                }

                byte[] bytes = body.readNBytes(MAX_BYTES);
                return new String(bytes, StandardCharsets.UTF_8);
            } catch (IOException e) {
                throw new IllegalStateException("Failed reading response from " + current.getHost(), e);
            }
        }

        throw new UnsafeUrlException("Too many redirects (max " + MAX_REDIRECTS + ")");
    }

    private HttpResponse<InputStream> send(HttpRequest request) {
        try {
            return client.send(request, HttpResponse.BodyHandlers.ofInputStream());
        } catch (IOException e) {
            throw new IllegalStateException("Request failed for " + request.uri().getHost(), e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt(); // keep the shutdown signal for the scheduler thread
            throw new IllegalStateException("Interrupted while fetching " + request.uri().getHost(), e);
        }
    }

    // TODO C5c: implement the SSRF checks (you're writing this one):
    //  1. scheme must be http or https
    //  2. host must not be null
    //  3. resolve ALL addresses with InetAddress.getAllByName(host) and reject if ANY is
    //     loopback, any-local, site-local, link-local, or multicast
    // TODO (known MVP limitation): DNS rebinding - the host is resolved here and again by HttpClient.
    private void validate(URI uri) {

        String scheme = uri.getScheme();

        // checks to make sure that the URL passed in by user is http or https
        if(!"http".equalsIgnoreCase(scheme) && !"https".equalsIgnoreCase(scheme) && !"".equalsIgnoreCase(scheme) ){
            throw new UnsafeUrlException("This is not a valid URL. Needs to start with http or https.");
        }

        String host = uri.getHost();

        if(host == null){
            throw new UnsafeUrlException("This is not a valid URL. Needs to have a domain name");
        }

        try{
            InetAddress[] addresses = InetAddress.getAllByName(host);

            for(InetAddress addr: addresses){
                if(addr.isAnyLocalAddress())
                    throw new UnsafeUrlException("Local Address. Could not resolve host");

                if(addr.isLoopbackAddress())
                    throw new UnsafeUrlException("Loopback Address. Could not resolve host");

                if(addr.isSiteLocalAddress())
                    throw new UnsafeUrlException("Site Local Address not allowed. Could not resolve host");

                if(addr.isLinkLocalAddress())
                    throw new UnsafeUrlException("Link Local Address not allowed. Could not resolve host");

                if(addr.isMulticastAddress())
                    throw new UnsafeUrlException("Multi Cast Address not allowed. Could not resolve host.");

                byte[] bytes = addr.getAddress();

                if(bytes.length == 16 && (bytes[0] & 0xFE) == 0xFC){
                    throw new UnsafeUrlException("IPv6 Private Addresses are not allowed.");
                }
            }
        } catch (UnknownHostException ex){
            throw new UnsafeUrlException("Could not resolve host.");
        }

    }
}

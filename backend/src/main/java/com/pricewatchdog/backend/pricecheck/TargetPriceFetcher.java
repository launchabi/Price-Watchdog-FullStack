package com.pricewatchdog.backend.pricecheck;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import tools.jackson.databind.JsonNode;

import java.math.BigDecimal;
import java.net.URI;
import java.util.Map;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Component
@RequiredArgsConstructor
public class TargetPriceFetcher implements PriceFetcher {

    // take id from product url
    private static final Pattern TCIN = Pattern.compile("/A-(\\d+)(?:[/?]|$)");

    private final SerpApiClient serpApi;

    @Override
    public boolean supports(URI uri) {
        String host = uri.getHost();
        if (host == null) return false;
        host = host.toLowerCase();
        boolean isTarget = host.equals("target.com") || host.endsWith(".target.com");
        return isTarget && extractTcin(uri).isPresent();
    }

    @Override
    public Optional<BigDecimal> fetchPrice(URI uri) {
        String tcin = extractTcin(uri).orElseThrow();
        JsonNode root = serpApi.search(Map.of("engine", "target_product", "tcin", tcin));
        return parsePrice(root);
    }

    static Optional<String> extractTcin(URI uri) {
        String path = uri.getRawPath();
        if (path == null) return Optional.empty();
        Matcher m = TCIN.matcher(path);
        return m.find() ? Optional.of(m.group(1)) : Optional.empty();
    }

    static Optional<BigDecimal> parsePrice(JsonNode root) {
        return SerpApiClient.priceAt(root, "product_results", "extracted_price");
    }
}

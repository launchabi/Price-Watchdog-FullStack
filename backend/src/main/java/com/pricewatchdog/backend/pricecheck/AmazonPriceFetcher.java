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
public class AmazonPriceFetcher implements PriceFetcher {

    private static final Pattern ASIN = Pattern.compile(
            "/(?:dp|gp/product|gp/aw/d)/([A-Z0-9]{10})(?:[/?]|$)", Pattern.CASE_INSENSITIVE);

    private final SerpApiClient serpApi;

    @Override
    public boolean supports(URI uri) {
        String host = uri.getHost();
        if (host == null) return false;
        host = host.toLowerCase();
        boolean isAmazon = host.equals("amazon.com") || host.endsWith(".amazon.com");
        return isAmazon && extractAsin(uri).isPresent();
    }

    @Override
    public Optional<BigDecimal> fetchPrice(URI uri) {
        String asin = extractAsin(uri).orElseThrow();
        JsonNode root = serpApi.search(Map.of("engine", "amazon_product", "asin", asin));
        return parsePrice(root);
    }

    static Optional<String> extractAsin(URI uri) {
        String path = uri.getRawPath();
        if (path == null) return Optional.empty();
        Matcher m = ASIN.matcher(path);
        return m.find() ? Optional.of(m.group(1).toUpperCase()) : Optional.empty();
    }

    static Optional<BigDecimal> parsePrice(JsonNode root) {
        return SerpApiClient.priceAt(root, "product_results", "extracted_price");
    }
}

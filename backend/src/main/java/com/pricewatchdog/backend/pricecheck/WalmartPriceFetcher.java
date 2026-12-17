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
public class WalmartPriceFetcher implements PriceFetcher {

    // takes product id from url using regex like ebay
    private static final Pattern ITEM_ID = Pattern.compile("/ip/(?:[^/]+/)?(\\d+)(?:[/?]|$)");

    private final SerpApiClient serpApi;

    @Override
    public boolean supports(URI uri) {
        String host = uri.getHost();
        if (host == null) return false;
        host = host.toLowerCase();
        boolean isWalmart = host.equals("walmart.com") || host.endsWith(".walmart.com");
        return isWalmart && extractItemId(uri).isPresent();
    }

    @Override
    public Optional<BigDecimal> fetchPrice(URI uri) {
        String id = extractItemId(uri).orElseThrow();
        JsonNode root = serpApi.search(Map.of("engine", "walmart_product", "product_id", id));
        return parsePrice(root);
    }

    static Optional<String> extractItemId(URI uri) {
        String path = uri.getRawPath();
        if (path == null) return Optional.empty();
        Matcher m = ITEM_ID.matcher(path);
        return m.find() ? Optional.of(m.group(1)) : Optional.empty();
    }

    static Optional<BigDecimal> parsePrice(JsonNode root) {
        return SerpApiClient.priceAt(root, "product_result", "price_map", "price");
    }
}

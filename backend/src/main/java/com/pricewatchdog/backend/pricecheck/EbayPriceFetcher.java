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
public class EbayPriceFetcher implements PriceFetcher {

    // takes item id from url
    private static final Pattern ITEM_ID = Pattern.compile("/itm/(?:[^/]+/)?(\\d+)(?:[/?]|$)");

    private final SerpApiClient serpApi;

    @Override
    public boolean supports(URI uri) {
        String host = uri.getHost();
        if (host == null) return false;
        host = host.toLowerCase();
        boolean isEbay = host.equals("ebay.com") || host.endsWith(".ebay.com");
        return isEbay && extractItemId(uri).isPresent();
    }

    @Override
    public Optional<BigDecimal> fetchPrice(URI uri) {
        String id = extractItemId(uri).orElseThrow();
        JsonNode root = serpApi.search(Map.of("engine", "ebay_product", "product_id", id));
        return parsePrice(root);
    }

    static Optional<String> extractItemId(URI uri) {
        String path = uri.getRawPath();
        if (path == null) return Optional.empty();
        Matcher m = ITEM_ID.matcher(path);
        return m.find() ? Optional.of(m.group(1)) : Optional.empty();
    }

    static Optional<BigDecimal> parsePrice(JsonNode root) {
        return SerpApiClient.priceAt(root, "product_results", "buy", "buy_it_now", "price", "amount");
    }
}

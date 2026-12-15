package com.pricewatchdog.backend.pricecheck;

import com.pricewatchdog.backend.exception.HttpStatusException;
import com.pricewatchdog.backend.exception.SerpApiUnavailableException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.net.URI;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.Optional;

@Slf4j
@Component
@RequiredArgsConstructor
public class SerpApiClient {

    private static final String BASE_URL = "https://serpapi.com/search.json";

    private final SafeHttpFetcher safeHttpFetcher;
    private final JsonMapper jsonMapper;

    @Value("${app.serpapi.key}")
    private String apiKey;

    /** Runs one SerpApi search, e.g. search(Map.of("engine", "amazon_product", "asin", "B09XS7JWHH")). */
    public JsonNode search(Map<String, String> params) {
        if (apiKey == null || apiKey.isBlank()) {
            throw new SerpApiUnavailableException("SERPAPI_KEY is not set");
        }

        StringBuilder url = new StringBuilder(BASE_URL).append('?');
        params.forEach((name, value) ->
                url.append(encode(name)).append('=').append(encode(value)).append('&'));
        url.append("api_key=").append(encode(apiKey));

        String body;
        try {
            body = safeHttpFetcher.fetchHtml(URI.create(url.toString()));
        } catch (HttpStatusException e) {
            if (e.getStatus() == 401) {
                throw new SerpApiUnavailableException(
                        "SerpApi rejected the API key (401). Check SERPAPI_KEY.");
            }
            if (e.getStatus() == 429) {
                throw new SerpApiUnavailableException("SerpApi search limit reached (429).");
            }
            throw e;
        }

        JsonNode root = jsonMapper.readTree(body);

        if (root.has("error")) {
            String error = root.path("error").asString();
            if (error.toLowerCase().contains("run out of searches")) {
                throw new SerpApiUnavailableException("SerpApi search limit reached: " + error);
            }
            throw new IllegalStateException("SerpApi error: " + error);
        }

        return root;
    }


    public static Optional<BigDecimal> priceAt(JsonNode root, String... path) {
        JsonNode node = root;
        for (String key : path) {
            node = node.path(key);
        }

        BigDecimal price = null;
        if (node.isNumber()) {
            price = node.decimalValue();
        } else if (node.isString()) {
            String cleaned = node.asString().replaceAll("[^0-9.]", "");
            if (!cleaned.isEmpty()) {
                price = new BigDecimal(cleaned);
            }
        }

        if (price == null || price.signum() <= 0) {
            return Optional.empty();
        }
        return Optional.of(price.setScale(2, RoundingMode.HALF_UP));
    }

    private static String encode(String s) {
        return URLEncoder.encode(s, StandardCharsets.UTF_8);
    }
}

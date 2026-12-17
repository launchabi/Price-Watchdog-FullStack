package com.pricewatchdog.backend.pricecheck;

import org.junit.jupiter.api.Test;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

import java.io.InputStream;
import java.math.BigDecimal;
import java.net.URI;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

// Plain unit test: no Spring, no database, no network.
class WalmartPriceFetcherTest {

    private final JsonMapper jsonMapper = JsonMapper.builder().build();

    @Test
    void extractsIdFromProductUrls() {
        assertEquals(Optional.of("123456789"), WalmartPriceFetcher.extractItemId(URI.create("https://www.walmart.com/ip/Some-Item/123456789")));
        assertEquals(Optional.of("987654321"), WalmartPriceFetcher.extractItemId(URI.create("https://www.walmart.com/ip/987654321?athbdg=L1600")));
        assertEquals(Optional.empty(), WalmartPriceFetcher.extractItemId(URI.create("https://www.walmart.com/browse/electronics")));
    }

    @Test
    void supportsOnlyThisStoresProductPages() {
        WalmartPriceFetcher fetcher = new WalmartPriceFetcher(null); // client not needed for supports()
        assertTrue(fetcher.supports(URI.create("https://www.walmart.com/ip/Some-Item/123456789")));
        assertFalse(fetcher.supports(URI.create("https://www.walmart.com/browse/electronics")));
        assertFalse(fetcher.supports(URI.create("https://walmart.com.evil.com/ip/Some-Item/123456789")));
        assertFalse(fetcher.supports(URI.create("https://www.amazon.com/dp/B09XS7JWHH")));
    }

    @Test
    void readsPriceFromSavedSerpApiResponse() throws Exception {
        try (InputStream in = getClass().getResourceAsStream("/serpapi/walmart.json")) {
            assertNotNull(in, "Put a saved SerpApi response at src/test/resources/serpapi/walmart.json");
            JsonNode root = jsonMapper.readTree(in);

            Optional<BigDecimal> price = WalmartPriceFetcher.parsePrice(root);

            assertTrue(price.isPresent(), "No price found in walmart.json");
            assertTrue(price.get().signum() > 0);
            System.out.println("Parsed price from walmart.json: " + price.get());
        }
    }

    @Test
    void missingPriceGivesEmpty() {
        JsonNode root = jsonMapper.readTree("{\"title\": \"No price here\"}");
        assertEquals(Optional.empty(), WalmartPriceFetcher.parsePrice(root));
    }
}

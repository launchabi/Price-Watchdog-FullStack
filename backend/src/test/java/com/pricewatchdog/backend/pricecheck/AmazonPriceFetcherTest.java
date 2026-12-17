package com.pricewatchdog.backend.pricecheck;

import org.junit.jupiter.api.Test;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

import java.io.InputStream;
import java.math.BigDecimal;
import java.net.URI;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

// Plain unit test: no Spring, no database, no network. Runs on a plane.
class AmazonPriceFetcherTest {

    private final JsonMapper jsonMapper = JsonMapper.builder().build();

    @Test
    void extractsAsinFromCommonUrlShapes() {
        assertEquals(Optional.of("B09XS7JWHH"), AmazonPriceFetcher.extractAsin(
                URI.create("https://www.amazon.com/Sony-WH-1000XM5/dp/B09XS7JWHH/ref=sr_1_3?crid=abc")));
        assertEquals(Optional.of("B00FLYWNYQ"), AmazonPriceFetcher.extractAsin(
                URI.create("https://www.amazon.com/gp/product/B00FLYWNYQ")));
        assertEquals(Optional.empty(), AmazonPriceFetcher.extractAsin(
                URI.create("https://www.amazon.com/s?k=headphones")));
    }

    @Test
    void supportsOnlyAmazonProductPages() {
        AmazonPriceFetcher fetcher = new AmazonPriceFetcher(null); // client not needed for supports()
        assertTrue(fetcher.supports(URI.create("https://www.amazon.com/dp/B09XS7JWHH")));
        assertFalse(fetcher.supports(URI.create("https://www.amazon.com/s?k=headphones")));
        assertFalse(fetcher.supports(URI.create("https://amazon.com.evil.com/dp/B09XS7JWHH")));
        assertFalse(fetcher.supports(URI.create("https://books.toscrape.com/")));
    }

    @Test
    void readsPriceFromSavedSerpApiResponse() throws Exception {
        try (InputStream in = getClass().getResourceAsStream("/serpapi/amazon.json")) {
            assertNotNull(in, "Put a saved SerpApi response at src/test/resources/serpapi/amazon.json");
            JsonNode root = jsonMapper.readTree(in);

            Optional<BigDecimal> price = AmazonPriceFetcher.parsePrice(root);

            assertTrue(price.isPresent(), "No price found at product_results.extracted_price");
            assertTrue(price.get().signum() > 0);
            System.out.println("Parsed Amazon price: " + price.get());
        }
    }

    @Test
    void missingPriceGivesEmpty() {
        JsonNode root = jsonMapper.readTree("{\"product_results\": {\"title\": \"No price\"}}");
        assertEquals(Optional.empty(), AmazonPriceFetcher.parsePrice(root));
    }

    @Test
    void stringPriceIsCleanedUp() {
        JsonNode root = jsonMapper.readTree("{\"product_results\": {\"extracted_price\": \"$1,299.5\"}}");
        assertEquals(Optional.of(new BigDecimal("1299.50")), AmazonPriceFetcher.parsePrice(root));
    }
}

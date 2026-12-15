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
class TargetPriceFetcherTest {

    private final JsonMapper jsonMapper = JsonMapper.builder().build();

    @Test
    void extractsIdFromProductUrls() {
        assertEquals(Optional.of("12345678"), TargetPriceFetcher.extractTcin(URI.create("https://www.target.com/p/some-item/-/A-12345678")));
        assertEquals(Optional.of("87654321"), TargetPriceFetcher.extractTcin(URI.create("https://www.target.com/p/other/-/A-87654321?preselect=1")));
        assertEquals(Optional.empty(), TargetPriceFetcher.extractTcin(URI.create("https://www.target.com/c/electronics")));
    }

    @Test
    void supportsOnlyThisStoresProductPages() {
        TargetPriceFetcher fetcher = new TargetPriceFetcher(null); // client not needed for supports()
        assertTrue(fetcher.supports(URI.create("https://www.target.com/p/some-item/-/A-12345678")));
        assertFalse(fetcher.supports(URI.create("https://www.target.com/c/electronics")));
        assertFalse(fetcher.supports(URI.create("https://target.com.evil.com/p/x/-/A-12345678")));
        assertFalse(fetcher.supports(URI.create("https://www.amazon.com/dp/B09XS7JWHH")));
    }

    @Test
    void readsPriceFromSavedSerpApiResponse() throws Exception {
        try (InputStream in = getClass().getResourceAsStream("/serpapi/target.json")) {
            assertNotNull(in, "Put a saved SerpApi response at src/test/resources/serpapi/target.json");
            JsonNode root = jsonMapper.readTree(in);

            Optional<BigDecimal> price = TargetPriceFetcher.parsePrice(root);

            assertTrue(price.isPresent(), "No price found in target.json");
            assertTrue(price.get().signum() > 0);
            System.out.println("Parsed price from target.json: " + price.get());
        }
    }

    @Test
    void missingPriceGivesEmpty() {
        JsonNode root = jsonMapper.readTree("{\"title\": \"No price here\"}");
        assertEquals(Optional.empty(), TargetPriceFetcher.parsePrice(root));
    }
}

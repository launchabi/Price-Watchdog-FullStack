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
class EbayPriceFetcherTest {

    private final JsonMapper jsonMapper = JsonMapper.builder().build();

    @Test
    void extractsIdFromProductUrls() {
        assertEquals(Optional.of("123456789012"), EbayPriceFetcher.extractItemId(URI.create("https://www.ebay.com/itm/123456789012")));
        assertEquals(Optional.of("223344556677"), EbayPriceFetcher.extractItemId(URI.create("https://www.ebay.com/itm/some-title/223344556677?hash=abc")));
        assertEquals(Optional.empty(), EbayPriceFetcher.extractItemId(URI.create("https://www.ebay.com/sch/i.html?_nkw=phone")));
    }

    @Test
    void supportsOnlyThisStoresProductPages() {
        EbayPriceFetcher fetcher = new EbayPriceFetcher(null); // client not needed for supports()
        assertTrue(fetcher.supports(URI.create("https://www.ebay.com/itm/123456789012")));
        assertFalse(fetcher.supports(URI.create("https://www.ebay.com/sch/i.html?_nkw=phone")));
        assertFalse(fetcher.supports(URI.create("https://ebay.com.evil.com/itm/123456789012")));
        assertFalse(fetcher.supports(URI.create("https://www.amazon.com/dp/B09XS7JWHH")));
    }

    @Test
    void readsPriceFromSavedSerpApiResponse() throws Exception {
        try (InputStream in = getClass().getResourceAsStream("/serpapi/ebay.json")) {
            assertNotNull(in, "Put a saved SerpApi response at src/test/resources/serpapi/ebay.json");
            JsonNode root = jsonMapper.readTree(in);

            Optional<BigDecimal> price = EbayPriceFetcher.parsePrice(root);

            assertTrue(price.isPresent(), "No price found in ebay.json");
            assertTrue(price.get().signum() > 0);
            System.out.println("Parsed price from ebay.json: " + price.get());
        }
    }

    @Test
    void missingPriceGivesEmpty() {
        JsonNode root = jsonMapper.readTree("{\"title\": \"No price here\"}");
        assertEquals(Optional.empty(), EbayPriceFetcher.parsePrice(root));
    }
}

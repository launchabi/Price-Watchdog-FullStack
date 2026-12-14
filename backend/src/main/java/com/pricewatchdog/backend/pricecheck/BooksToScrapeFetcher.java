package com.pricewatchdog.backend.pricecheck;

import lombok.RequiredArgsConstructor;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.net.URI;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class BooksToScrapeFetcher implements PriceFetcher{

    private final SafeHttpFetcher safeHttpFetcher;

    @Override
    public boolean supports(URI uri) {
        return "books.toscrape.com".equalsIgnoreCase(uri.getHost());
    }

    @Override
    public Optional<BigDecimal> fetchPrice(URI uri) {
        String html = safeHttpFetcher.fetchHtml(uri);
        Document doc = Jsoup.parse(html, uri.toString());

        // Scoped to .product_main so we don't grab a "related products" price
        Element priceEl = doc.selectFirst(".product_main .price_color");
        if (priceEl == null) {
            return Optional.empty(); // page loaded, but no price on it
        }

        // "£51.77" -> "51.77"
        String cleaned = priceEl.text().replaceAll("[^0-9.]", "");
        if (cleaned.isEmpty()) {
            return Optional.empty();
        }

        // Malformed text (e.g. "51.77.00") throws NumberFormatException on purpose:
        // it means the page layout changed, which checkAll (C8) should log.
        return Optional.of(new BigDecimal(cleaned));
    }
}

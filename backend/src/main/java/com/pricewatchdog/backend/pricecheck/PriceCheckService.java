package com.pricewatchdog.backend.pricecheck;

import com.pricewatchdog.backend.exception.SerpApiUnavailableException;
import com.pricewatchdog.backend.model.Product;
import com.pricewatchdog.backend.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.net.URI;
import java.time.Duration;
import java.time.Instant;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j // Using this for console log messages
public class PriceCheckService {

    // gap between 2 hosts
    private static final Duration PER_HOST_DELAY = Duration.ofMillis(1500);

    private final ProductRepository repository;
    private final PriceFetcherRegistry registry;

    // custom set of constants made
    public enum CheckResult { UPDATED, NO_PRICE, NO_FETCHER }


    public CheckResult checkOne(Product p){
        URI uri = URI.create(p.getUrl());
        Optional<PriceFetcher> fetcherOpt = registry.findFor(uri);

        if(fetcherOpt.isEmpty()){
            log.info("No fetcher for host {} (product {})", uri.getHost(), p.getId());
            return CheckResult.NO_FETCHER;
        }

        PriceFetcher fetcher = fetcherOpt.get();
        Optional<BigDecimal> price = fetcher.fetchPrice(uri);

        price.ifPresent(p::setCurrentPrice);
        p.setLastCheckedAt(Instant.now()); // setting last checked price
        repository.save(p);

        return price.isPresent() ? CheckResult.UPDATED : CheckResult.NO_PRICE;
    }


    public void checkAll(){
        List<Product> products = repository.findAll();
        log.info("Price check started: {} products", products.size());

        Map<String, Instant> lastRequestByHost = new HashMap<>();
        int updated = 0, noPrice = 0, noFetcher = 0, failed = 0;

        for (Product p : products) {
            try {
                waitForHost(hostOf(p), lastRequestByHost);

                switch (checkOne(p)) {
                    case UPDATED -> updated++;
                    case NO_PRICE -> noPrice++;
                    case NO_FETCHER -> noFetcher++;
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                log.warn("Price check interrupted, stopping early");
                break;
            } catch (SerpApiUnavailableException e) {
                log.error("Stopping price check: {}", e.getMessage());
                break;
            } catch (Exception e) {
                // logs the broken product and move on
                failed++;
                log.warn("Price check failed for product {} (host {}): {}",
                        p.getId(), hostOf(p), e.getMessage());
            }
        }

        log.info("Price check finished: {} updated, {} no price, {} unsupported store, {} failed",
                updated, noPrice, noFetcher, failed);
    }

    private void waitForHost(String host, Map<String, Instant> lastRequestByHost) throws InterruptedException {
        if (host == null) return;

        Instant last = lastRequestByHost.get(host);
        if (last != null) {
            long waitMs = PER_HOST_DELAY.toMillis() - Duration.between(last, Instant.now()).toMillis();
            if (waitMs > 0) Thread.sleep(waitMs);
        }
        lastRequestByHost.put(host, Instant.now());
    }

    private String hostOf(Product p) {
        try {
            return URI.create(p.getUrl()).getHost();
        } catch (Exception e) {
            return null;
        }
    }
}

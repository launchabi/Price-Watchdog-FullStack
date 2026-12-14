package com.pricewatchdog.backend.pricecheck;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.net.URI;
import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class PriceFetcherRegistry {

    private final List<PriceFetcher> fetchers;

    public Optional<PriceFetcher> findFor(URI uri){

        for(PriceFetcher f: fetchers){
            if(f.supports(uri))
                return Optional.of(f);
        }

        return Optional.empty();
    }
}

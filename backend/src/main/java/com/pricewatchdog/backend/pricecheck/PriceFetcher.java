package com.pricewatchdog.backend.pricecheck;

import java.math.BigDecimal;
import java.net.URI;
import java.util.Optional;

public interface PriceFetcher {

    boolean supports(URI uri);

    Optional<BigDecimal> fetchPrice(URI uri);
}

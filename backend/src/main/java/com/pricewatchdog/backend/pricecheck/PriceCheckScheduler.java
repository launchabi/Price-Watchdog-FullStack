package com.pricewatchdog.backend.pricecheck;

import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class PriceCheckScheduler {

    private final PriceCheckService priceCheckService;

    @Scheduled(cron = "${app.price-check.cron}")
    public void runPriceCheck(){
        priceCheckService.checkAll();
    }
}

package com.pricewatchdog.backend.dto;

import com.pricewatchdog.backend.model.Product;

import java.math.BigDecimal;
import java.time.Instant;

public record ProductResponse(
        Long id,
        String name,
        String url,
        BigDecimal currentPrice,
        BigDecimal targetPrice,
        Instant lastCheckedAt
) {



    public static ProductResponse from(Product p){
        return new ProductResponse(
                p.getId(),
                p.getName(),
                p.getUrl(),
                p.getCurrentPrice(),
                p.getTargetPrice(),
                p.getLastCheckedAt()

        );
    }
}

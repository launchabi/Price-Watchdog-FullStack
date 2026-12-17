package com.pricewatchdog.backend.dto;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import org.hibernate.validator.constraints.URL;

import java.math.BigDecimal;

public record ProductRequest (
        @NotBlank String name,
        @NotBlank @URL String url,
        @NotNull @Positive @Digits(integer = 8, fraction = 2) BigDecimal targetPrice,

        // Optional: the price the user sees when adding the product.
        // Only used by create(); the scheduler overwrites it at the next check.
        @Positive @Digits(integer = 8, fraction = 2) BigDecimal currentPrice
){

}

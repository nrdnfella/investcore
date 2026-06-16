package com.investcore.portfolio.dto;

import java.math.BigDecimal;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record AddPositionRequest(

        @NotBlank
        @Size(max = 50)
        String instrument,

        @NotNull
        @Digits(integer = 15, fraction = 4)
        BigDecimal quantity,

        @NotNull
        @Digits(integer = 15, fraction = 4)
        BigDecimal avgPrice

) {
}

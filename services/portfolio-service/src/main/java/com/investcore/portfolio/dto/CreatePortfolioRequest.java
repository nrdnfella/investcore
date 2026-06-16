package com.investcore.portfolio.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreatePortfolioRequest(

        @NotBlank
        @Size(max = 255)
        String name,

        @NotBlank
        @Size(min = 3, max = 3)
        String currency

) {
}

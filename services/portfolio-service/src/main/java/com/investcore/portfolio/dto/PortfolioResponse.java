package com.investcore.portfolio.dto;

import java.time.OffsetDateTime;

import com.investcore.portfolio.domain.Portfolio;

public record PortfolioResponse(
        Long id,
        String name,
        String currency,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt
) {

    public static PortfolioResponse from(Portfolio portfolio) {
        return new PortfolioResponse(
                portfolio.getId(),
                portfolio.getName(),
                portfolio.getCurrency(),
                portfolio.getCreatedAt(),
                portfolio.getUpdatedAt()
        );
    }
}

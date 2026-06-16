package com.investcore.portfolio.dto;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

import com.investcore.portfolio.domain.Position;

public record PositionResponse(
        Long id,
        Long portfolioId,
        String instrument,
        BigDecimal quantity,
        BigDecimal avgPrice,
        OffsetDateTime createdAt
) {

    public static PositionResponse from(Position position) {
        return new PositionResponse(
                position.getId(),
                position.getPortfolio().getId(),
                position.getInstrument(),
                position.getQuantity(),
                position.getAvgPrice(),
                position.getCreatedAt()
        );
    }
}

package com.investcore.portfolio.dto;

public record ApiError(
        String code,
        String message
) {
}

package com.example.fx.model.dto;

import java.math.BigDecimal;
import java.time.Instant;

public record ConversionResponse(
        String from,
        String to,
        BigDecimal amount,
        BigDecimal result,
        BigDecimal rateUsed,
        Instant timestamp) {
}

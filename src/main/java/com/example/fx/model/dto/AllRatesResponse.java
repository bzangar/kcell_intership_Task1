package com.example.fx.model.dto;

import java.time.Instant;
import java.util.List;

public record AllRatesResponse(String baseCurrency, Instant fetchedAt, List<CurrencyRateDto> rates) {
}

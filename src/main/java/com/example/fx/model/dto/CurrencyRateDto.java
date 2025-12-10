package com.example.fx.model.dto;

import java.math.BigDecimal;

public record CurrencyRateDto(String currency, BigDecimal kztPerUnit, BigDecimal inversePerKzt) {
}

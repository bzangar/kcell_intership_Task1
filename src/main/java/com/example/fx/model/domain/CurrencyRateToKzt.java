package com.example.fx.model.domain;

import java.math.BigDecimal;
import java.time.Instant;

public class CurrencyRateToKzt {

    private final CurrencyCode currency;
    private final BigDecimal kztPerUnit;
    private final Instant fetchedAt;

    public CurrencyRateToKzt(CurrencyCode currency, BigDecimal kztPerUnit, Instant fetchedAt) {
        this.currency = currency;
        this.kztPerUnit = kztPerUnit;
        this.fetchedAt = fetchedAt;
    }

    public CurrencyCode getCurrency() {
        return currency;
    }

    public BigDecimal getKztPerUnit() {
        return kztPerUnit;
    }

    public Instant getFetchedAt() {
        return fetchedAt;
    }
}

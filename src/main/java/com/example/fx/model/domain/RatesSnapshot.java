package com.example.fx.model.domain;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.Collections;
import java.util.Map;

public class RatesSnapshot implements Serializable {

    private static final long serialVersionUID = 1L;

    private final CurrencyCode base;
    private final Map<CurrencyCode, BigDecimal> kztPerUnit;
    private final Instant fetchedAt;

    public RatesSnapshot(CurrencyCode base, Map<CurrencyCode, BigDecimal> kztPerUnit, Instant fetchedAt) {
        this.base = base;
        this.kztPerUnit = Collections.unmodifiableMap(kztPerUnit);
        this.fetchedAt = fetchedAt;
    }

    public CurrencyCode getBase() {
        return base;
    }

    public Map<CurrencyCode, BigDecimal> getKztPerUnit() {
        return kztPerUnit;
    }

    public Instant getFetchedAt() {
        return fetchedAt;
    }
}

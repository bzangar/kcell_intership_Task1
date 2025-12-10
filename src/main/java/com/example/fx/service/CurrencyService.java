package com.example.fx.service;

import com.example.fx.model.domain.CurrencyCode;
import com.example.fx.model.domain.CurrencyRateToKzt;
import com.example.fx.model.domain.RatesSnapshot;
import java.math.BigDecimal;

public interface CurrencyService {

    RatesSnapshot getCurrentRates();

    BigDecimal convert(BigDecimal amount, CurrencyCode from, CurrencyCode to);

    CurrencyRateToKzt getRateFor(CurrencyCode code);
}

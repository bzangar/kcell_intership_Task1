package com.example.fx.service;

import com.example.fx.client.FxRateProviderClient;
import com.example.fx.config.FxProperties;
import com.example.fx.exception.UnknownCurrencyException;
import com.example.fx.model.domain.CurrencyCode;
import com.example.fx.model.domain.CurrencyRateToKzt;
import com.example.fx.model.domain.RatesSnapshot;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

@Service
public class CurrencyServiceImpl implements CurrencyService {

    private static final int RESULT_SCALE = 4;
    private static final int RATE_SCALE = 6;

    private final Logger log = LoggerFactory.getLogger(CurrencyServiceImpl.class);
    private final FxRateProviderClient fxClient;
    private final FxProperties properties;

    public CurrencyServiceImpl(FxRateProviderClient fxClient, FxProperties properties) {
        this.fxClient = fxClient;
        this.properties = properties;
    }

    @Override
    @Cacheable("ratesSnapshot")
    public RatesSnapshot getCurrentRates() {
        log.info("Fetching current rates (cacheable)");
        return fxClient.fetchLatestRates();
    }

    @Override
    public BigDecimal convert(BigDecimal amount, CurrencyCode from, CurrencyCode to) {
        if (from == to) {
            return amount;
        }
        RatesSnapshot snapshot = getCurrentRates();
        Map<CurrencyCode, BigDecimal> rates = snapshot.getKztPerUnit();
        BigDecimal fromKztPerUnit = rates.get(from);
        BigDecimal toKztPerUnit = rates.get(to);

        if (fromKztPerUnit == null) {
            throw new UnknownCurrencyException("Unsupported currency: " + from);
        }
        if (toKztPerUnit == null) {
            throw new UnknownCurrencyException("Unsupported currency: " + to);
        }

        BigDecimal amountInKzt = amount.multiply(fromKztPerUnit);
        return amountInKzt.divide(toKztPerUnit, RESULT_SCALE, RoundingMode.HALF_UP);
    }

    @Override
    public CurrencyRateToKzt getRateFor(CurrencyCode code) {
        RatesSnapshot snapshot = getCurrentRates();
        BigDecimal kztPerUnit = snapshot.getKztPerUnit().get(code);
        if (kztPerUnit == null) {
            throw new UnknownCurrencyException("Unsupported currency: " + code);
        }
        return new CurrencyRateToKzt(code, kztPerUnit, snapshot.getFetchedAt());
    }

    public BigDecimal calculateRate(CurrencyCode from, CurrencyCode to) {
        RatesSnapshot snapshot = getCurrentRates();
        BigDecimal fromRate = snapshot.getKztPerUnit().get(from);
        BigDecimal toRate = snapshot.getKztPerUnit().get(to);
        if (fromRate == null || toRate == null) {
            throw new UnknownCurrencyException("Unsupported currency pair: " + from + " to " + to);
        }
        return fromRate.divide(toRate, RATE_SCALE, RoundingMode.HALF_UP);
    }
}

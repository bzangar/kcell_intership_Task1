package com.example.fx.service;

import com.example.fx.client.FxRateProviderClient;
import com.example.fx.config.FxProperties;
import com.example.fx.model.domain.CurrencyCode;
import com.example.fx.model.domain.RatesSnapshot;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.Arrays;
import java.util.EnumMap;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

class CurrencyServiceImplTest {

    @Mock
    private FxRateProviderClient fxClient;

    private CurrencyServiceImpl currencyService;
    private FxProperties properties;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        properties = new FxProperties();
        properties.setBaseCurrency(CurrencyCode.KZT);
        properties.setSupportedCurrencies(Arrays.asList(CurrencyCode.KZT, CurrencyCode.USD, CurrencyCode.EUR));
        currencyService = new CurrencyServiceImpl(fxClient, properties);

        Map<CurrencyCode, BigDecimal> rates = new EnumMap<>(CurrencyCode.class);
        rates.put(CurrencyCode.KZT, BigDecimal.ONE);
        rates.put(CurrencyCode.USD, new BigDecimal("500"));
        rates.put(CurrencyCode.EUR, new BigDecimal("550"));

        when(fxClient.fetchLatestRates())
                .thenReturn(new RatesSnapshot(CurrencyCode.KZT, rates, Instant.now()));
    }

    @Test
    void convertUsdToKzt() {
        BigDecimal result = currencyService.convert(new BigDecimal("10"), CurrencyCode.USD, CurrencyCode.KZT);
        assertEquals(new BigDecimal("5000.0000"), result);
    }

    @Test
    void convertKztToUsd() {
        BigDecimal result = currencyService.convert(new BigDecimal("5000"), CurrencyCode.KZT, CurrencyCode.USD);
        assertEquals(new BigDecimal("10.0000"), result);
    }

    @Test
    void convertUsdToEur() {
        BigDecimal result = currencyService.convert(new BigDecimal("10"), CurrencyCode.USD, CurrencyCode.EUR);
        assertEquals(new BigDecimal("9.0909"), result);
    }
}

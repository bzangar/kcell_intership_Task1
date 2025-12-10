package com.example.fx.controller;

import com.example.fx.exception.UnknownCurrencyException;
import com.example.fx.model.domain.CurrencyCode;
import com.example.fx.model.domain.RatesSnapshot;
import com.example.fx.model.dto.ConversionResponse;
import com.example.fx.service.CurrencyService;
import jakarta.validation.constraints.DecimalMin;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Validated
@RestController
@RequestMapping("/api/v1/convert")
public class ConversionController {

    private static final int RATE_SCALE = 6;
    private final CurrencyService currencyService;

    public ConversionController(CurrencyService currencyService) {
        this.currencyService = currencyService;
    }

    @GetMapping
    public ConversionResponse convert(
            @RequestParam String from,
            @RequestParam String to,
            @RequestParam @DecimalMin(value = "0.0", inclusive = false) BigDecimal amount) {

        CurrencyCode fromCode = parseCurrency(from);
        CurrencyCode toCode = parseCurrency(to);

        BigDecimal result = currencyService.convert(amount, fromCode, toCode);
        RatesSnapshot snapshot = currencyService.getCurrentRates();

        BigDecimal fromKztPerUnit = snapshot.getKztPerUnit().get(fromCode);
        BigDecimal toKztPerUnit = snapshot.getKztPerUnit().get(toCode);
        if (fromKztPerUnit == null || toKztPerUnit == null) {
            throw new UnknownCurrencyException("Unsupported currency pair: " + from + " to " + to);
        }

        BigDecimal rateUsed = fromKztPerUnit.divide(toKztPerUnit, RATE_SCALE, RoundingMode.HALF_UP);

        return new ConversionResponse(
                fromCode.name(),
                toCode.name(),
                amount,
                result,
                rateUsed,
                Instant.now()
        );
    }

    private CurrencyCode parseCurrency(String code) {
        try {
            return CurrencyCode.valueOf(code.toUpperCase());
        } catch (IllegalArgumentException ex) {
            throw new UnknownCurrencyException("Unsupported currency: " + code);
        }
    }
}

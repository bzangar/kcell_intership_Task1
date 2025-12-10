package com.example.fx.controller;

import com.example.fx.exception.UnknownCurrencyException;
import com.example.fx.model.domain.CurrencyCode;
import com.example.fx.model.domain.CurrencyRateToKzt;
import com.example.fx.model.domain.RatesSnapshot;
import com.example.fx.model.dto.AllRatesResponse;
import com.example.fx.model.dto.CurrencyRateDto;
import com.example.fx.service.CurrencyService;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/rates")
public class RatesController {

    private static final int INVERSE_SCALE = 6;
    private final CurrencyService currencyService;

    public RatesController(CurrencyService currencyService) {
        this.currencyService = currencyService;
    }

    @GetMapping
    public ResponseEntity<AllRatesResponse> getAllRates() {
        RatesSnapshot snapshot = currencyService.getCurrentRates();
        List<CurrencyRateDto> rates = snapshot.getKztPerUnit().entrySet().stream()
                .map(entry -> toDto(entry.getKey(), entry.getValue()))
                .collect(Collectors.toList());

        AllRatesResponse response = new AllRatesResponse(
                snapshot.getBase().name(),
                snapshot.getFetchedAt(),
                rates
        );
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{code}")
    public ResponseEntity<CurrencyRateDto> getRate(@PathVariable String code) {
        CurrencyCode currencyCode = parseCurrency(code);
        CurrencyRateToKzt rate = currencyService.getRateFor(currencyCode);
        CurrencyRateDto dto = toDto(rate.getCurrency(), rate.getKztPerUnit());
        return ResponseEntity.ok(dto);
    }

    private CurrencyCode parseCurrency(String code) {
        try {
            return CurrencyCode.valueOf(code.toUpperCase());
        } catch (IllegalArgumentException ex) {
            throw new UnknownCurrencyException("Unsupported currency: " + code);
        }
    }

    private CurrencyRateDto toDto(CurrencyCode code, BigDecimal kztPerUnit) {
        BigDecimal inverse = BigDecimal.ONE.divide(kztPerUnit, INVERSE_SCALE, RoundingMode.HALF_UP);
        return new CurrencyRateDto(code.name(), kztPerUnit, inverse);
    }
}

package com.example.fx.client;

import com.example.fx.config.FxProperties;
import com.example.fx.model.domain.CurrencyCode;
import com.example.fx.model.domain.RatesSnapshot;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;

@Component
public class ExchangerateHostClient implements FxRateProviderClient {

    private static final int SCALE = 6;
    private final Logger log = LoggerFactory.getLogger(ExchangerateHostClient.class);
    private final WebClient webClient;
    private final FxProperties fxProperties;

    public ExchangerateHostClient(@Qualifier("fxWebClient") WebClient webClient, FxProperties fxProperties) {
        this.webClient = webClient;
        this.fxProperties = fxProperties;
    }

    @Override
    public RatesSnapshot fetchLatestRates() {
        FxProperties.Provider provider = fxProperties.getProvider();
        CurrencyCode base = fxProperties.getBaseCurrency();
        // API source is always USD for /live; request quotes for all needed currencies including KZT
        List<String> symbols = fxProperties.getSupportedCurrencies().stream()
                .map(Enum::name)
                .collect(Collectors.toList());

        try {
            String accessKey = provider.getAccessKey();
            if (accessKey == null || accessKey.isBlank()) {
                throw new IllegalStateException("Access key is required for FX provider");
            }

            log.info("Fetching FX rates from provider {}{}", provider.getBaseUrl(), provider.getLatestPath());
            ExternalLiveResponse response = webClient.get()
                    .uri(uriBuilder -> uriBuilder.path(provider.getLatestPath())
                            .queryParam("access_key", accessKey)
                            .queryParam("currencies", String.join(",", symbols))
                            .build())
                    .retrieve()
                    .onStatus(HttpStatusCode::isError, clientResponse ->
                            clientResponse.bodyToMono(String.class)
                                    .defaultIfEmpty("No body")
                                    .map(body -> new IllegalStateException("Provider error: HTTP %s, body=%s"
                                            .formatted(clientResponse.statusCode(), body))))
                    .bodyToMono(ExternalLiveResponse.class)
                    .block();

            if (response == null) {
                throw new IllegalStateException("Empty response from provider");
            }
            return toSnapshot(response, base);
        } catch (WebClientResponseException e) {
            log.error("Provider returned error status", e);
            throw new IllegalStateException("FX provider error: " + e.getMessage(), e);
        } catch (Exception e) {
            log.error("Failed to fetch FX rates", e);
            throw e instanceof RuntimeException re ? re : new IllegalStateException(e);
        }
    }

    private RatesSnapshot toSnapshot(ExternalLiveResponse response, CurrencyCode baseCurrency) {
        if (!response.isSuccess()) {
            ExternalLiveResponse.ProviderError err = response.getError();
            String message = err != null && err.getInfo() != null ? err.getInfo() : "Provider returned success=false";
            throw new IllegalStateException(message);
        }
        if (response.getQuotes() == null || response.getQuotes().isEmpty()) {
            throw new IllegalStateException("Provider response missing quotes");
        }

        // Provider returns USD as source; compute KZT per unit for supported currencies
        BigDecimal usdToKzt = response.getQuotes().get("USDKZT");
        if (usdToKzt == null || usdToKzt.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalStateException("Provider response missing USDKZT quote");
        }

        Map<CurrencyCode, BigDecimal> kztPerUnit = new EnumMap<>(CurrencyCode.class);
        kztPerUnit.put(baseCurrency, BigDecimal.ONE);

        for (CurrencyCode code : fxProperties.getSupportedCurrencies()) {
            if (code == baseCurrency) {
                continue;
            }
            if (code == CurrencyCode.USD) {
                kztPerUnit.put(CurrencyCode.USD, usdToKzt);
                continue;
            }
            BigDecimal usdToTarget = response.getQuotes().get("USD" + code.name());
            if (usdToTarget == null || usdToTarget.compareTo(BigDecimal.ZERO) <= 0) {
                throw new IllegalStateException("Provider response missing USD" + code.name() + " quote");
            }
            BigDecimal kztRate = usdToKzt.divide(usdToTarget, SCALE, RoundingMode.HALF_UP);
            kztPerUnit.put(code, kztRate);
        }

        Instant fetchedAt = response.getTimestamp() != null
                ? Instant.ofEpochSecond(response.getTimestamp())
                : Instant.now();
        return new RatesSnapshot(baseCurrency, kztPerUnit, fetchedAt);
    }
}

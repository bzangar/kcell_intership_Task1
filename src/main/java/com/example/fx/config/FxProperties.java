package com.example.fx.config;

import com.example.fx.model.domain.CurrencyCode;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.time.Duration;
import java.util.List;
import jakarta.validation.constraints.Positive;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@Validated
@ConfigurationProperties(prefix = "app.fx")
public class FxProperties {

    @NotNull
    private CurrencyCode baseCurrency;

    @NotEmpty
    private List<CurrencyCode> supportedCurrencies;

    @NotNull
    private Duration cacheTtl = Duration.ofMinutes(5);

    @NotNull
    private Provider provider = new Provider();

    public CurrencyCode getBaseCurrency() {
        return baseCurrency;
    }

    public void setBaseCurrency(CurrencyCode baseCurrency) {
        this.baseCurrency = baseCurrency;
    }

    public List<CurrencyCode> getSupportedCurrencies() {
        return supportedCurrencies;
    }

    public void setSupportedCurrencies(List<CurrencyCode> supportedCurrencies) {
        this.supportedCurrencies = supportedCurrencies;
    }

    public Duration getCacheTtl() {
        return cacheTtl;
    }

    public void setCacheTtl(Duration cacheTtl) {
        this.cacheTtl = cacheTtl;
    }

    public Provider getProvider() {
        return provider;
    }

    public void setProvider(Provider provider) {
        this.provider = provider;
    }

    public static class Provider {
        @NotNull
        private String baseUrl;

        @NotNull
        private String latestPath;

        @Positive
        private long timeoutMs;

        private String accessKey;

        public String getBaseUrl() {
            return baseUrl;
        }

        public void setBaseUrl(String baseUrl) {
            this.baseUrl = baseUrl;
        }

        public String getLatestPath() {
            return latestPath;
        }

        public void setLatestPath(String latestPath) {
            this.latestPath = latestPath;
        }

        public long getTimeoutMs() {
            return timeoutMs;
        }

        public void setTimeoutMs(long timeoutMs) {
            this.timeoutMs = timeoutMs;
        }

        public String getAccessKey() {
            return accessKey;
        }

        public void setAccessKey(String accessKey) {
            this.accessKey = accessKey;
        }
    }
}

package com.example.fx.client;

import com.example.fx.model.domain.RatesSnapshot;

public interface FxRateProviderClient {

    RatesSnapshot fetchLatestRates();
}

package com.portfolio.service;

import java.math.BigDecimal;
import java.util.Collection;
import java.util.Map;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

/** Asks the prices to the server of the market. */
@Component
class MarketPriceSource implements PriceSource {

    private final RestClient market;

    MarketPriceSource(@Value("${portfolio.market-url}") String url) {
        this.market = RestClient.create(url);
    }

    @Override
    public Map<String, BigDecimal> latest(Collection<String> symbols) {
        return market.get()
                .uri("/prices?symbols={symbols}", String.join(",", symbols))
                .retrieve()
                .body(new ParameterizedTypeReference<>() {});
    }
}

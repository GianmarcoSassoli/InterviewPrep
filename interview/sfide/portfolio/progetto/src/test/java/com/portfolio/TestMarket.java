package com.portfolio;

import com.portfolio.service.PriceSource;
import java.math.BigDecimal;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;

/** A market with the prices chosen by a test. It counts how many times somebody asks. */
@Component
@Primary
class TestMarket implements PriceSource {

    private final Map<String, BigDecimal> prices = new HashMap<>();
    private int questions = 0;

    void reset() {
        prices.clear();
        questions = 0;
    }

    void set(String symbol, String price) {
        prices.put(symbol, new BigDecimal(price));
    }

    int questions() {
        return questions;
    }

    @Override
    public Map<String, BigDecimal> latest(Collection<String> symbols) {
        questions++;
        Map<String, BigDecimal> found = new HashMap<>(prices);
        found.keySet().retainAll(List.copyOf(symbols));
        return found;
    }
}

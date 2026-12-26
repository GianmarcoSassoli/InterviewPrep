package com.portfolio.service;

import java.math.BigDecimal;
import java.util.Collection;
import java.util.Map;

/** The market. An answer takes about a second, for one stock or for many. */
public interface PriceSource {

    /** The last prices, by symbol. A stock that is no longer on the market is missing. */
    Map<String, BigDecimal> latest(Collection<String> symbols);
}

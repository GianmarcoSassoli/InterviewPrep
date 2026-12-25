package com.auction.service;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Component;

/** Gives one lock to each lot, so that the offers for the same lot wait for one another. */
@Component
public class LotLocks {

    private final Map<Long, Object> locks = new ConcurrentHashMap<>();

    public Object of(Long lotId) {
        return locks.computeIfAbsent(lotId, id -> new Object());
    }
}

package com.auction.service;

import com.auction.dto.NewBid;
import java.time.Instant;
import org.springframework.stereotype.Service;

/** Takes the offers one at a time for each lot. */
@Service
public class BiddingService {

    private final LotLocks locks;
    private final BidRegister register;

    BiddingService(LotLocks locks, BidRegister register) {
        this.locks = locks;
        this.register = register;
    }

    public void bid(long lotId, NewBid request, Instant now) {
        synchronized (locks.of(lotId)) {
            register.register(lotId, request, now);
        }
    }
}

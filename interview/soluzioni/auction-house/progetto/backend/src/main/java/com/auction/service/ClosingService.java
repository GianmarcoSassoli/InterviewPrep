package com.auction.service;

import com.auction.model.Lot;
import com.auction.model.Member;
import com.auction.repository.LotRepository;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ClosingService {

    private final LotRepository lots;

    ClosingService(LotRepository lots) {
        this.lots = lots;
    }

    /** Closes the auctions whose time is over. Who won pays the price and gets the rest back. */
    @Transactional
    public int closeEnded(Instant now) {
        List<Lot> ended = lots.findByClosedFalseAndEndsAtLessThanEqualOrderByEndsAtAsc(now);
        for (Lot lot : ended) {
            lot.setClosed(true);
            Member winner = lot.getLeader();
            if (winner != null) {
                BigDecimal rest = lot.getLeaderMax().subtract(lot.getPrice());
                winner.setMoney(winner.getMoney().add(rest));
            }
        }
        return ended.size();
    }
}

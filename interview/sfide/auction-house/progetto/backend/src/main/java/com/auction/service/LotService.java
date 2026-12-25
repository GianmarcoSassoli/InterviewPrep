package com.auction.service;

import com.auction.dto.LotView;
import com.auction.dto.NewLot;
import com.auction.error.NotFoundException;
import com.auction.model.Lot;
import com.auction.model.LotStatus;
import com.auction.repository.LotRepository;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class LotService {

    private final LotRepository lots;

    LotService(LotRepository lots) {
        this.lots = lots;
    }

    /** The auctions, those that end first at the top. */
    public List<LotView> all(Instant now) {
        return lots.findAllByOrderByEndsAtAscIdAsc().stream().map(lot -> view(lot, now)).toList();
    }

    public Lot find(long lotId) {
        return lots.findById(lotId).orElseThrow(() -> new NotFoundException("Lot", lotId));
    }

    public LotView add(NewLot request, Instant now) {
        if (request.startPrice().signum() <= 0 || request.minutes() < 1) {
            throw new IllegalArgumentException("An auction needs a price and at least one minute");
        }
        Instant endsAt = now.plus(Duration.ofMinutes(request.minutes()));
        return view(lots.save(new Lot(request.title().strip(), request.startPrice(), endsAt)), now);
    }

    private LotView view(Lot lot, Instant now) {
        String leader = lot.getLeader() == null ? null : lot.getLeader().getName();
        return new LotView(
                lot.getId(), lot.getTitle(), lot.getPrice(), leader, lot.getEndsAt(), status(lot, now));
    }

    private LotStatus status(Lot lot, Instant now) {
        if (lot.isClosed()) {
            return lot.getLeader() == null ? LotStatus.UNSOLD : LotStatus.SOLD;
        }
        return now.isBefore(lot.getEndsAt()) ? LotStatus.OPEN : LotStatus.ENDED;
    }
}

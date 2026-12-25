package com.auction.service;

import com.auction.dto.Activity;
import com.auction.model.Lot;
import com.auction.repository.BidRepository;
import com.auction.repository.LotRepository;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class ActivityService {

    private static final int TO_SHOW = 10;

    private final LotRepository lots;
    private final BidRepository bids;
    private final FeedMerger merger;

    ActivityService(LotRepository lots, BidRepository bids, FeedMerger merger) {
        this.lots = lots;
        this.bids = bids;
        this.merger = merger;
    }

    /** The last offers for all the lots. */
    public List<Activity> latest() {
        List<List<Activity>> feeds = lots.findAll().stream().map(this::feed).toList();
        return merger.latest(feeds, TO_SHOW);
    }

    private List<Activity> feed(Lot lot) {
        return bids.findByLotIdOrderByPlacedAtDescIdDesc(lot.getId()).stream()
                .map(bid -> new Activity(lot.getTitle(), bid.getMember().getName(), bid.getPlacedAt()))
                .toList();
    }
}

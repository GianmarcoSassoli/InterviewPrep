package com.auction.controller;

import com.auction.dto.ClosingView;
import com.auction.dto.LotView;
import com.auction.dto.NewBid;
import com.auction.dto.NewLot;
import com.auction.service.BiddingService;
import com.auction.service.ClosingService;
import com.auction.service.LotService;
import java.time.Instant;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
class LotController {

    private final LotService lots;
    private final BiddingService bidding;
    private final ClosingService closing;

    LotController(LotService lots, BiddingService bidding, ClosingService closing) {
        this.lots = lots;
        this.bidding = bidding;
        this.closing = closing;
    }

    @GetMapping("/lots")
    List<LotView> all() {
        return lots.all(Instant.now());
    }

    @PostMapping("/lots")
    @ResponseStatus(HttpStatus.CREATED)
    LotView add(@RequestBody NewLot request) {
        return lots.add(request, Instant.now());
    }

    @PostMapping("/lots/{id}/bids")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void bid(@PathVariable long id, @RequestBody NewBid request) {
        bidding.bid(id, request, Instant.now());
    }

    @PostMapping("/closing")
    ClosingView close() {
        return new ClosingView(closing.closeEnded(Instant.now()));
    }
}

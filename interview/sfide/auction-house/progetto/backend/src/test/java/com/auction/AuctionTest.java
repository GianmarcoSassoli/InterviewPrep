package com.auction;

import com.auction.dto.LotView;
import com.auction.dto.NewBid;
import com.auction.dto.NewLot;
import com.auction.model.Member;
import com.auction.repository.BidRepository;
import com.auction.repository.LotRepository;
import com.auction.repository.MemberRepository;
import com.auction.service.BiddingService;
import com.auction.service.LotService;
import java.math.BigDecimal;
import java.time.Instant;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

/** Starts the application with three members, who have 1000 euros each, and a lamp. */
@SpringBootTest(properties = "auction.sample-data=false")
abstract class AuctionTest {

    static final Instant NOW = Instant.parse("2027-03-15T10:00:00Z");

    @Autowired MemberRepository members;
    @Autowired LotRepository lotRepository;
    @Autowired BidRepository bidRepository;
    @Autowired LotService lots;
    @Autowired BiddingService bidding;

    Member carla;
    Member ivo;
    Member nadia;
    long lamp;

    @BeforeEach
    void newAuction() {
        bidRepository.deleteAll();
        lotRepository.deleteAll();
        members.deleteAll();
        carla = member("Carla");
        ivo = member("Ivo");
        nadia = member("Nadia");
        lamp = lot("Green lamp", 60);
    }

    Member member(String name) {
        return members.save(new Member(name, new BigDecimal("1000")));
    }

    /** A lot with a start price of 30 euros. */
    long lot(String title, int minutes) {
        return lots.add(new NewLot(title, new BigDecimal("30"), minutes), NOW).id();
    }

    void bid(long lotId, Member member, int max) {
        bidAt(lotId, member, max, NOW);
    }

    void bidAt(long lotId, Member member, int max, Instant when) {
        bidding.bid(lotId, new NewBid(member.getId(), BigDecimal.valueOf(max)), when);
    }

    LotView view(long lotId) {
        return lots.all(NOW).stream().filter(lot -> lot.id() == lotId).findFirst().orElseThrow();
    }

    int moneyOf(Member member) {
        return members.findById(member.getId()).orElseThrow().getMoney().intValue();
    }
}

package com.auction;

import com.auction.dto.NewBid;
import com.auction.model.Lot;
import com.auction.model.Member;
import com.auction.repository.LotRepository;
import com.auction.repository.MemberRepository;
import com.auction.service.BiddingService;
import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/** Fills the in-memory database every time the application starts. */
@Component
@ConditionalOnProperty("auction.sample-data")
class SampleData implements CommandLineRunner {

    private static final Instant NOW = Instant.now();

    private final MemberRepository members;
    private final LotRepository lots;
    private final BiddingService bidding;

    SampleData(MemberRepository members, LotRepository lots, BiddingService bidding) {
        this.members = members;
        this.lots = lots;
        this.bidding = bidding;
    }

    @Override
    public void run(String... args) {
        Member carla = member("Carla");
        Member ivo = member("Ivo");
        Member nadia = member("Nadia");

        Lot lamp = lot("Green lamp", "30", 180);
        Lot clock = lot("Wall clock", "40", 300);
        Lot radio = lot("Radio of 1958", "120", 45);
        lot("Box of old postcards", "10", 600);
        Lot chair = lot("Rocking chair", "60", -30);
        lot("Broken violin", "50", -20);

        bid(chair, ivo, "90", 200);
        bid(chair, nadia, "75", 170);
        bid(clock, carla, "150", 120);
        bid(lamp, carla, "80", 100);
        bid(radio, nadia, "200", 95);
        bid(clock, nadia, "200", 60);
        bid(lamp, ivo, "78", 40);
        bid(radio, ivo, "150", 15);
    }

    private Member member(String name) {
        return members.save(new Member(name, new BigDecimal("1000.00")));
    }

    private Lot lot(String title, String startPrice, int endsInMinutes) {
        Instant endsAt = NOW.plus(Duration.ofMinutes(endsInMinutes));
        return lots.save(new Lot(title, new BigDecimal(startPrice), endsAt));
    }

    private void bid(Lot lot, Member member, String max, int minutesAgo) {
        Instant then = NOW.minus(Duration.ofMinutes(minutesAgo));
        bidding.bid(lot.getId(), new NewBid(member.getId(), new BigDecimal(max)), then);
    }
}

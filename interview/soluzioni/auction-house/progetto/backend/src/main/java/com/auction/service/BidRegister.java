package com.auction.service;

import com.auction.dto.NewBid;
import com.auction.error.ConflictException;
import com.auction.model.Bid;
import com.auction.model.Lot;
import com.auction.model.Member;
import com.auction.repository.BidRepository;
import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Works out who is winning after a new offer, and at what price. */
@Service
public class BidRegister {

    /** An auction goes on for at least this time after the last offer. */
    private static final Duration LAST_MINUTES = Duration.ofMinutes(2);

    private final LotService lots;
    private final MemberService members;
    private final BidRepository bids;
    private final PriceSteps steps;

    BidRegister(LotService lots, MemberService members, BidRepository bids, PriceSteps steps) {
        this.lots = lots;
        this.members = members;
        this.bids = bids;
        this.steps = steps;
    }

    @Transactional
    public void register(long lotId, NewBid request, Instant now) {
        Lot lot = lots.find(lotId);
        Member member = members.find(request.memberId());
        if (lot.isClosed() || !now.isBefore(lot.getEndsAt())) {
            throw new ConflictException("This auction is over");
        }
        if (lot.getLeader() == null) {
            startWith(lot, member, request.max());
        } else if (lot.getLeader().getId().equals(member.getId())) {
            raiseMax(lot, request.max());
        } else {
            challenge(lot, member, request.max());
        }
        keepOpen(lot, now);
        bids.save(new Bid(lot, member, now));
    }

    private void startWith(Lot lot, Member member, BigDecimal max) {
        checkAtLeast(lot.getPrice(), max);
        reserve(member, max);
        lot.lead(member, max);
    }

    /** The leader would pay even more. The price does not change. */
    private void raiseMax(Lot lot, BigDecimal max) {
        BigDecimal oldMax = lot.getLeaderMax();
        if (max.compareTo(oldMax) <= 0) {
            throw new ConflictException("You have already offered " + oldMax);
        }
        reserve(lot.getLeader(), max.subtract(oldMax));
        lot.lead(lot.getLeader(), max);
    }

    /** The higher offer wins, and pays just enough to beat the other one. */
    private void challenge(Lot lot, Member member, BigDecimal max) {
        checkAtLeast(steps.after(lot.getPrice()), max);
        reserve(member, max);
        BigDecimal leaderMax = lot.getLeaderMax();
        if (max.compareTo(leaderMax) > 0) {
            release(lot.getLeader(), leaderMax);
            lot.setPrice(steps.after(leaderMax).min(max));
            lot.lead(member, max);
        } else {
            release(member, max);
            lot.setPrice(steps.after(max).min(leaderMax));
        }
    }

    private void checkAtLeast(BigDecimal lowest, BigDecimal max) {
        if (max.compareTo(lowest) < 0) {
            throw new ConflictException("Offer at least " + lowest);
        }
    }

    private void reserve(Member member, BigDecimal amount) {
        if (member.getMoney().compareTo(amount) < 0) {
            throw new ConflictException(member.getName() + " does not have enough money");
        }
        member.setMoney(member.getMoney().subtract(amount));
    }

    private void release(Member member, BigDecimal amount) {
        member.setMoney(member.getMoney().add(amount));
    }

    /** Leaves everybody the time to answer to an offer of the last moment. */
    private void keepOpen(Lot lot, Instant now) {
        Instant earliestEnd = now.plus(LAST_MINUTES);
        if (lot.getEndsAt().isBefore(earliestEnd)) {
            lot.setEndsAt(earliestEnd);
        }
    }
}

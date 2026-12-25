package com.auction;

import static org.assertj.core.api.Assertions.assertThat;

import com.auction.model.LotStatus;
import com.auction.service.ClosingService;
import java.time.Duration;
import java.time.Instant;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

class ClosingTest extends AuctionTest {

    private static final Instant TOMORROW = NOW.plus(Duration.ofDays(1));

    @Autowired ClosingService closing;

    @Test
    void theWinnerPaysThePriceAndNotTheMaximum() {
        bid(lamp, carla, 80);
        bid(lamp, ivo, 50);

        closing.closeEnded(TOMORROW);

        assertThat(view(lamp).status()).isEqualTo(LotStatus.SOLD);
        assertThat(moneyOf(carla)).isEqualTo(945);
    }

    @Test
    void anOpenAuctionIsNotClosed() {
        assertThat(closing.closeEnded(NOW)).isZero();
        assertThat(view(lamp).status()).isEqualTo(LotStatus.OPEN);
    }

    @Test
    void aLotWithoutOffersIsNotSold() {
        long clock = lot("Wall clock", 90);
        bid(clock, carla, 80);

        assertThat(closing.closeEnded(TOMORROW)).isEqualTo(2);
        assertThat(view(lamp).status()).isEqualTo(LotStatus.UNSOLD);
        assertThat(view(clock).status()).isEqualTo(LotStatus.SOLD);
    }
}

package com.auction;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.auction.error.ConflictException;
import java.time.Duration;
import java.time.Instant;
import org.junit.jupiter.api.Test;

class BiddingTest extends AuctionTest {

    @Test
    void theFirstOfferPaysTheStartPrice() {
        bid(lamp, carla, 80);

        assertThat(view(lamp).leader()).isEqualTo("Carla");
        assertThat(view(lamp).price()).isEqualByComparingTo("30");
    }

    @Test
    void theHigherOfferWinsAndPaysJustEnough() {
        bid(lamp, carla, 80);
        bid(lamp, ivo, 120);

        assertThat(view(lamp).leader()).isEqualTo("Ivo");
        assertThat(view(lamp).price()).isEqualByComparingTo("85");
    }

    @Test
    void aLowerOfferOnlyRaisesThePrice() {
        bid(lamp, carla, 80);
        bid(lamp, ivo, 50);

        assertThat(view(lamp).leader()).isEqualTo("Carla");
        assertThat(view(lamp).price()).isEqualByComparingTo("55");
    }

    @Test
    void nobodyPaysMoreThanTheirMaximum() {
        bid(lamp, carla, 80);
        bid(lamp, ivo, 78);

        assertThat(view(lamp).price()).isEqualByComparingTo("80");
    }

    @Test
    void withTheSameOfferWhoCameFirstWins() {
        bid(lamp, carla, 80);
        bid(lamp, ivo, 80);

        assertThat(view(lamp).leader()).isEqualTo("Carla");
        assertThat(view(lamp).price()).isEqualByComparingTo("80");
    }

    @Test
    void theLeaderCanRaiseTheMaximum() {
        bid(lamp, carla, 80);
        bid(lamp, carla, 100);

        assertThat(view(lamp).price()).isEqualByComparingTo("30");
        assertThat(moneyOf(carla)).isEqualTo(900);
    }

    @Test
    void anOfferMustBeatThePrice() {
        bid(lamp, carla, 80);

        assertThatThrownBy(() -> bid(lamp, ivo, 34)).isInstanceOf(ConflictException.class);
    }

    @Test
    void nobodyOffersMoneyTheyDoNotHave() {
        assertThatThrownBy(() -> bid(lamp, carla, 1001)).isInstanceOf(ConflictException.class);
    }

    @Test
    void theMoneyComesBackToWhoIsNoLongerWinning() {
        bid(lamp, carla, 80);
        assertThat(moneyOf(carla)).isEqualTo(920);

        bid(lamp, ivo, 120);

        assertThat(moneyOf(carla)).isEqualTo(1000);
        assertThat(moneyOf(ivo)).isEqualTo(880);
    }

    @Test
    void whenTheTimeIsOverNobodyOffers() {
        Instant tooLate = NOW.plus(Duration.ofMinutes(60));

        assertThatThrownBy(() -> bidAt(lamp, carla, 80, tooLate)).isInstanceOf(ConflictException.class);
    }

    @Test
    void anOfferOfTheLastMomentLeavesTwoMoreMinutes() {
        Instant lastMinute = NOW.plus(Duration.ofMinutes(59));

        bidAt(lamp, carla, 80, lastMinute);

        assertThat(view(lamp).endsAt()).isEqualTo(lastMinute.plus(Duration.ofMinutes(2)));
    }

    @Test
    void anEarlyOfferDoesNotChangeTheEnd() {
        bid(lamp, carla, 80);

        assertThat(view(lamp).endsAt()).isEqualTo(NOW.plus(Duration.ofMinutes(60)));
    }
}

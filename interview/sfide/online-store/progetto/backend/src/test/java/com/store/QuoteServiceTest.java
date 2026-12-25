package com.store;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.store.dto.QuoteView;
import com.store.error.ConflictException;
import com.store.model.Coupon;
import com.store.service.QuoteService;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

class QuoteServiceTest extends StoreTest {

    @Autowired QuoteService quotes;

    @Test
    void theSameProductTwiceStaysOnOneLine() {
        cart.add("Nina", tent.getId(), 1);
        cart.add("Nina", tent.getId(), 2);

        assertThat(quotes.quote("Nina", null).lines()).hasSize(1);
        assertThat(quotes.quote("Nina", null).fullPrice()).isEqualTo(30000);
    }

    @Test
    void aCouponLowersTheTotal() {
        coupon("WINTER20", 20, 5000, LocalDate.now().plusDays(10));
        cart.add("Nina", tent.getId(), 1);

        QuoteView quote = quotes.quote("Nina", "winter20");

        assertThat(quote.discount()).isEqualTo(2000);
        assertThat(quote.total()).isEqualTo(8000);
    }

    @Test
    void aCouponIsOnlyForThoseWhoWriteIt() {
        coupon("WINTER20", 20, 5000, LocalDate.now().plusDays(10));
        cart.add("Nina", tent.getId(), 1);
        cart.add("Omar", tent.getId(), 1);

        quotes.quote("Nina", "WINTER20");

        assertThat(quotes.quote("Omar", null).total()).isEqualTo(10000);
    }

    @Test
    void aCouponWorksOnItsLastDay() {
        coupon("TODAY", 10, 0, LocalDate.now());
        cart.add("Nina", tent.getId(), 1);

        assertThat(quotes.quote("Nina", "TODAY").total()).isEqualTo(9000);
    }

    @Test
    void anExpiredCouponIsRefused() {
        coupon("OLD", 10, 0, LocalDate.now().minusDays(1));
        cart.add("Nina", tent.getId(), 1);

        assertThatThrownBy(() -> quotes.quote("Nina", "OLD")).isInstanceOf(ConflictException.class);
    }

    @Test
    void aCouponCanNeedALargerOrder() {
        coupon("BIG", 30, 20000, LocalDate.now().plusDays(10));
        cart.add("Nina", tent.getId(), 1);

        assertThatThrownBy(() -> quotes.quote("Nina", "BIG")).isInstanceOf(ConflictException.class);
    }

    private void coupon(String code, int percent, int minimum, LocalDate lastDay) {
        coupons.save(new Coupon(code, percent, minimum, lastDay));
    }
}

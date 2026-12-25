package com.store;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.store.dto.CheckoutRequest;
import com.store.dto.OrderView;
import com.store.error.ConflictException;
import com.store.error.PaymentRefusedException;
import com.store.service.CatalogueService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

class CheckoutServiceTest extends StoreTest {

    @Autowired CatalogueService catalogue;

    @Test
    void anOrderTakesThePiecesAndEmptiesTheCart() throws Exception {
        OrderView order = order("Nina", 2, GOOD_CARD);

        assertThat(order.total()).isEqualTo(20000);
        assertThat(tentsLeft()).isEqualTo(5);
        assertThat(cart.itemsOf("Nina")).isEmpty();
    }

    @Test
    void aRefusedCardLeavesNoOrder() {
        assertThatThrownBy(() -> order("Nina", 2, REFUSED_CARD)).isInstanceOf(PaymentRefusedException.class);

        assertThat(checkout.orders()).isEmpty();
        assertThat(cart.itemsOf("Nina")).hasSize(1);
    }

    @Test
    void aRefusedCardLeavesThePiecesInTheWarehouse() {
        assertThatThrownBy(() -> order("Nina", 2, REFUSED_CARD)).isInstanceOf(PaymentRefusedException.class);

        assertThat(tentsLeft()).isEqualTo(7);
    }

    @Test
    void anEmptyCartCannotBeOrdered() {
        assertThatThrownBy(() -> checkout.checkout("Nina", new CheckoutRequest(null, GOOD_CARD)))
                .isInstanceOf(ConflictException.class);
    }

    @Test
    void anOrderKeepsThePriceOfTheDay() throws Exception {
        order("Nina", 1, GOOD_CARD);

        catalogue.changePrice(tent.getId(), 12500);

        OrderView order = checkout.orders().getFirst();
        assertThat(order.total()).isEqualTo(10000);
        assertThat(order.lines().getFirst().unitPrice()).isEqualTo(10000);
    }
}

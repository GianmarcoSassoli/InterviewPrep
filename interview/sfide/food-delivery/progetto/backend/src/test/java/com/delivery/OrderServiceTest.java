package com.delivery;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.delivery.dto.Choice;
import com.delivery.dto.OrderView;
import com.delivery.error.ConflictException;
import com.delivery.model.Position;
import com.delivery.service.MenuService;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

class OrderServiceTest extends DeliveryTest {

    @Autowired MenuService menu;

    @Test
    void theTotalIsForAllTheDishes() {
        OrderView order = order(NEXT_DOOR, new Choice(pizza.getId(), 2), one(salad));

        assertThat(order.dishes()).containsExactly("2 Pizza", "1 Salad");
        assertThat(order.total()).isEqualByComparingTo("21");
    }

    @Test
    void theTimeIsToCookAndToRide() {
        assertThat(order(NEXT_DOOR, one(pizza)).minutes()).isEqualTo(13);
    }

    @Test
    void theDishesCookTogether() {
        assertThat(order(NEXT_DOOR, one(pizza), one(salad)).minutes()).isEqualTo(13);
    }

    @Test
    void theClosestCourierTakesTheOrder() {
        order(NEXT_DOOR, one(pizza));
        courier("Bianca", new Position(0, 0));
        courier("Samir", new Position(7, 2));

        assertThat(order(NEXT_DOOR, one(pizza)).courier()).isEqualTo("Samir");
    }

    @Test
    void aCourierTakesOneOrderAtATime() {
        order(NEXT_DOOR, one(pizza));

        assertThatThrownBy(() -> order(NEXT_DOOR, one(salad))).isInstanceOf(ConflictException.class);
    }

    @Test
    void afterADeliveryTheCourierIsFree() {
        orders.deliver(order(NEXT_DOOR, one(pizza)).id());

        assertThat(order(NEXT_DOOR, one(salad)).courier()).isEqualTo("Teo");
    }

    @Test
    void afterACancelledOrderTheCourierIsFree() {
        orders.cancel(order(NEXT_DOOR, one(pizza)).id());

        assertThat(order(NEXT_DOOR, one(salad)).courier()).isEqualTo("Teo");
    }

    @Test
    void aNewPriceIsOnlyForTheNextOrders() {
        order(NEXT_DOOR, one(pizza));

        menu.changePrice(pizza.getId(), new BigDecimal("9.50"));

        assertThat(orders.all().getFirst().total()).isEqualByComparingTo("8");
    }
}

package com.store;

import static org.assertj.core.api.Assertions.assertThat;

import com.store.dto.StockView;
import com.store.service.StockService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

class StockServiceTest extends StoreTest {

    @Autowired StockService service;

    @Test
    void aDeliveryAddsThePieces() {
        service.deliver(near.getId(), 10);

        assertThat(quantity(near)).isEqualTo(13);
        assertThat(quantity(far)).isEqualTo(4);
    }

    @Test
    void aDeliveryAnswersWithTheNewQuantity() {
        StockView stock = service.deliver(near.getId(), 10);

        assertThat(stock.warehouse()).isEqualTo("Harbour");
        assertThat(stock.quantity()).isEqualTo(13);
    }
}

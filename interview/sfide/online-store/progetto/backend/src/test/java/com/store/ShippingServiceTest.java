package com.store;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.store.error.ConflictException;
import com.store.model.Parcel;
import com.store.service.ShippingService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

class ShippingServiceTest extends StoreTest {

    @Autowired ShippingService shipping;

    @Test
    void theClosestWarehouseSendsThePieces() {
        assertThat(shipping.ship(tent, 2)).extracting(Parcel::getWarehouse).containsExactly("Harbour");
        assertThat(quantity(near)).isEqualTo(1);
        assertThat(quantity(far)).isEqualTo(4);
    }

    @Test
    void theOtherWarehouseSendsOnlyWhatIsMissing() {
        assertThat(shipping.ship(tent, 5)).extracting(Parcel::getPieces).containsExactly(3, 2);
        assertThat(quantity(near)).isZero();
        assertThat(quantity(far)).isEqualTo(2);
    }

    @Test
    void theStoreCannotSendMoreThanItHas() {
        assertThatThrownBy(() -> shipping.ship(tent, 8)).isInstanceOf(ConflictException.class);
        assertThat(tentsLeft()).isEqualTo(7);
    }
}

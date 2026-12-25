package com.repairs;

import static org.assertj.core.api.Assertions.assertThat;

import com.repairs.model.DeviceKind;
import com.repairs.model.Job;
import com.repairs.model.Part;
import com.repairs.model.Urgency;
import com.repairs.service.PriceService;
import java.util.List;
import org.junit.jupiter.api.Test;

class PriceServiceTest {

    private final PriceService prices = new PriceService();

    @Test
    void thePriceIsWorkPlusParts() {
        assertThat(priceOf(DeviceKind.PHONE, Urgency.NORMAL, 1)).isEqualTo(3000 + 2000);
        assertThat(priceOf(DeviceKind.LAPTOP, Urgency.NORMAL, 3)).isEqualTo(6000 + 3 * 2000);
    }

    @Test
    void aFastRepairCostsTenEurosMore() {
        assertThat(priceOf(DeviceKind.TABLET, Urgency.FAST, 1)).isEqualTo(4000 + 2000 + 1000);
    }

    @Test
    void anExpressRepairCostsTwentyFiveEurosMore() {
        assertThat(priceOf(DeviceKind.TABLET, Urgency.EXPRESS, 1)).isEqualTo(4000 + 2000 + 2500);
    }

    private int priceOf(DeviceKind device, Urgency urgency, int batteries) {
        Part battery = new Part("Battery", 10, 2000);
        return prices.priceOf(new Job("Mia", device, "Old battery", urgency, battery, batteries, List.of()));
    }
}

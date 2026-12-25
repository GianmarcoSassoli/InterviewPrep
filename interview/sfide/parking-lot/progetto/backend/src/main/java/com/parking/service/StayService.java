package com.parking.service;

import com.parking.dto.StayView;
import com.parking.error.ConflictException;
import com.parking.error.NotFoundException;
import com.parking.model.Spot;
import com.parking.model.Stay;
import com.parking.model.VehicleKind;
import com.parking.repository.StayRepository;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class StayService {

    private static final Logger log = LoggerFactory.getLogger(StayService.class);

    private final StayRepository stays;
    private final SpotService spots;
    private final PriceService prices;

    public StayService(StayRepository stays, SpotService spots, PriceService prices) {
        this.stays = stays;
        this.spots = spots;
        this.prices = prices;
    }

    public List<StayView> inside() {
        Instant now = Instant.now();
        return stays.findByLeftAtIsNullOrderByEnteredAtAsc().stream()
                .map(stay -> StayView.of(stay, prices.priceOf(stay, now)))
                .toList();
    }

    @Transactional
    public StayView enter(String writtenPlate, VehicleKind kind, boolean resident) {
        String plate = writtenPlate.replace(" ", "").toUpperCase();
        if (stays.existsByPlateAndLeftAtIsNull(plate)) {
            throw new ConflictException(plate + " is already inside");
        }
        Spot spot = spots.freeSpotFor(kind)
                .orElseThrow(() -> new ConflictException("There is no free spot for this vehicle"));

        spot.setTaken(true);
        Instant now = Instant.now();
        Stay stay = stays.save(new Stay(plate, kind, resident, spot, now));
        log.info("{} enters, spot {}", plate, spot.getCode());
        return StayView.of(stay, prices.priceOf(stay, now));
    }

    @Transactional
    public StayView leave(Long stayId) {
        Stay stay = stays.findById(stayId).orElseThrow(() -> new NotFoundException("Stay", stayId));
        if (stay.getLeftAt() != null) {
            throw new ConflictException(stay.getPlate() + " has already left");
        }

        Instant now = Instant.now();
        BigDecimal price = prices.priceOf(stay, now);
        stay.close(now, price);
        stay.getSpot().setTaken(false);
        log.info("{} leaves spot {}, paid {}", stay.getPlate(), stay.getSpot().getCode(), price);
        return StayView.of(stay, price);
    }
}

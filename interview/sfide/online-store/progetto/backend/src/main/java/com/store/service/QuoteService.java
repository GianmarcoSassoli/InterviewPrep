package com.store.service;

import com.store.dto.QuoteView;
import com.store.dto.QuoteView.Line;
import com.store.error.ConflictException;
import com.store.model.Coupon;
import com.store.repository.CouponRepository;
import java.time.LocalDate;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class QuoteService {

    private final CartService cart;
    private final CouponRepository coupons;
    private Coupon coupon;

    public QuoteService(CartService cart, CouponRepository coupons) {
        this.cart = cart;
        this.coupons = coupons;
    }

    /** What a customer pays for the cart, with or without a coupon. */
    public QuoteView quote(String customer, String couponCode) {
        List<Line> lines = cart.itemsOf(customer).stream()
                .map(item -> new Line(
                        item.getProduct().getId(),
                        item.getProduct().getName(),
                        item.getQuantity(),
                        item.getProduct().getPrice() * item.getQuantity()))
                .toList();
        int fullPrice = lines.stream().mapToInt(Line::price).sum();

        if (couponCode != null && !couponCode.isBlank()) {
            coupon = find(couponCode.strip().toUpperCase(), fullPrice);
        }
        int discount = coupon == null ? 0 : fullPrice * coupon.getPercent() / 100;
        return new QuoteView(lines, fullPrice, discount, fullPrice - discount);
    }

    private Coupon find(String code, int fullPrice) {
        Coupon coupon = coupons.findById(code)
                .orElseThrow(() -> new ConflictException("There is no coupon " + code));
        if (!coupon.worksOn(LocalDate.now())) {
            throw new ConflictException("The coupon " + code + " has expired");
        }
        if (fullPrice < coupon.getMinimum()) {
            throw new ConflictException("The coupon " + code + " needs a larger order");
        }
        return coupon;
    }
}

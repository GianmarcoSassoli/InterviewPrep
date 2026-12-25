package com.store;

import com.store.dto.CheckoutRequest;
import com.store.dto.OrderView;
import com.store.error.PaymentRefusedException;
import com.store.model.Product;
import com.store.model.Stock;
import com.store.model.Warehouse;
import com.store.repository.CartItemRepository;
import com.store.repository.CouponRepository;
import com.store.repository.ProductRepository;
import com.store.repository.PurchaseRepository;
import com.store.repository.StockRepository;
import com.store.repository.WarehouseRepository;
import com.store.service.CartService;
import com.store.service.CheckoutService;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

/** Starts the application with one product, a tent of 100 euros: 3 near, in Harbour, and 4 far, in Hill. */
@SpringBootTest(properties = "store.sample-data=false")
abstract class StoreTest {

    static final String GOOD_CARD = "4242 4242 4242 4242";
    static final String REFUSED_CARD = "4000 0000 0000 0000";

    @Autowired ProductRepository products;
    @Autowired WarehouseRepository warehouses;
    @Autowired StockRepository stocks;
    @Autowired CouponRepository coupons;
    @Autowired CartItemRepository cartItems;
    @Autowired PurchaseRepository purchases;
    @Autowired CartService cart;
    @Autowired CheckoutService checkout;

    Product tent;
    Stock near;
    Stock far;

    @BeforeEach
    void oneProduct() {
        purchases.deleteAll();
        cartItems.deleteAll();
        stocks.deleteAll();
        coupons.deleteAll();
        products.deleteAll();
        warehouses.deleteAll();
        tent = products.save(new Product("Tent", 10000));
        far = stocks.save(new Stock(warehouses.save(new Warehouse("Hill", 40)), tent, 4));
        near = stocks.save(new Stock(warehouses.save(new Warehouse("Harbour", 5)), tent, 3));
    }

    OrderView order(String customer, int tents, String card) throws PaymentRefusedException {
        cart.add(customer, tent.getId(), tents);
        return checkout.checkout(customer, new CheckoutRequest(null, card));
    }

    int tentsLeft() {
        return quantity(near) + quantity(far);
    }

    int quantity(Stock stock) {
        return stocks.findById(stock.getId()).orElseThrow().getQuantity();
    }
}

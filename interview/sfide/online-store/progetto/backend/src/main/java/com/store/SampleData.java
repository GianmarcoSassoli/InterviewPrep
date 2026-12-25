package com.store;

import com.store.dto.CheckoutRequest;
import com.store.error.PaymentRefusedException;
import com.store.model.Coupon;
import com.store.model.Product;
import com.store.model.Stock;
import com.store.model.Warehouse;
import com.store.repository.CouponRepository;
import com.store.repository.ProductRepository;
import com.store.repository.StockRepository;
import com.store.repository.WarehouseRepository;
import com.store.service.CartService;
import com.store.service.CheckoutService;
import java.time.LocalDate;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/** Fills the in-memory database every time the application starts. */
@Component
@ConditionalOnProperty("store.sample-data")
class SampleData implements CommandLineRunner {

    private final ProductRepository products;
    private final WarehouseRepository warehouses;
    private final StockRepository stocks;
    private final CouponRepository coupons;
    private final CartService cart;
    private final CheckoutService checkout;

    SampleData(
            ProductRepository products,
            WarehouseRepository warehouses,
            StockRepository stocks,
            CouponRepository coupons,
            CartService cart,
            CheckoutService checkout) {
        this.products = products;
        this.warehouses = warehouses;
        this.stocks = stocks;
        this.coupons = coupons;
        this.cart = cart;
        this.checkout = checkout;
    }

    @Override
    public void run(String... args) throws PaymentRefusedException {
        Warehouse harbour = warehouses.save(new Warehouse("Harbour", 5));
        Warehouse hill = warehouses.save(new Warehouse("Hill", 40));

        Product lamp = product("Head lamp", 2500, harbour, 14, hill, 20);
        Product bottle = product("Steel bottle", 1800, harbour, 30, hill, 30);
        Product stove = product("Camping stove", 5900, harbour, 9, hill, 6);
        Product backpack = product("Backpack 40 l", 8900, harbour, 8, hill, 5);
        Product mat = product("Sleeping mat", 3500, harbour, 12, hill, 9);
        Product tent = product("Tent for two", 14900, harbour, 1, hill, 0);

        coupons.save(new Coupon("WINTER20", 20, 5000, LocalDate.now().plusDays(30)));
        coupons.save(new Coupon("HELLO10", 10, 0, LocalDate.now()));

        order("Sara", lamp, 6);
        order("Omar", bottle, 9);
        order("Sara", stove, 4);
        order("Leo", backpack, 1);
        order("Omar", mat, 2);
        cart.add("Nina", tent.getId(), 1);
        cart.add("Omar", backpack.getId(), 1);
    }

    private Product product(String name, int price, Warehouse near, int here, Warehouse far, int there) {
        Product product = products.save(new Product(name, price));
        stocks.save(new Stock(near, product, here));
        stocks.save(new Stock(far, product, there));
        return product;
    }

    private void order(String customer, Product product, int quantity) throws PaymentRefusedException {
        cart.add(customer, product.getId(), quantity);
        checkout.checkout(customer, new CheckoutRequest(null, "4242 4242 4242 4242"));
    }
}

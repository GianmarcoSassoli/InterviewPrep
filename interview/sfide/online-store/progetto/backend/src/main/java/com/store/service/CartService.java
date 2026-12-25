package com.store.service;

import com.store.error.NotFoundException;
import com.store.model.CartItem;
import com.store.model.Product;
import com.store.repository.CartItemRepository;
import com.store.repository.ProductRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class CartService {

    private final CartItemRepository items;
    private final ProductRepository products;

    public CartService(CartItemRepository items, ProductRepository products) {
        this.items = items;
        this.products = products;
    }

    public List<CartItem> itemsOf(String customer) {
        return items.findByCustomerOrderByIdAsc(customer);
    }

    /** A product already in the cart stays on the same line. */
    public void add(String customer, Long productId, int quantity) {
        Product product = products.findById(productId)
                .orElseThrow(() -> new NotFoundException("Product", productId));
        CartItem item = items.findByCustomerAndProductId(customer, productId)
                .orElseGet(() -> new CartItem(customer, product));
        item.add(quantity);
        items.save(item);
    }

    public void remove(String customer, Long productId) {
        items.deleteByCustomerAndProductId(customer, productId);
    }

    public void empty(String customer) {
        items.deleteByCustomer(customer);
    }
}

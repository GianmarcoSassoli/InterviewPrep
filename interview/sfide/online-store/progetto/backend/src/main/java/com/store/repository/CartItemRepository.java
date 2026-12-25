package com.store.repository;

import com.store.model.CartItem;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CartItemRepository extends JpaRepository<CartItem, Long> {

    List<CartItem> findByCustomerOrderByIdAsc(String customer);

    Optional<CartItem> findByCustomerAndProductId(String customer, Long productId);

    void deleteByCustomer(String customer);

    void deleteByCustomerAndProductId(String customer, Long productId);
}

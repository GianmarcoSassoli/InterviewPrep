package com.delivery.repository;

import com.delivery.model.FoodOrder;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FoodOrderRepository extends JpaRepository<FoodOrder, Long> {

    List<FoodOrder> findAllByOrderByIdDesc();
}

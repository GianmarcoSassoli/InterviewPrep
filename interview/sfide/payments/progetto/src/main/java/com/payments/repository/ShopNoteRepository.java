package com.payments.repository;

import com.payments.model.ShopNote;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ShopNoteRepository extends JpaRepository<ShopNote, Long> {

    List<ShopNote> findByShopIdOrderByIdDesc(long shopId);
}

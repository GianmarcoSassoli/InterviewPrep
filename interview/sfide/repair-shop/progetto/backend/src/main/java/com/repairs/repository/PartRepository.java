package com.repairs.repository;

import com.repairs.model.Part;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PartRepository extends JpaRepository<Part, Long> {

    List<Part> findAllByOrderByNameAsc();
}

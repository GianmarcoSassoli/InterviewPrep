package com.guesthouse.repository;

import com.guesthouse.model.Room;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RoomRepository extends JpaRepository<Room, Long> {

    List<Room> findByBedsGreaterThanEqual(int people);

    List<Room> findAllByOrderByNameAsc();
}

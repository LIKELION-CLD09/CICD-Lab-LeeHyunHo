package com.lionreserve.repository;

import com.lionreserve.entity.RoomDetail;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RoomDetailRepository
        extends JpaRepository<RoomDetail, Long> {
}
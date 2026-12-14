package com.lionreserve.repository;

import com.lionreserve.entity.Reservation;
import com.lionreserve.entity.ReservationStatus;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface ReservationRepository
        extends JpaRepository<Reservation, Long> {

    // 본인 예약 목록 조회
    List<Reservation> findAllByUser_Username(String username);

    // 예약 조건 검색 및 페이징
    @Query("""
            SELECT r FROM Reservation r
            WHERE (:username IS NULL OR r.user.username = :username)
            AND (:status IS NULL OR r.status = :status)
            AND (:resourceId IS NULL OR r.resource.id = :resourceId)
            AND (:startTime IS NULL OR r.endTime > :startTime)
            AND (:endTime IS NULL OR r.startTime < :endTime)
            """)
    Page<Reservation> searchReservations(
            @Param("username") String username,
            @Param("status") ReservationStatus status,
            @Param("resourceId") Long resourceId,
            @Param("startTime") LocalDateTime startTime,
            @Param("endTime") LocalDateTime endTime,
            Pageable pageable);

    // 상태 변경 시 예약 잠금
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT r FROM Reservation r WHERE r.id = :id")
    Optional<Reservation> findByIdForUpdate(
            @Param("id") Long id);

    // 동일 자원의 예약 시간 중복 검사
    @Query("""
            SELECT COUNT(r)
            FROM Reservation r
            WHERE r.resource.id = :resourceId
            AND r.status IN :statuses
            AND r.startTime < :endTime
            AND r.endTime > :startTime
            """)
    long countOverlappingReservations(
            @Param("resourceId") Long resourceId,
            @Param("statuses") List<ReservationStatus> statuses,
            @Param("startTime") LocalDateTime startTime,
            @Param("endTime") LocalDateTime endTime);
}
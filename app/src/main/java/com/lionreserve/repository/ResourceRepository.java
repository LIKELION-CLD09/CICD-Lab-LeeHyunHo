package com.lionreserve.repository;

import com.lionreserve.entity.Resource;
import com.lionreserve.entity.ResourceType;
import com.lionreserve.entity.ResourceStatus;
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

public interface ResourceRepository
        extends JpaRepository<Resource, Long> {

    List<Resource> findAllByActiveTrue();

    Optional<Resource> findByIdAndActiveTrue(Long id);

    // 자원 조건 검색 및 페이징
    @Query("""
            SELECT r FROM Resource r
            WHERE r.active = true
            AND (:type IS NULL OR r.type = :type)
            AND (:status IS NULL OR r.status = :status)
            AND (:name IS NULL OR LOWER(r.name)
                LIKE LOWER(CONCAT('%', :name, '%')))
            AND (:location IS NULL OR LOWER(r.location)
                LIKE LOWER(CONCAT('%', :location, '%')))
            AND (:minCapacity IS NULL OR EXISTS (
                SELECT rd FROM RoomDetail rd
                WHERE rd.resource.id = r.id
                AND rd.capacity >= :minCapacity
            ))
            """)
    Page<Resource> searchResources(
            @Param("type") ResourceType type,
            @Param("status") ResourceStatus status,
            @Param("name") String name,
            @Param("location") String location,
            @Param("minCapacity") Integer minCapacity,
            Pageable pageable);

    // 상태 변경 및 예약 신청 시 자원 잠금
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            SELECT r FROM Resource r
            WHERE r.id = :id AND r.active = true
            """)
    Optional<Resource> findActiveByIdForUpdate(
            @Param("id") Long id);

    // 이용 예정 또는 진행 중인 예약 확인
    @Query(value = """
            SELECT COUNT(*)
            FROM reservations
            WHERE resource_id = :resourceId
            AND status IN ('PENDING', 'APPROVED')
            AND end_time > :now
            """, nativeQuery = true)
    long countActiveReservations(
            @Param("resourceId") Long resourceId,
            @Param("now") LocalDateTime now);
}
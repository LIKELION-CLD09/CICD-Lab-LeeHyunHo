package com.lionreserve.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.time.ZoneId;

@Entity
@Table(name = "reservations")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Reservation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "resource_id", nullable = false)
    private Resource resource;

    @Column(nullable = false)
    private LocalDateTime startTime;

    @Column(nullable = false)
    private LocalDateTime endTime;

    @Column(nullable = false, length = 255)
    private String purpose;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20,
            columnDefinition = "VARCHAR(20)")
    private ReservationStatus status;

    @Column(length = 255)
    private String rejectionReason;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(nullable = false)
    private LocalDateTime updatedAt;

    @Builder
    public Reservation(User user, Resource resource,
                       LocalDateTime startTime,
                       LocalDateTime endTime,
                       String purpose) {

        this.user = user;
        this.resource = resource;
        this.startTime = startTime;
        this.endTime = endTime;
        this.purpose = purpose;
        this.status = ReservationStatus.PENDING;
    }

    // 예약 취소
    public void cancel() {
        this.status = ReservationStatus.CANCELLED;
    }

    // 예약 승인
    public void approve() {
        this.status = ReservationStatus.APPROVED;
    }

    // 예약 승인 철회
    public void revokeApproval() {
        this.status = ReservationStatus.PENDING;
    }

    // 예약 반려
    public void reject(String rejectionReason) {
        this.status = ReservationStatus.REJECTED;
        this.rejectionReason = rejectionReason;
    }

    // 반납 완료
    public void complete() {
        this.status = ReservationStatus.COMPLETED;
    }

    // 노쇼 처리
    public void noShow() {
        this.status = ReservationStatus.NO_SHOW;
    }

    @PrePersist
    public void prePersist() {
        this.createdAt = LocalDateTime.now(ZoneId.of("Asia/Seoul"));
        this.updatedAt = this.createdAt;
    }

    @PreUpdate
    public void preUpdate() {
        this.updatedAt = LocalDateTime.now(ZoneId.of("Asia/Seoul"));
    }
}
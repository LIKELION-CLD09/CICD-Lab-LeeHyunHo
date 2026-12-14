package com.lionreserve.dto;

import com.lionreserve.entity.ReservationStatus;

import java.time.LocalDateTime;

public record ReservationResponse(
        Long id,
        Long userId,
        Long resourceId,
        LocalDateTime startTime,
        LocalDateTime endTime,
        String purpose,
        ReservationStatus status,
        String rejectionReason
) {
}
package com.lionreserve.dto;

import jakarta.validation.constraints.*;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
public class ReservationRequest {

    @NotNull(message = "예약할 자원을 선택해주세요.")
    @Positive
    private Long resourceId;

    @NotNull(message = "예약 시작 시간을 입력해주세요.")
    private LocalDateTime startTime;

    @NotNull(message = "예약 종료 시간을 입력해주세요.")
    private LocalDateTime endTime;

    @NotBlank(message = "예약 목적을 입력해주세요.")
    @Size(max = 255)
    private String purpose;
}
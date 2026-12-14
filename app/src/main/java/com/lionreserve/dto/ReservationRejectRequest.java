package com.lionreserve.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;

@Getter
public class ReservationRejectRequest {

    @NotBlank(message = "반려 사유를 입력해주세요.")
    @Size(max = 255)
    private String rejectionReason;
}
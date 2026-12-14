package com.lionreserve.controller;

import com.lionreserve.dto.PageResponse;
import com.lionreserve.dto.ReservationRequest;
import com.lionreserve.dto.ReservationResponse;
import com.lionreserve.entity.ReservationStatus;
import com.lionreserve.service.ReservationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.time.LocalDate;
import java.util.Map;

@Tag(name = "일반 직원 예약 관리", description = "USER 전용 예약 API")
@RestController
@RequestMapping("/api/reservations")
@RequiredArgsConstructor
public class ReservationController {

    private final ReservationService reservationService;

    // 예약 신청
    @Operation(summary = "예약 신청",
            description = "공유 자원의 이용을 신청합니다.")
    @ApiResponse(responseCode = "201", description = "예약 신청 성공")
    @PostMapping
    public ResponseEntity<Map<String, Long>> createReservation(
            @Valid @RequestBody ReservationRequest request,
            Principal principal) {

        Long reservationId =
                reservationService.createReservation(
                        principal.getName(), request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(Map.of("id", reservationId));
    }

    // 본인 예약 조건 검색 및 페이징
    @Operation(summary = "본인 예약 목록 검색",
            description = "본인 예약의 조건 검색 및 페이징을 제공합니다.")
    @ApiResponse(responseCode = "200", description = "조회 성공")
    @GetMapping
    public PageResponse<ReservationResponse> getMyReservations(
            Principal principal,
            @RequestParam(required = false) ReservationStatus status,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate startDate,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate endDate,
            @RequestParam(required = false) Long resourceId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        return reservationService.getMyReservations(
                principal.getName(),
                status,
                startDate,
                endDate,
                resourceId,
                page,
                size
        );
    }

    // 본인 예약 상세 조회
    @Operation(summary = "본인 예약 상세 조회")
    @ApiResponse(responseCode = "200", description = "조회 성공")
    @GetMapping("/{id}")
    public ReservationResponse getMyReservation(
            @PathVariable Long id,
            Principal principal) {

        return reservationService.getMyReservation(
                id, principal.getName());
    }

    // 본인 예약 취소
    @Operation(summary = "본인 예약 취소",
            description = "이용 시작 전 본인 예약을 취소합니다.")
    @ApiResponse(responseCode = "200", description = "취소 성공")
    @PatchMapping("/{id}/cancel")
    public ResponseEntity<Void> cancelReservation(
            @PathVariable Long id,
            Principal principal) {

        reservationService.cancelReservation(
                id, principal.getName());

        return ResponseEntity.ok().build();
    }
}
package com.lionreserve.controller;

import com.lionreserve.dto.PageResponse;
import com.lionreserve.dto.ReservationResponse;
import com.lionreserve.dto.ReservationRejectRequest;
import com.lionreserve.entity.ReservationStatus;
import com.lionreserve.service.ReservationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@Tag(name = "관리자 예약 관리", description = "ADMIN 전용 예약 관리 API")
@RestController
@RequestMapping("/api/admin/reservations")
@RequiredArgsConstructor
public class AdminReservationController {

    private final ReservationService reservationService;

    // 관리자 전체 예약 조건 검색 및 페이징
    @Operation(summary = "전체 예약 목록 검색",
            description = "전체 예약의 조건 검색 및 페이징을 제공합니다.")
    @ApiResponse(responseCode = "200", description = "조회 성공")
    @GetMapping
    public PageResponse<ReservationResponse> getAllReservations(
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

        return reservationService.getAllReservations(
                status,
                startDate,
                endDate,
                resourceId,
                page,
                size
        );
    }

    // 예약 상세 조회
    @Operation(summary = "예약 상세 조회")
    @ApiResponse(responseCode = "200", description = "조회 성공")
    @GetMapping("/{id}")
    public ReservationResponse getReservation(
            @PathVariable Long id) {

        return reservationService.getReservation(id);
    }

    // 예약 승인
    @Operation(summary = "예약 승인")
    @ApiResponse(responseCode = "200", description = "승인 성공")
    @PatchMapping("/{id}/approve")
    public ResponseEntity<Void> approveReservation(
            @PathVariable Long id) {

        reservationService.approveReservation(id);

        return ResponseEntity.ok().build();
    }

    // 예약 승인 철회
    @Operation(summary = "예약 승인 철회",
            description = "이용 시작 전 승인된 예약을 승인 대기 상태로 되돌립니다.")
    @ApiResponse(responseCode = "200", description = "승인 철회 성공")
    @ApiResponse(responseCode = "409", description = "철회할 수 없는 예약 상태 또는 시간")
    @PatchMapping("/{id}/revoke")
    public ResponseEntity<Void> revokeApproval(
            @PathVariable Long id) {

        reservationService.revokeApproval(id);

        return ResponseEntity.ok().build();
    }

    // 예약 반려
    @Operation(summary = "예약 반려",
            description = "반려 사유를 입력하여 예약을 반려합니다.")
    @ApiResponse(responseCode = "200", description = "반려 성공")
    @PatchMapping("/{id}/reject")
    public ResponseEntity<Void> rejectReservation(
            @PathVariable Long id,
            @Valid @RequestBody ReservationRejectRequest request) {

        reservationService.rejectReservation(id, request);

        return ResponseEntity.ok().build();
    }

    // 반납 완료
    @Operation(summary = "반납 완료")
    @ApiResponse(responseCode = "200", description = "반납 완료 성공")
    @PatchMapping("/{id}/complete")
    public ResponseEntity<Void> completeReservation(
            @PathVariable Long id) {

        reservationService.completeReservation(id);

        return ResponseEntity.ok().build();
    }

    // 노쇼 처리
    @Operation(summary = "노쇼 처리")
    @ApiResponse(responseCode = "200", description = "노쇼 처리 성공")
    @PatchMapping("/{id}/no-show")
    public ResponseEntity<Void> noShowReservation(
            @PathVariable Long id) {

        reservationService.noShowReservation(id);

        return ResponseEntity.ok().build();
    }
}
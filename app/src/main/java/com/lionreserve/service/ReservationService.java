package com.lionreserve.service;

import com.lionreserve.dto.PageResponse;
import com.lionreserve.dto.ReservationRequest;
import com.lionreserve.dto.ReservationResponse;
import com.lionreserve.dto.ReservationRejectRequest;
import com.lionreserve.entity.*;
import com.lionreserve.repository.ReservationRepository;
import com.lionreserve.repository.ResourceRepository;
import com.lionreserve.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.server.ResponseStatusException;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ReservationService {

    private final ReservationRepository reservationRepository;
    private final ResourceRepository resourceRepository;
    private final UserRepository userRepository;

    // 예약 신청
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public Long createReservation(
            String username, ReservationRequest request) {

        validateRequest(request);
        validateTime(request.getStartTime(), request.getEndTime());

        Resource resource = resourceRepository
                .findActiveByIdForUpdate(request.getResourceId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "존재하지 않거나 비활성화된 자원입니다."));

        validateTime(request.getStartTime(), request.getEndTime());

        if (resource.getStatus() != ResourceStatus.AVAILABLE) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "현재 예약할 수 없는 자원입니다.");
        }

        validateOverlap(request);

        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED,
                        "사용자 인증 정보가 유효하지 않습니다."));

        Reservation reservation = reservationRepository.save(
                Reservation.builder()
                        .user(user)
                        .resource(resource)
                        .startTime(request.getStartTime())
                        .endTime(request.getEndTime())
                        .purpose(request.getPurpose())
                        .build()
        );

        return reservation.getId();
    }

    // 본인 예약 조건 검색 및 페이징
    @Transactional(readOnly = true)
    public PageResponse<ReservationResponse> getMyReservations(
            String username,
            ReservationStatus status,
            LocalDate startDate,
            LocalDate endDate,
            Long resourceId,
            int page,
            int size) {

        if (!StringUtils.hasText(username)) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "사용자 인증 정보가 유효하지 않습니다.");
        }

        return searchReservations(
                username,
                status,
                startDate,
                endDate,
                resourceId,
                page,
                size
        );
    }

    // 본인 예약 상세 조회
    @Transactional(readOnly = true)
    public ReservationResponse getMyReservation(
            Long id, String username) {

        Reservation reservation = findReservation(id);

        validateOwner(reservation, username);

        return toResponse(reservation);
    }

    // 본인 예약 취소
    @Transactional
    public void cancelReservation(Long id, String username) {

        Reservation reservation = findReservationForUpdate(id);

        validateOwner(reservation, username);

        if (reservation.getStatus() != ReservationStatus.PENDING
                && reservation.getStatus() != ReservationStatus.APPROVED) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "취소할 수 없는 예약 상태입니다.");
        }

        LocalDateTime now =
                LocalDateTime.now(ZoneId.of("Asia/Seoul"));

        if (!now.isBefore(reservation.getStartTime())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "이용 시작 이후에는 예약을 취소할 수 없습니다.");
        }

        reservation.cancel();
    }

    // 관리자 전체 예약 조건 검색 및 페이징
    @Transactional(readOnly = true)
    public PageResponse<ReservationResponse> getAllReservations(
            ReservationStatus status,
            LocalDate startDate,
            LocalDate endDate,
            Long resourceId,
            int page,
            int size) {

        return searchReservations(
                null,
                status,
                startDate,
                endDate,
                resourceId,
                page,
                size
        );
    }

    // 관리자 예약 상세 조회
    @Transactional(readOnly = true)
    public ReservationResponse getReservation(Long id) {

        Reservation reservation = findReservation(id);

        return toResponse(reservation);
    }

    // 관리자 예약 승인
    @Transactional
    public void approveReservation(Long id) {

        Reservation reservation = findReservationForUpdate(id);

        if (reservation.getStatus() != ReservationStatus.PENDING) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "승인 대기 상태의 예약만 승인할 수 있습니다.");
        }

        LocalDateTime now =
                LocalDateTime.now(ZoneId.of("Asia/Seoul"));

        if (!now.isBefore(reservation.getStartTime())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "이용 시작 시간이 지난 예약은 승인할 수 없습니다.");
        }

        reservation.approve();
    }

    // 관리자 예약 승인 철회
    @Transactional
    public void revokeApproval(Long id) {

        Reservation reservation = findReservationForUpdate(id);

        if (reservation.getStatus() != ReservationStatus.APPROVED) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "승인된 예약만 승인 철회할 수 있습니다.");
        }

        LocalDateTime now =
                LocalDateTime.now(ZoneId.of("Asia/Seoul"));

        if (!now.isBefore(reservation.getStartTime())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "이용 시작 시간이 지난 예약은 승인 철회할 수 없습니다.");
        }

        reservation.revokeApproval();
    }

    // 관리자 예약 반려
    @Transactional
    public void rejectReservation(
            Long id, ReservationRejectRequest request) {

        Reservation reservation = findReservationForUpdate(id);

        if (reservation.getStatus() != ReservationStatus.PENDING) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "승인 대기 상태의 예약만 반려할 수 있습니다.");
        }

        if (!StringUtils.hasText(request.getRejectionReason())
                || request.getRejectionReason().length() > 255) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "반려 사유를 올바르게 입력해주세요.");
        }

        reservation.reject(request.getRejectionReason());
    }

    // 관리자 반납 완료
    @Transactional
    public void completeReservation(Long id) {

        Reservation reservation = findReservationForUpdate(id);

        if (reservation.getStatus() != ReservationStatus.APPROVED) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "승인된 예약만 반납 완료 처리할 수 있습니다.");
        }

        LocalDateTime now =
                LocalDateTime.now(ZoneId.of("Asia/Seoul"));

        if (now.isBefore(reservation.getStartTime())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "이용 시작 전에는 반납 완료 처리할 수 없습니다.");
        }

        reservation.complete();
    }

    // 관리자 노쇼 처리
    @Transactional
    public void noShowReservation(Long id) {

        Reservation reservation = findReservationForUpdate(id);

        if (reservation.getStatus() != ReservationStatus.APPROVED) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "승인된 예약만 노쇼 처리할 수 있습니다.");
        }

        LocalDateTime now =
                LocalDateTime.now(ZoneId.of("Asia/Seoul"));

        if (now.isBefore(reservation.getStartTime())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "이용 시작 전에는 노쇼 처리할 수 없습니다.");
        }

        reservation.noShow();
    }

    // 공통 예약 조건 검색 및 페이징
    private PageResponse<ReservationResponse> searchReservations(
            String username,
            ReservationStatus status,
            LocalDate startDate,
            LocalDate endDate,
            Long resourceId,
            int page,
            int size) {

        if (page < 0 || size < 1 || size > 100) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "잘못된 페이징 요청입니다.");
        }

        if (resourceId != null && resourceId < 1) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "자원 번호가 올바르지 않습니다.");
        }

        if (startDate != null && endDate != null
                && startDate.isAfter(endDate)) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "조회 시작 날짜는 종료 날짜보다 늦을 수 없습니다.");
        }

        if (endDate != null && endDate.equals(LocalDate.MAX)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "조회 종료 날짜가 올바르지 않습니다.");
        }

        LocalDateTime startTime = null;
        LocalDateTime endTime = null;

        if (startDate != null) {
            startTime = startDate.atStartOfDay();
        }

        if (endDate != null) {
            endTime = endDate.plusDays(1).atStartOfDay();
        }

        Pageable pageable = PageRequest.of(
                page,
                size,
                Sort.by(Sort.Direction.DESC, "id")
        );

        Page<ReservationResponse> reservations =
                reservationRepository.searchReservations(
                        username,
                        status,
                        resourceId,
                        startTime,
                        endTime,
                        pageable
                ).map(this::toResponse);

        return new PageResponse<>(reservations);
    }

    // 예약 조회
    private Reservation findReservation(Long id) {

        return reservationRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "존재하지 않는 예약입니다."));
    }

    // 잠금을 적용한 예약 조회
    private Reservation findReservationForUpdate(Long id) {

        return reservationRepository.findByIdForUpdate(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "존재하지 않는 예약입니다."));
    }

    // 예약 소유권 검증
    private void validateOwner(
            Reservation reservation, String username) {

        if (!reservation.getUser().getUsername().equals(username)) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "본인의 예약만 접근할 수 있습니다.");
        }
    }

    // 필수 요청 정보 검증
    private void validateRequest(ReservationRequest request) {

        if (request.getResourceId() == null
                || request.getResourceId() <= 0
                || request.getStartTime() == null
                || request.getEndTime() == null
                || !StringUtils.hasText(request.getPurpose())
                || request.getPurpose().length() > 255) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "예약 정보를 올바르게 입력해주세요.");
        }
    }

    // 예약 시간 검증
    private void validateTime(LocalDateTime startTime,
                              LocalDateTime endTime) {

        LocalDateTime now =
                LocalDateTime.now(ZoneId.of("Asia/Seoul"));

        if (startTime.getNano() != 0 || endTime.getNano() != 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "예약 시간은 초 단위까지만 입력할 수 있습니다.");
        }

        if (startTime.isBefore(now)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "과거 시간에는 예약할 수 없습니다.");
        }

        if (!startTime.isBefore(endTime)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "종료 시간은 시작 시간보다 늦어야 합니다.");
        }

        if (Duration.between(startTime, endTime)
                .compareTo(Duration.ofHours(4)) > 0) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "예약 가능 시간은 최대 4시간입니다.");
        }
    }

    // 동일 자원 예약 시간 중복 검증
    private void validateOverlap(ReservationRequest request) {

        long count = reservationRepository
                .countOverlappingReservations(
                        request.getResourceId(),
                        List.of(
                                ReservationStatus.PENDING,
                                ReservationStatus.APPROVED
                        ),
                        request.getStartTime(),
                        request.getEndTime()
                );

        if (count > 0) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "해당 시간에 이미 예약된 자원입니다.");
        }
    }

    // Entity를 Response DTO로 변환
    private ReservationResponse toResponse(
            Reservation reservation) {

        return new ReservationResponse(
                reservation.getId(),
                reservation.getUser().getId(),
                reservation.getResource().getId(),
                reservation.getStartTime(),
                reservation.getEndTime(),
                reservation.getPurpose(),
                reservation.getStatus(),
                reservation.getRejectionReason()
        );
    }
}
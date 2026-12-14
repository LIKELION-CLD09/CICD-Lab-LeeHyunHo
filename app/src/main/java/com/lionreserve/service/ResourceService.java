package com.lionreserve.service;

import com.lionreserve.dto.PageResponse;
import com.lionreserve.dto.ResourceRequest;
import com.lionreserve.dto.ResourceResponse;
import com.lionreserve.dto.ResourceStatusRequest;
import com.lionreserve.entity.*;
import com.lionreserve.repository.ResourceRepository;
import com.lionreserve.repository.RoomDetailRepository;
import com.lionreserve.repository.EquipmentDetailRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.time.ZoneId;

@Service
@RequiredArgsConstructor
public class ResourceService {

    private final ResourceRepository resourceRepository;
    private final RoomDetailRepository roomDetailRepository;
    private final EquipmentDetailRepository equipmentDetailRepository;

    // 자원 등록
    @Transactional
    public Long createResource(ResourceRequest request) {

        validateResource(request, request.getType(), null);

        Resource resource = resourceRepository.save(
                Resource.builder()
                        .name(request.getName())
                        .type(request.getType())
                        .description(request.getDescription())
                        .location(request.getLocation())
                        .build()
        );

        if (request.getType() == ResourceType.ROOM) {

            roomDetailRepository.save(
                    RoomDetail.builder()
                            .resource(resource)
                            .capacity(request.getCapacity())
                            .facilities(request.getFacilities())
                            .build()
            );

        } else if (request.getType() == ResourceType.EQUIPMENT) {

            equipmentDetailRepository.save(
                    EquipmentDetail.builder()
                            .resource(resource)
                            .category(request.getCategory())
                            .modelName(request.getModelName())
                            .assetNumber(request.getAssetNumber())
                            .build()
            );
        }

        return resource.getId();
    }

    // 자원 조건 검색 및 페이징
    @Transactional(readOnly = true)
    public PageResponse<ResourceResponse> getResources(
            ResourceType type,
            ResourceStatus status,
            String name,
            String location,
            Integer minCapacity,
            int page,
            int size) {

        if (page < 0 || size < 1 || size > 100) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "잘못된 페이징 요청입니다.");
        }

        if (minCapacity != null && minCapacity < 1) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "최소 수용 인원은 1명 이상이어야 합니다.");
        }

        Pageable pageable = PageRequest.of(
                page,
                size,
                Sort.by(Sort.Direction.ASC, "id")
        );

        Page<ResourceResponse> resources =
                resourceRepository.searchResources(
                        type,
                        status,
                        name,
                        location,
                        minCapacity,
                        pageable
                ).map(this::toResponse);

        return new PageResponse<>(resources);
    }

    // 자원 상세 조회
    @Transactional(readOnly = true)
    public ResourceResponse getResource(Long id) {

        Resource resource = findActiveResource(id);

        return toResponse(resource);
    }

    // 자원 정보 수정
    @Transactional
    public void updateResource(Long id, ResourceRequest request) {

        Resource resource = findActiveResourceForUpdate(id);

        if (request.getType() != null
                && request.getType() != resource.getType()) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "자원 유형은 변경할 수 없습니다.");
        }

        validateResource(request, resource.getType(), id);

        resource.update(
                request.getName(),
                request.getDescription(),
                request.getLocation()
        );

        if (resource.getType() == ResourceType.ROOM) {

            RoomDetail room = roomDetailRepository
                    .findById(id)
                    .orElseThrow(() -> new IllegalStateException(
                            "회의실 상세 정보가 존재하지 않습니다."));

            room.update(
                    request.getCapacity(),
                    request.getFacilities()
            );

        } else if (resource.getType() == ResourceType.EQUIPMENT) {

            EquipmentDetail equipment = equipmentDetailRepository
                    .findById(id)
                    .orElseThrow(() -> new IllegalStateException(
                            "장비 상세 정보가 존재하지 않습니다."));

            equipment.update(
                    request.getCategory(),
                    request.getModelName(),
                    request.getAssetNumber()
            );
        }
    }

    // 자원 상태 변경
    @Transactional
    public void changeResourceStatus(
            Long id, ResourceStatusRequest request) {

        if (request.getStatus() == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "변경할 상태를 입력해주세요.");
        }

        Resource resource = findActiveResourceForUpdate(id);

        if (resource.getStatus() == request.getStatus()) {
            return;
        }

        if (request.getStatus() != ResourceStatus.AVAILABLE) {
            validateActiveReservations(id);
        }

        resource.changeStatus(request.getStatus());
    }

    // 자원 비활성화 (Soft Delete)
    @Transactional
    public void deactivateResource(Long id) {

        Resource resource = findActiveResourceForUpdate(id);

        validateActiveReservations(id);

        resource.deactivate();
    }

    // 이용 예정 또는 진행 중인 예약 검증
    private void validateActiveReservations(Long id) {

        LocalDateTime now =
                LocalDateTime.now(ZoneId.of("Asia/Seoul"));

        if (resourceRepository.countActiveReservations(id, now) > 0) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "이용 예정 또는 진행 중인 예약이 존재합니다.");
        }
    }

    // 잠금을 적용한 활성 자원 조회
    private Resource findActiveResourceForUpdate(Long id) {

        return resourceRepository
                .findActiveByIdForUpdate(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "존재하지 않는 자원입니다."));
    }

    // 활성화된 자원 조회
    private Resource findActiveResource(Long id) {

        return resourceRepository
                .findByIdAndActiveTrue(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "존재하지 않는 자원입니다."));
    }

    // 자원 정보 검증
    private void validateResource(
            ResourceRequest request,
            ResourceType type,
            Long resourceId) {

        if (type == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "자원 유형을 입력해주세요.");
        }

        if (!StringUtils.hasText(request.getName())
                || !StringUtils.hasText(request.getLocation())) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "자원 이름과 위치를 입력해주세요.");
        }

        if (type == ResourceType.ROOM) {

            if (request.getCapacity() == null
                    || request.getCapacity() <= 0) {

                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "수용 인원이 올바르지 않습니다.");
            }

        } else if (type == ResourceType.EQUIPMENT) {

            if (!StringUtils.hasText(request.getCategory())
                    || !StringUtils.hasText(request.getModelName())
                    || !StringUtils.hasText(request.getAssetNumber())) {

                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "장비 상세 정보를 입력해주세요.");
            }

            boolean duplicate;

            if (resourceId == null) {

                duplicate = equipmentDetailRepository
                        .existsByAssetNumber(request.getAssetNumber());

            } else {

                duplicate = equipmentDetailRepository
                        .existsByAssetNumberAndResourceIdNot(
                                request.getAssetNumber(),
                                resourceId);
            }

            if (duplicate) {
                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "이미 등록된 장비 관리번호입니다.");
            }
        }
    }

    // Entity를 Response DTO로 변환
    private ResourceResponse toResponse(Resource resource) {

        Integer capacity = null;
        String facilities = null;
        String category = null;
        String modelName = null;
        String assetNumber = null;

        if (resource.getType() == ResourceType.ROOM) {

            RoomDetail room = roomDetailRepository
                    .findById(resource.getId())
                    .orElseThrow(() -> new IllegalStateException(
                            "회의실 상세 정보가 존재하지 않습니다."));

            capacity = room.getCapacity();
            facilities = room.getFacilities();

        } else if (resource.getType() == ResourceType.EQUIPMENT) {

            EquipmentDetail equipment = equipmentDetailRepository
                    .findById(resource.getId())
                    .orElseThrow(() -> new IllegalStateException(
                            "장비 상세 정보가 존재하지 않습니다."));

            category = equipment.getCategory();
            modelName = equipment.getModelName();
            assetNumber = equipment.getAssetNumber();
        }

        return new ResourceResponse(
                resource.getId(),
                resource.getName(),
                resource.getType(),
                resource.getDescription(),
                resource.getLocation(),
                resource.getStatus(),
                resource.isActive(),
                capacity,
                facilities,
                category,
                modelName,
                assetNumber
        );
    }
}
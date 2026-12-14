package com.lionreserve.controller;

import com.lionreserve.dto.PageResponse;
import com.lionreserve.dto.ResourceResponse;
import com.lionreserve.entity.ResourceType;
import com.lionreserve.entity.ResourceStatus;
import com.lionreserve.service.ResourceService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@Tag(name = "공유 자원 조회", description = "회의실 및 공용 장비 조회 API")
@RestController
@RequestMapping("/api/resources")
@RequiredArgsConstructor
public class ResourceController {

    private final ResourceService resourceService;

    // 자원 조건 검색 및 페이징
    @Operation(summary = "자원 목록 검색",
            description = "조건 검색 및 페이징을 제공합니다.")
    @ApiResponse(responseCode = "200", description = "조회 성공")
    @GetMapping
    public PageResponse<ResourceResponse> getResources(
            @RequestParam(required = false) ResourceType type,
            @RequestParam(required = false) ResourceStatus status,
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String location,
            @RequestParam(required = false) Integer minCapacity,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        return resourceService.getResources(
                type,
                status,
                name,
                location,
                minCapacity,
                page,
                size
        );
    }

    // 자원 상세 조회
    @Operation(summary = "자원 상세 조회")
    @ApiResponse(responseCode = "200", description = "조회 성공")
    @GetMapping("/{id}")
    public ResourceResponse getResource(@PathVariable Long id) {

        return resourceService.getResource(id);
    }
}
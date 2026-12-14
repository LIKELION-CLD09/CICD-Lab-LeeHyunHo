package com.lionreserve.controller;

import com.lionreserve.dto.ResourceRequest;
import com.lionreserve.dto.ResourceStatusRequest;
import com.lionreserve.service.ResourceService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@Tag(name = "관리자 자원 관리", description = "ADMIN 전용 자원 관리 API")
@RestController
@RequestMapping("/api/admin/resources")
@RequiredArgsConstructor
public class AdminResourceController {

    private final ResourceService resourceService;

    // 자원 등록
    @Operation(summary = "자원 등록")
    @ApiResponse(responseCode = "201", description = "등록 성공")
    @PostMapping
    public ResponseEntity<Map<String, Long>> createResource(
            @Valid @RequestBody ResourceRequest request) {

        Long resourceId = resourceService.createResource(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(Map.of("id", resourceId));
    }

    // 자원 정보 수정
    @Operation(summary = "자원 정보 수정")
    @ApiResponse(responseCode = "200", description = "수정 성공")
    @PutMapping("/{id}")
    public ResponseEntity<Void> updateResource(
            @PathVariable Long id,
            @Valid @RequestBody ResourceRequest request) {

        resourceService.updateResource(id, request);

        return ResponseEntity.ok().build();
    }

    // 자원 상태 변경
    @Operation(summary = "자원 상태 변경")
    @ApiResponse(responseCode = "200", description = "상태 변경 성공")
    @PatchMapping("/{id}/status")
    public ResponseEntity<Void> changeResourceStatus(
            @PathVariable Long id,
            @Valid @RequestBody ResourceStatusRequest request) {

        resourceService.changeResourceStatus(id, request);

        return ResponseEntity.ok().build();
    }

    // 자원 비활성화
    @Operation(summary = "자원 비활성화",
            description = "자원을 소프트 삭제합니다.")
    @ApiResponse(responseCode = "204", description = "비활성화 성공")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deactivateResource(
            @PathVariable Long id) {

        resourceService.deactivateResource(id);

        return ResponseEntity.noContent().build();
    }
}
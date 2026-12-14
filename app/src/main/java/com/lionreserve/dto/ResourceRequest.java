package com.lionreserve.dto;

import com.lionreserve.entity.ResourceType;
import jakarta.validation.constraints.*;
import lombok.Getter;

@Getter
public class ResourceRequest {

    @NotBlank(message = "자원 이름을 입력해주세요.")
    @Size(max = 100)
    private String name;

    private ResourceType type;

    private String description;

    @NotBlank(message = "자원 위치를 입력해주세요.")
    @Size(max = 100)
    private String location;

    // 회의실 상세 정보
    @Positive(message = "수용 인원은 1명 이상이어야 합니다.")
    private Integer capacity;

    @Size(max = 255)
    private String facilities;

    // 공용 장비 상세 정보
    @Size(max = 50)
    private String category;

    @Size(max = 100)
    private String modelName;

    @Size(max = 50)
    private String assetNumber;
}
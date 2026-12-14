package com.lionreserve.dto;

import com.lionreserve.entity.ResourceStatus;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;

@Getter
public class ResourceStatusRequest {

    @NotNull(message = "변경할 상태를 입력해주세요.")
    private ResourceStatus status;
}
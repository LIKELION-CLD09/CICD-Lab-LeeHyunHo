package com.lionreserve.dto;

import com.lionreserve.entity.ResourceType;
import com.lionreserve.entity.ResourceStatus;

public record ResourceResponse(
        Long id,
        String name,
        ResourceType type,
        String description,
        String location,
        ResourceStatus status,
        boolean active,
        Integer capacity,
        String facilities,
        String category,
        String modelName,
        String assetNumber
) {
}
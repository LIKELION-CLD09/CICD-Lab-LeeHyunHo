package com.lionreserve.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "equipment_details")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class EquipmentDetail {

    @Id
    @Column(name = "resource_id")
    private Long resourceId;

    @MapsId
    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "resource_id")
    private Resource resource;

    @Column(nullable = false, length = 50)
    private String category;

    @Column(nullable = false, length = 100)
    private String modelName;

    @Column(nullable = false, unique = true, length = 50)
    private String assetNumber;

    @Builder
    public EquipmentDetail(Resource resource, String category,
                           String modelName, String assetNumber) {

        this.resource = resource;
        this.category = category;
        this.modelName = modelName;
        this.assetNumber = assetNumber;
    }

    public void update(String category, String modelName,
                       String assetNumber) {

        this.category = category;
        this.modelName = modelName;
        this.assetNumber = assetNumber;
    }
}
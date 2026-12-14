package com.lionreserve.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "room_details")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class RoomDetail {

    @Id
    @Column(name = "resource_id")
    private Long resourceId;

    @MapsId
    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "resource_id")
    private Resource resource;

    @Column(nullable = false)
    private int capacity;

    @Column(length = 255)
    private String facilities;

    @Builder
    public RoomDetail(Resource resource, int capacity,
                      String facilities) {

        this.resource = resource;
        this.capacity = capacity;
        this.facilities = facilities;
    }

    // 회의실 상세 정보 수정
    public void update(int capacity, String facilities) {

        this.capacity = capacity;
        this.facilities = facilities;
    }
}
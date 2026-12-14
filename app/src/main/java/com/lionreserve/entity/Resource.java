package com.lionreserve.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.time.ZoneId;

@Entity
@Table(name = "resources")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Resource {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20,
            columnDefinition = "VARCHAR(20)")
    private ResourceType type;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(nullable = false, length = 100)
    private String location;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20,
            columnDefinition = "VARCHAR(20)")
    private ResourceStatus status;

    @Column(name = "is_active", nullable = false)
    private boolean active;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(nullable = false)
    private LocalDateTime updatedAt;

    @Builder
    public Resource(String name, ResourceType type,
                    String description, String location) {

        this.name = name;
        this.type = type;
        this.description = description;
        this.location = location;
        this.status = ResourceStatus.AVAILABLE;
        this.active = true;
    }

    // 자원 정보 수정
    public void update(String name, String description,
                       String location) {

        this.name = name;
        this.description = description;
        this.location = location;
    }

    // 자원 상태 변경
    public void changeStatus(ResourceStatus status) {
        this.status = status;
    }

    // 자원 비활성화
    public void deactivate() {
        this.active = false;
    }

    @PrePersist
    public void prePersist() {
        this.createdAt = LocalDateTime.now(ZoneId.of("Asia/Seoul"));
        this.updatedAt = this.createdAt;
    }

    @PreUpdate
    public void preUpdate() {
        this.updatedAt = LocalDateTime.now(ZoneId.of("Asia/Seoul"));
    }
}
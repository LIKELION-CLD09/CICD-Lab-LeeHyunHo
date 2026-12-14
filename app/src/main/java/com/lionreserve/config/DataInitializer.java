package com.lionreserve.config;

import com.lionreserve.entity.*;
import com.lionreserve.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final ResourceRepository resourceRepository;
    private final RoomDetailRepository roomDetailRepository;
    private final EquipmentDetailRepository equipmentDetailRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${SEED_ADMIN_PASSWORD}")
    private String adminPassword;

    @Value("${SEED_USER_PASSWORD}")
    private String userPassword;

    @Override
    @Transactional
    public void run(String... args) {

        // 초기 관리자 및 직원 계정 생성
        createUser("admin", adminPassword,
                "총무 관리자", "총무팀", Role.ADMIN);

        createUser("user1", userPassword,
                "일반 직원1", "개발팀", Role.USER);

        createUser("user2", userPassword,
                "일반 직원2", "기획팀", Role.USER);

        // 초기 공유 자원 생성
        if (resourceRepository.count() == 0) {

            createRoom(
                    "회의실 A", "2층",
                    "소규모 회의실",
                    6, "화이트보드"
            );

            createRoom(
                    "회의실 B", "3층",
                    "중규모 회의실",
                    10, "빔프로젝터"
            );

            createRoom(
                    "대회의실", "4층",
                    "대규모 회의실",
                    20, "화상회의 장비"
            );

            createEquipment(
                    "노트북", "총무팀",
                    "업무용 공용 노트북",
                    "전자기기", "LG Gram", "EQ-001"
            );

            createEquipment(
                    "빔프로젝터", "총무팀",
                    "발표용 빔프로젝터",
                    "영상장비", "Epson EB-X06", "EQ-002"
            );

            createEquipment(
                    "태블릿", "총무팀",
                    "업무용 공용 태블릿",
                    "전자기기", "Galaxy Tab", "EQ-003"
            );
        }
    }

    // 초기 회원 생성
    private void createUser(String username, String password,
                            String name, String department, Role role) {

        if (!userRepository.existsByUsername(username)) {

            userRepository.save(
                    User.builder()
                            .username(username)
                            .password(passwordEncoder.encode(password))
                            .name(name)
                            .department(department)
                            .role(role)
                            .build()
            );
        }
    }

    // 초기 회의실 생성
    private void createRoom(String name, String location,
                            String description, int capacity,
                            String facilities) {

        Resource resource = resourceRepository.save(
                Resource.builder()
                        .name(name)
                        .type(ResourceType.ROOM)
                        .location(location)
                        .description(description)
                        .build()
        );

        roomDetailRepository.save(
                RoomDetail.builder()
                        .resource(resource)
                        .capacity(capacity)
                        .facilities(facilities)
                        .build()
        );
    }

    // 초기 공용 장비 생성
    private void createEquipment(String name, String location,
                                 String description, String category,
                                 String modelName, String assetNumber) {

        Resource resource = resourceRepository.save(
                Resource.builder()
                        .name(name)
                        .type(ResourceType.EQUIPMENT)
                        .location(location)
                        .description(description)
                        .build()
        );

        equipmentDetailRepository.save(
                EquipmentDetail.builder()
                        .resource(resource)
                        .category(category)
                        .modelName(modelName)
                        .assetNumber(assetNumber)
                        .build()
        );
    }
}
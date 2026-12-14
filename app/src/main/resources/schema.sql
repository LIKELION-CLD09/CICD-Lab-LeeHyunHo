-- 1. 회원 테이블
CREATE TABLE IF NOT EXISTS users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    name VARCHAR(50) NOT NULL,
    department VARCHAR(100) NOT NULL,
    role VARCHAR(20) NOT NULL DEFAULT 'USER',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
    ON UPDATE CURRENT_TIMESTAMP,

    CHECK (role IN ('USER', 'ADMIN'))
    );

-- 2. 공유 자원 테이블
CREATE TABLE IF NOT EXISTS resources (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    type VARCHAR(20) NOT NULL,
    description TEXT,
    location VARCHAR(100) NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'AVAILABLE',
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
    ON UPDATE CURRENT_TIMESTAMP,

    CHECK (type IN ('ROOM', 'EQUIPMENT')),
    CHECK (status IN ('AVAILABLE', 'MAINTENANCE', 'UNAVAILABLE'))
    );

-- 3. 회의실 상세 테이블
CREATE TABLE IF NOT EXISTS room_details (
    resource_id BIGINT PRIMARY KEY,
    capacity INT NOT NULL,
    facilities VARCHAR(255),

    FOREIGN KEY (resource_id) REFERENCES resources(id),
    CHECK (capacity > 0)
    );

-- 4. 공용 장비 상세 테이블
CREATE TABLE IF NOT EXISTS equipment_details (
    resource_id BIGINT PRIMARY KEY,
    category VARCHAR(50) NOT NULL,
    model_name VARCHAR(100) NOT NULL,
    asset_number VARCHAR(50) NOT NULL UNIQUE,

    FOREIGN KEY (resource_id) REFERENCES resources(id)
    );

-- 5. 예약 테이블
CREATE TABLE IF NOT EXISTS reservations (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    resource_id BIGINT NOT NULL,
    start_time DATETIME NOT NULL,
    end_time DATETIME NOT NULL,
    purpose VARCHAR(255) NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    rejection_reason VARCHAR(255),
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
    ON UPDATE CURRENT_TIMESTAMP,

    FOREIGN KEY (user_id) REFERENCES users(id),
    FOREIGN KEY (resource_id) REFERENCES resources(id),

    CHECK (end_time > start_time),
    CHECK (status IN (
           'PENDING',
           'APPROVED',
           'REJECTED',
           'CANCELLED',
           'COMPLETED',
           'NO_SHOW'
                     )),
    CHECK (
              status <> 'REJECTED'
              OR (
              rejection_reason IS NOT NULL
              AND CHAR_LENGTH(TRIM(rejection_reason)) > 0
    )
    )
    );
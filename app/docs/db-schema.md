# LionReserve DB 스키마 정의서

## 1. 테이블 목록

| NO | 테이블명 | 설명 |
|---|---|---|
| 1 | users | 직원 및 관리자 계정 관리 |
| 2 | resources | 회의실 및 공용 장비 공통 정보 관리 |
| 3 | room_details | 회의실 상세 정보 관리 |
| 4 | equipment_details | 공용 장비 상세 정보 관리 |
| 5 | reservations | 예약 정보 및 상태 관리 |

---

## 2. 테이블 상세 정의

### 2-1. users (회원)

| 컬럼명 | 데이터 타입 | 제약조건 | 설명 |
|---|---|---|---|
| id | BIGINT | PK, AI | 회원 고유 번호 |
| username | VARCHAR(50) | NOT NULL, UNIQUE | 로그인 아이디 |
| password | VARCHAR(255) | NOT NULL | BCrypt 해시 처리된 비밀번호 |
| name | VARCHAR(50) | NOT NULL | 직원 이름 |
| department | VARCHAR(100) | NOT NULL | 소속 부서 |
| role | VARCHAR(20) | NOT NULL, DEFAULT 'USER', CHECK | 사용자 권한 |
| created_at | DATETIME | NOT NULL, DEFAULT CURRENT_TIMESTAMP | 가입 일시 |
| updated_at | DATETIME | NOT NULL, DEFAULT CURRENT_TIMESTAMP, ON UPDATE CURRENT_TIMESTAMP | 수정 일시 |

### 2-2. resources (공유 자원)

| 컬럼명 | 데이터 타입 | 제약조건 | 설명 |
|---|---|---|---|
| id | BIGINT | PK, AI | 자원 고유 번호 |
| name | VARCHAR(100) | NOT NULL | 자원 이름 |
| type | VARCHAR(20) | NOT NULL, CHECK | 자원 유형 |
| description | TEXT | NULL | 자원 설명 |
| location | VARCHAR(100) | NOT NULL | 자원 위치 |
| status | VARCHAR(20) | NOT NULL, DEFAULT 'AVAILABLE', CHECK | 자원 이용 상태 |
| is_active | BOOLEAN | NOT NULL, DEFAULT TRUE | 활성화 여부 |
| created_at | DATETIME | NOT NULL, DEFAULT CURRENT_TIMESTAMP | 등록 일시 |
| updated_at | DATETIME | NOT NULL, DEFAULT CURRENT_TIMESTAMP, ON UPDATE CURRENT_TIMESTAMP | 수정 일시 |

### 2-3. room_details (회의실 상세)

| 컬럼명 | 데이터 타입 | 제약조건 | 설명 |
|---|---|---|---|
| resource_id | BIGINT | PK, FK (resources.id) | 자원 고유 번호 |
| capacity | INT | NOT NULL, CHECK (capacity > 0) | 최대 수용 인원 |
| facilities | VARCHAR(255) | NULL | 구비 비품 및 시설 |

### 2-4. equipment_details (공용 장비 상세)

| 컬럼명 | 데이터 타입 | 제약조건 | 설명 |
|---|---|---|---|
| resource_id | BIGINT | PK, FK (resources.id) | 자원 고유 번호 |
| category | VARCHAR(50) | NOT NULL | 장비 분류 |
| model_name | VARCHAR(100) | NOT NULL | 장비 모델명 |
| asset_number | VARCHAR(50) | NOT NULL, UNIQUE | 장비 관리 번호 |

### 2-5. reservations (예약)

| 컬럼명 | 데이터 타입 | 제약조건 | 설명 |
|---|---|---|---|
| id | BIGINT | PK, AI | 예약 고유 번호 |
| user_id | BIGINT | FK (users.id), NOT NULL | 예약 신청자 |
| resource_id | BIGINT | FK (resources.id), NOT NULL | 예약 대상 자원 |
| start_time | DATETIME | NOT NULL | 예약 시작 일시 |
| end_time | DATETIME | NOT NULL, CHECK (end_time > start_time) | 예약 종료 일시 |
| purpose | VARCHAR(255) | NOT NULL | 사용 목적 |
| status | VARCHAR(20) | NOT NULL, DEFAULT 'PENDING', CHECK | 예약 상태 |
| rejection_reason | VARCHAR(255) | NULL, CHECK (반려 시 필수) | 예약 반려 사유 |
| created_at | DATETIME | NOT NULL, DEFAULT CURRENT_TIMESTAMP | 예약 신청 일시 |
| updated_at | DATETIME | NOT NULL, DEFAULT CURRENT_TIMESTAMP, ON UPDATE CURRENT_TIMESTAMP | 예약 수정 일시 |

※ PK: 기본키 / FK: 외래키 / AI: AUTO_INCREMENT

---

## 3. 상태값 정의

| 테이블 | 컬럼 | 허용 값 |
|---|---|---|
| users | role | USER, ADMIN |
| resources | type | ROOM, EQUIPMENT |
| resources | status | AVAILABLE, MAINTENANCE, UNAVAILABLE |
| resources | is_active | TRUE, FALSE |
| reservations | status | PENDING, APPROVED, REJECTED, CANCELLED, COMPLETED, NO_SHOW |

※ role, type, status의 허용 값은 DB의 CHECK 제약조건으로 제한한다.

---

## 4. 테이블 연관관계

| 기준 테이블 | 대상 테이블 | 관계 | 설명 |
|---|---|---|---|
| users | reservations | 1:N | 한 명의 직원은 여러 예약을 신청할 수 있다. |
| resources | reservations | 1:N | 하나의 자원은 여러 예약 이력을 가질 수 있다. |
| resources | room_details | 1:0..1 | 회의실 유형의 자원은 회의실 상세 정보를 가진다. |
| resources | equipment_details | 1:0..1 | 장비 유형의 자원은 공용 장비 상세 정보를 가진다. |

---

## 5. 데이터 정합성 관리

### 5-1. 데이터베이스 제약조건

- UNIQUE 제약조건을 통해 회원 아이디 및 장비 관리 번호의 중복을 방지한다.
- FK 제약조건을 통해 회원, 자원 및 예약 간 참조 무결성을 유지한다.
- 회의실 수용 인원은 0보다 커야 한다.
- 예약 종료 시간은 시작 시간보다 늦어야 한다.
- 정의되지 않은 사용자 권한, 자원 유형 및 상태값을 제한한다.
- 예약 상태가 REJECTED인 경우 반려 사유는 NULL 또는 공백일 수 없다.

### 5-2. 애플리케이션 검증

- 예약 시간 중복 및 최대 예약 시간 검증
- 예약 가능 자원 상태 검증
- 예약 소유권 및 사용자 권한 검증
- 예약 상태 전이 및 승인 철회 조건 검증
- 트랜잭션 및 비관적 잠금을 통한 동시 예약 충돌 방지
- Soft Delete를 통한 기존 예약 이력 보존

---

## 7. 최종 스키마 변경 사항

- 실제 schema.sql에 적용된 기본값 및 CHECK 제약조건을 문서에 반영한다.
- 관리자 승인 철회는 기존 APPROVED 상태를 PENDING으로 변경하는 방식으로 구현한다.
- 승인 철회 기능 추가에 따른 별도의 테이블 및 컬럼 변경은 없다.
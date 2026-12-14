# LionReserve API 정의서

## 1. API 기본 정보

| 구분 | 내용 |
|---|---|
| API 방식 | REST API |
| Base URL | /api |
| 인증 방식 | Session 기반 인증 (JSESSIONID) |
| 보안 설정 | Spring Security, CSRF |
| 데이터 형식 | JSON |
| 시간 기준 | KST(Asia/Seoul), ISO-8601 |
| 서비스 주소 | http://localhost:8080 |
| Swagger UI | http://localhost:8080/swagger-ui/index.html |

### 인증 및 Swagger 테스트 방법

1. POST /api/auth/login을 호출하여 로그인한다.
2. 응답 헤더의 X-CSRF-TOKEN 값을 복사한다.
3. Swagger UI의 Authorize에 CSRF 토큰을 등록한다.
4. 사용자 권한에 맞는 API를 호출한다.
5. 계정 변경 시 새로 발급된 CSRF 토큰을 등록한다.

---

## 2. API 목록

### 2-1. 회원 및 인증

| 기능 | Method | URL | 권한 | 성공 코드 |
|---|---|---|---|---|
| 회원가입 | POST | /api/auth/signup | 공개 | 201 |
| 로그인 | POST | /api/auth/login | 공개 | 200 |
| 로그아웃 | POST | /api/auth/logout | USER, ADMIN | 204 |

### 2-2. 공유 자원

| 기능 | Method | URL | 권한 | 성공 코드 |
|---|---|---|---|---|
| 자원 목록 및 검색 | GET | /api/resources | USER, ADMIN | 200 |
| 자원 상세 조회 | GET | /api/resources/{id} | USER, ADMIN | 200 |
| 자원 등록 | POST | /api/admin/resources | ADMIN | 201 |
| 자원 수정 | PUT | /api/admin/resources/{id} | ADMIN | 200 |
| 자원 상태 변경 | PATCH | /api/admin/resources/{id}/status | ADMIN | 200 |
| 자원 비활성화 | DELETE | /api/admin/resources/{id} | ADMIN | 204 |

### 2-3. 일반 직원 예약

| 기능 | Method | URL | 권한 | 성공 코드 |
|---|---|---|---|---|
| 예약 신청 | POST | /api/reservations | USER | 201 |
| 본인 예약 목록 및 검색 | GET | /api/reservations | USER | 200 |
| 본인 예약 상세 조회 | GET | /api/reservations/{id} | USER | 200 |
| 예약 취소 | PATCH | /api/reservations/{id}/cancel | USER | 200 |

### 2-4. 관리자 예약

| 기능 | Method | URL | 권한 | 성공 코드 |
|---|---|---|---|---|
| 전체 예약 목록 및 검색 | GET | /api/admin/reservations | ADMIN | 200 |
| 예약 상세 조회 | GET | /api/admin/reservations/{id} | ADMIN | 200 |
| 예약 승인 | PATCH | /api/admin/reservations/{id}/approve | ADMIN | 200 |
| 예약 승인 철회 | PATCH | /api/admin/reservations/{id}/revoke | ADMIN | 200 |
| 예약 반려 | PATCH | /api/admin/reservations/{id}/reject | ADMIN | 200 |
| 반납 완료 | PATCH | /api/admin/reservations/{id}/complete | ADMIN | 200 |
| 노쇼 처리 | PATCH | /api/admin/reservations/{id}/no-show | ADMIN | 200 |

---

## 3. 주요 요청 및 응답 데이터

### 3-1. 요청 데이터

| 기능 | 요청 필드 |
|---|---|
| 회원가입 | username, password, name, department |
| 로그인 | username, password |
| 자원 등록 및 수정 | name, type, description, location, 유형별 상세 정보 |
| 회의실 상세 정보 | capacity, facilities |
| 공용 장비 상세 정보 | category, modelName, assetNumber |
| 자원 상태 변경 | status |
| 예약 신청 | resourceId, startTime, endTime, purpose |
| 예약 반려 | rejectionReason |

- 자원 수정 시 기존 자원 유형을 변경할 수 없다.
- 로그아웃, 자원 비활성화, 예약 취소, 승인, 승인 철회,
  반납 완료 및 노쇼 처리에는 요청 본문이 필요하지 않다.

### 3-2. 주요 요청 예시

#### 회의실 등록

```json
{
  "name": "API 테스트 회의실",
  "type": "ROOM",
  "description": "Swagger API 검증용 회의실",
  "location": "5층",
  "capacity": 10,
  "facilities": "화이트보드, 모니터"
}
```

#### 예약 신청

```json
{
  "resourceId": 3,
  "startTime": "2026-12-11T13:00:00",
  "endTime": "2026-12-11T14:00:00",
  "purpose": "Swagger API 예약 신청 테스트"
}
```

※ 실제 테스트에 사용한 데이터이며, 재실행 시 사용 가능한 자원 ID와 미래의 예약 시간을 입력해야 한다.

### 3-3. 응답 데이터

| 구분 | 응답 필드 |
|---|---|
| 자원 정보 | id, name, type, description, location, status, active, capacity, facilities, category, modelName, assetNumber |
| 예약 정보 | id, userId, resourceId, startTime, endTime, purpose, status, rejectionReason |
| 자원 등록 및 예약 신청 | id |
| 페이징 | content, totalElements, totalPages, number, size |
| 오류 | code, message |

- 자원 등록 및 예약 신청은 생성된 ID를 반환한다.
- 자원 유형에 해당하지 않는 상세 정보는 null로 반환한다.
- 회원가입, 로그인, 로그아웃, 정보 수정 및 상태 변경 API는 응답 본문을 반환하지 않는다.

#### 예약 상세 응답 예시

```json
{
  "id": 5,
  "userId": 5,
  "resourceId": 3,
  "startTime": "2026-12-11T13:00:00",
  "endTime": "2026-12-11T14:00:00",
  "purpose": "Swagger API 예약 신청 테스트",
  "status": "PENDING",
  "rejectionReason": null
}
```

#### 공통 오류 응답 예시

```json
{
  "code": "CONFLICT",
  "message": "해당 시간에 이미 예약된 자원입니다."
}
```

---

## 4. 조건 검색 및 페이징

### 4-1. 자원 검색

대상 API: GET /api/resources

| 파라미터 | 설명 |
|---|---|
| type | 자원 유형 |
| status | 자원 상태 |
| name | 자원 이름 부분 일치 |
| location | 자원 위치 부분 일치 |
| minCapacity | 회의실 최소 수용 인원 |

### 4-2. 예약 검색

대상 API:

- GET /api/reservations
- GET /api/admin/reservations

| 파라미터 | 설명 |
|---|---|
| status | 예약 상태 |
| startDate | 조회 시작 날짜(yyyy-MM-dd) |
| endDate | 조회 종료 날짜(yyyy-MM-dd) |
| resourceId | 자원 ID |

### 4-3. 공통 페이징

| 파라미터 | 기본값 | 허용 범위 |
|---|---|---|
| page | 0 | 0 이상 |
| size | 10 | 1~100 |

- 모든 검색 조건은 선택 입력이다.
- 예약 검색은 조회 기간과 예약 시간이 겹치는 데이터를 반환한다.

---

## 5. 상태값 및 HTTP 상태 코드

### 5-1. 상태값

| 구분 | 허용 값 |
|---|---|
| 사용자 권한 | USER, ADMIN |
| 자원 유형 | ROOM, EQUIPMENT |
| 자원 상태 | AVAILABLE, MAINTENANCE, UNAVAILABLE |
| 예약 상태 | PENDING, APPROVED, REJECTED, CANCELLED, COMPLETED, NO_SHOW |

### 5-2. HTTP 상태 코드

| 코드 | 의미 | 적용 기준 |
|---|---|---|
| 200 | OK | 조회, 수정 및 상태 변경 성공 |
| 201 | Created | 회원가입, 자원 등록, 예약 신청 성공 |
| 204 | No Content | 로그아웃, 자원 비활성화 성공 |
| 400 | Bad Request | 잘못된 입력값 및 요청 조건 |
| 401 | Unauthorized | 인증 실패 및 미인증 접근 |
| 403 | Forbidden | 권한 부족, 타인 예약 접근, CSRF 검증 실패 |
| 404 | Not Found | 존재하지 않거나 조회할 수 없는 데이터 |
| 409 | Conflict | 중복 등록, 중복 예약 및 상태 충돌 |
| 500 | Internal Server Error | 예상하지 못한 서버 내부 오류 |

---

## 6. 최종 API 검증 결과

### 6-1. 전체 API 검증

| 분류 | 전체 API | 정상 응답 확인 | 결과 |
|---|---:|---:|---|
| 회원 및 인증 | 3 | 3 | PASS |
| 공유 자원 | 6 | 6 | PASS |
| 일반 직원 예약 | 4 | 4 | PASS |
| 관리자 예약 | 7 | 7 | PASS |
| **합계** | **20** | **20** | **PASS** |

### 6-2. 주요 비즈니스 규칙 검증

| 테스트 항목 | 예상 코드 | 실제 코드 | 결과 |
|---|---|---|---|
| 비활성화 자원 상세 조회 차단 | 404 | 404 | PASS |
| 존재하지 않거나 비활성화된 자원 예약 차단 | 404 | 404 | PASS |
| 동일 자원 중복 예약 차단 | 409 | 409 | PASS |
| 연속 예약 허용 | 201 | 201 | PASS |
| 이용 시작 전 노쇼 처리 차단 | 409 | 409 | PASS |
| 이용 시작 후 노쇼 처리 | 200 | 200 | PASS |

### 6-3. 예약 상태 전이 검증

| 예약 ID | 테스트 항목 | 기존 상태 | 최종 상태 | 결과 |
|---|---|---|---|---|
| 5 | 예약 취소 | PENDING | CANCELLED | PASS |
| 6 | 예약 승인 철회 | APPROVED | PENDING | PASS |
| 7 | 예약 반려 | PENDING | REJECTED | PASS |
| 8 | 노쇼 처리 | APPROVED | NO_SHOW | PASS |
| 9 | 반납 완료 | APPROVED | COMPLETED | PASS |

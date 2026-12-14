# LionReserve

### 사내 회의실 · 공용 장비 예약 관리 시스템

> `(주)라이온테크` 총무팀의 가상 의뢰를 기반으로 공유 자원의 이중 예약, 노쇼 및 미반납 문제를 해결하기 위해 개발한 예약 관리 시스템


---

## 1. 프로젝트 정보

| 구분 | 내용 |
|---|---|
| 서비스명 | LionReserve |
| 개발자 | 이현호 |
| 개발 형태 | 개인 프로젝트 |
| 개발 기간 | 2026.12.04 ~ 2026.12.11 |
| 목표 완료일 | 2026.12.10 |
| 프로젝트 관리 | GitHub Issues, GitHub Projects |
| GitHub Repository | [Proj-Part2-LeeHyunHo](https://github.com/LIKELION-CLD09/Proj-Part2-LeeHyunHo) |
| 작동 시연 영상 | [LionReserve 작동 시연 영상](https://youtu.be/nuOADkZYQiE) |

### 개발 목적

- 공유 자원의 예약 현황을 통합 관리하고 이중 예약 방지
- 일반 직원과 관리자의 권한 및 접근 범위 분리
- 예약 신청부터 승인, 반납 완료, 노쇼까지의 상태 관리
- Docker 기반의 일관된 서비스 실행 환경 구축

---

## 2. 기술 스택 및 선택 이유

| 영역 | 사용 기술 | 선택 및 설계 이유 |
|---|---|---|
| Backend | Java 21, Spring Boot 3.5.6, Gradle | REST API 및 비즈니스 로직 구현 |
| Frontend | HTML, CSS, JavaScript | 별도 프론트엔드 서버 없이 API 연동 |
| Database | MySQL 8.0, Spring Data JPA | 관계형 데이터 관리 및 영속성 처리 |
| Security | Spring Security, Session, BCrypt, CSRF | 단일 서버 환경에 적합한 인증 및 접근 제어 |
| API Docs | Swagger UI, Springdoc OpenAPI | API 문서화 및 기능 검증 |
| Infrastructure | Docker, Docker Compose | 일관된 실행 환경 및 컨테이너 통합 관리 |
| Version Control | Git, GitHub | 소스 코드 및 개발 이력 관리 |

---

## 3. 시스템 아키텍처

![LionReserve Architecture](./docs/images/Architecture-final.png)

### 3-1. 인프라 구성

| 구성 요소 | 주요 역할 |
|---|---|
| App Container | Spring Boot 애플리케이션 및 정적 프론트엔드 실행 |
| DB Container | MySQL 기반 회원, 자원 및 예약 데이터 관리 |
| Docker Network | 서비스 이름을 활용한 컨테이너 간 내부 통신 |
| Docker Volume | 컨테이너 재생성 이후에도 DB 데이터 유지 |
| Healthcheck | DB 정상 기동 확인 후 애플리케이션 실행 |
| Environment | 환경변수를 통한 DB 접속 정보 및 초기 계정 관리 |
| Multi-stage Build | 빌드 환경과 실행 환경 분리를 통한 이미지 구성 |

### 3-2. 주요 설계 사항

- 애플리케이션과 데이터베이스를 독립된 컨테이너로 분리
- 애플리케이션 포트(8080)만 호스트에 공개
- 데이터베이스 포트(3306)는 내부 네트워크에서 사용
- Named Volume을 활용한 데이터 영속성 확보
- `.env` 파일을 활용한 민감 설정 정보 분리
- Multi-stage Dockerfile을 활용한 빌드 및 실행 환경 분리

### 3-3. 데이터베이스 ERD

![LionReserve ERD](./docs/images/ERD.png)

회원, 공유 자원, 회의실 상세 정보, 공용 장비 상세 정보,
예약 정보를 중심으로 관계형 데이터베이스를 구성하였다.

상세 테이블 구조는 [DB 스키마 정의서](./docs/db-schema.md)를 참고한다.

---

## 4. Docker Compose 실행 방법

### 4-1. 실행 환경

- Git
- Docker Desktop 또는 Docker Engine
- Docker Compose V2

별도의 Java 및 MySQL 설치 없이 Docker 환경에서 실행할 수 있다.

### 4-2. 서비스 실행

```bash
# 1. 저장소 클론
git clone https://github.com/LIKELION-CLD09/Proj-Part2-LeeHyunHo.git
cd Proj-Part2-LeeHyunHo

# 2. 환경변수 설정
cp .env.example .env

# 3. 빌드 및 실행
docker compose up -d --build
```

필요한 환경변수는 `.env.example`을 참고하여 설정한다.

### 4-3. 접속 주소

| 구분 | 주소 |
|---|---|
| 웹 서비스 | [http://localhost:8080](http://localhost:8080) |
| Swagger UI | [http://localhost:8080/swagger-ui/index.html](http://localhost:8080/swagger-ui/index.html) |

### 4-4. 초기 테스트 계정

| 역할 | 아이디 | 비밀번호 | 주요 기능 |
|---|---|---|---|
| 관리자 (ADMIN) | admin | 환경변수 설정값 | 자원 및 전체 예약 관리 |
| 일반 직원 1 (USER) | user1 | 환경변수 설정값 | 예약 신청 및 본인 예약 관리 |
| 일반 직원 2 (USER) | user2 | 환경변수 설정값 | 사용자별 예약 및 권한 검증 |

초기 실행 시 테스트 계정과 공유 자원 데이터가 생성된다.
계정 비밀번호는 `.env` 및 `.env.example` 설정을 참고한다.

### 4-5. 컨테이너 상태 확인 및 종료

```bash
# 컨테이너 상태 확인
docker compose ps

# 실행 로그 확인
docker compose logs -f

# 서비스 종료
docker compose down
```

### 4-6. 클린 기동

```bash
docker compose down -v
docker compose up -d --build
```

> **주의:** `docker compose down -v`는 데이터베이스 볼륨까지
> 삭제하므로 데이터 초기화 및 클린 기동 검증 시에만 사용한다.

---

## 5. 구현 범위

### 5-1. 사용자별 주요 기능

| 구분 | 주요 기능 |
|---|---|
| 비회원 | 회원가입, 로그인 |
| 일반 직원 | 자원 조회 및 검색, 예약 신청, 본인 예약 조회 및 취소 |
| 관리자 | 자원 등록·수정·상태 변경·비활성화, 전체 예약 조회, 승인·철회·반려·반납·노쇼 처리 |

### 5-2. 구현 범위 요약

| 우선순위 | 기능 항목 | 구현 여부 |
|---|---|:---:|
| 필수 | 회원가입, 로그인, 로그아웃 및 역할 기반 접근 제어 | ✅ |
| 필수 | 회의실 및 공용 장비 등록·조회·수정·비활성화 | ✅ |
| 필수 | 예약 시간 유효성 검증 및 이중 예약 차단 | ✅ |
| 필수 | 본인 예약 조회 및 취소 | ✅ |
| 필수 | 관리자 예약 승인·반려·반납 완료·노쇼 처리 | ✅ |
| 권장 | 입력값 검증 및 공통 예외 응답 | ✅ |
| 권장 | 조건 검색 및 페이징 | ✅ |
| 권장 | Swagger 기반 API 문서화 | ✅ |
| 권장 | Multi-stage Dockerfile 및 Docker Compose | ✅ |
| 선택 | 웹 프론트엔드 구현 및 API 연동 | ✅ |
| 추가 | 관리자 예약 승인 철회 | ✅ |
| 선택 | 자동화 테스트 및 동시 요청 검증 | 미수행 |

### 5-3. 핵심 비즈니스 규칙

- 동일 자원의 유효 예약 시간 중복 차단
- 기존 예약 종료 시간과 신규 예약 시작 시간이 동일한 연속 예약 허용
- 비활성화되거나 이용할 수 없는 자원의 예약 제한
- 일반 직원의 본인 예약에 대한 조회 및 취소 권한 제한
- 예약 상태 및 이용 시간에 따른 관리자 처리 제한

세부 처리 조건은 [서비스 운영 정책](./docs/policy.md)을 참고한다.

---

## 6. 기능 및 실행 환경 검증

### 6-1. Swagger API 검증

| API 분류 | 전체 | 성공 | 결과 |
|---|---:|---:|:---:|
| 회원 및 인증 | 3 | 3 | PASS |
| 공유 자원 | 6 | 6 | PASS |
| 일반 직원 예약 | 4 | 4 | PASS |
| 관리자 예약 | 7 | 7 | PASS |
| **합계** | **20** | **20** | **PASS** |

### 6-2. 주요 검증 결과

| 검증 항목 | 결과 |
|---|:---:|
| Docker Compose 클린 기동 | PASS |
| 웹 서비스 및 Swagger UI 접속 | PASS |
| 일반 직원 및 관리자 로그인 | PASS |
| Session 및 CSRF 토큰 기반 API 호출 | PASS |
| 중복 예약 차단 및 연속 예약 허용 | PASS |
| 비활성화 자원 상세 조회 제한 | PASS |
| 예약 승인 및 승인 철회 | PASS |
| 예약 취소 및 반려 사유 저장 | PASS |
| 반납 완료 및 노쇼 상태 변경 | PASS |
| 이용 시작 이전 노쇼 처리 차단 | PASS |

Docker Compose 환경에서 전체 20개 API의 정상 응답과
주요 비즈니스 규칙 및 예약 상태 변경 결과를 확인하였다.

상세 검증 결과는 [API 정의서](./docs/api.md)를 참고한다.

---

## 7. 프로젝트 문서

| 문서 | 주요 내용 |
|---|---|
| [요구사항 정의서](./docs/requirements.md) | 기능 및 비기능 요구사항, 구현 범위 |
| [서비스 운영 정책](./docs/policy.md) | 인증, 자원 및 예약 관리 정책 |
| [DB 스키마 정의서](./docs/db-schema.md) | 테이블 구조 및 제약조건 |
| [ERD](./docs/erd.md) | 데이터베이스 관계 설계 |
| [API 정의서](./docs/api.md) | API 명세 및 Swagger 검증 결과 |
| [시스템 구성도](./docs/images/Architecture-final.png) | Docker 기반 서비스 배포 구조 |
| [트러블슈팅 및 프로젝트 회고](./docs/RETROSPECTIVE.md) | 주요 설계 결정, 문제 해결 과정, 향후 개선점 및 KPT 회고 |

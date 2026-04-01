# TeethCure Backend 포팅 매뉴얼

## 목차
1. [개발 환경 요구사항](#1-개발-환경-요구사항)
2. [프로젝트 클론 및 초기 설정](#2-프로젝트-클론-및-초기-설정)
3. [환경 변수 설정](#3-환경-변수-설정)
4. [로컬 실행 방법](#4-로컬-실행-방법)
5. [운영 서버 배포 (Docker)](#5-운영-서버-배포-docker)
6. [프로젝트 구조](#6-프로젝트-구조)
7. [주요 의존성](#7-주요-의존성)
8. [데이터베이스 마이그레이션](#8-데이터베이스-마이그레이션)
9. [API 엔드포인트](#9-api-엔드포인트)
10. [자주 발생하는 문제 해결](#10-자주-발생하는-문제-해결)

---

## 1. 개발 환경 요구사항
| 항목 | 버전 |
|------|------|
| Java | 21 (LTS) |
| Spring Boot | 3.5.11 |
| Build Tool | Gradle |
| Database | MySQL 8.0 |
| Docker | 20.x 이상 |
| Docker Compose | 2.x 이상 |

---

## 2. 프로젝트 클론 및 초기 설정

```bash
git clone <repository-url>
cd teeth-cure/backend
```

### 로컬 프로파일 설정 파일 생성
`src/main/resources/application-local.yaml` 파일을 직접 생성해야 합니다 (git에 포함되지 않음):

```yaml

spring:
  datasource:
    url: jdbc:mysql://localhost:3306/{DB_NAME}?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Seoul
    username: {DB_USER}
    password: {DB_PASSWORD}
    driver-class-name: com.mysql.cj.jdbc.Driver

  jpa:
    hibernate:
      ddl-auto: validate
    show-sql: true
    properties:
      hibernate:
        format_sql: true

  flyway:
    enabled: true
    baseline-on-migrate: true
```



---

## 3. 환경 변수 설정

### 공통 환경 변수

| 변수명 | 설명 | 예시 |
|--------|------|------|
| `SECRET_KEY` | JWT 서명에 사용할 시크릿 키 (256bit 이상) | `your-secret-key-here` |
| `EXPIRATION_MILLIS` | JWT Access Token 만료 시간 (밀리초) | `86400000` (24시간) |
| `PHOTO_BASE_URL` | 사진 리소스 접근 Base URL | `https://j14b208.p.ssafy.io/teeth-cure/photos` |
| `LOCAL_PATH` | 사진 파일 저장 로컬 경로 | `/home/ubuntu/teeth-cure/photos` |
| `VIDEO_PATH` | 캐릭터 스토리 영상 접근 Base URL | `https://j14b208.p.ssafy.io/teeth-cure/characters/videos` |


### 운영(Docker) 추가 환경 변수


| 변수명 | 설명 | 예시 |
|--------|------|------|
| `APP_PORT` | 백엔드 외부 포트 | `8080` |
| `DB_NAME` | MySQL 데이터베이스 이름 | `teeth-cure-db` |
| `DB_USER` | MySQL 사용자 | `teethcure` |
| `DB_PASSWORD` | MySQL 사용자 비밀번호 | `password123` |
| `DB_ROOT_PASSWORD` | MySQL root 비밀번호 | `rootpassword` |
| `SPRING_DATASOURCE_URL` | MySQL JDBC URL | `jdbc:mysql://teeth-cure-db:3306/teeth-cure-db?useSSL=false&...` |
| `SPRING_DATASOURCE_USERNAME` | DB 사용자 | `teethcure` |
| `SPRING_DATASOURCE_PASSWORD` | DB 비밀번호 | `password123` |

### .env 파일 예시

운영 서버 배포 시 `backend/` 폴더에 `.env` 파일을 생성합니다:

```env
# App Settings
APP_PORT=8080

# Database Settings
DB_NAME=teeth-cure-db
DB_ROOT_PASSWORD=root-password
DB_USER=app-user
DB_PASSWORD=app-password
EXPIRATION_MILLIS=15552000000
SECRET_KEY=c2lsdmVyLXN0YXJkdXN0LXNwcmluZy1ib290LWp3dC10dXRvcmlhbC1zZWNyZXQtZ2VuZXJhdGVkLWJ5LXNlb3llb24
PHOTO_BASE_URL=https://j14b208.p.ssafy.io/teeth-cure/photos
LOCAL_PATH=/home/ubuntu/teeth-cure/photos
VIDEO_PATH=/home/ubuntu/teeth-cure/characters/videos
SERVER_PORT=8080
```

---

## 4. 로컬 실행 방법

### 1) MySQL 로컬 실행 (Docker 사용)

```bash
docker run -d \
  --name teeth-cure-db-local \
  -e MYSQL_DATABASE=teethcure \
  -e MYSQL_ROOT_PASSWORD=root \
  -e MYSQL_USER=teethcure \
  -e MYSQL_PASSWORD=teethcure \
  -p 3306:3306 \
  mysql:8.0
```



### 2) 환경 변수 설정 후 애플리케이션 실행

```bash
export SECRET_KEY=local-dev-secret-key
export EXPIRATION_MILLIS=86400000
export PHOTO_BASE_URL=http://localhost:8080/photos
export LOCAL_PATH=/tmp/teeth-cure/photos
export VIDEO_PATH=https://j14b208.p.ssafy.io/teeth-cure/characters/videos

./gradlew bootRun --args='--spring.profiles.active=local'
```

### 3) IDE (IntelliJ IDEA)에서 실행

Run Configuration에서 아래 VM 옵션 또는 환경 변수를 설정합니다

- **Active profiles**: `local`
- **Environment Variables**: 위 환경 변수들 설정

---

## 5. 운영 서버 배포 (Docker)

### 사전 준비

```bash
# EC2 서버에 SSH 접속
ssh -i {pem키경로} ubuntu@j14b208.p.ssafy.io


# 프로젝트 디렉토리 이동
cd /path/to/teeth-cure/backend

# 사진 저장 디렉토리 생성
mkdir -p /home/ubuntu/teeth-cure/characters/photos
```

### .env 파일 생성

```bash
vi .env
# 위의 .env 파일 예시 내용 입력 후 저장
```

### Docker Compose로 실행

```bash
# 빌드 및 실행
docker-compose -f docker-compose-prod.yaml up -d --build

# 로그 확인
docker-compose -f docker-compose-prod.yaml logs -f backend

# 컨테이너 상태 확인
docker compose -f docker-compose-prod.yaml ps
```

### 컨테이너 구성

| 컨테이너 | 이미지 | 포트 | 역할 |
|---------|--------|------|------|
| `teeth-cure-app` | Dockerfile (Java 21 Alpine) | `${APP_PORT}:8080` | Spring Boot 애플리케이션 |
| `teeth-cure-db` | mysql:8.0 | 내부 전용 | MySQL 데이터베이스 |


### 업데이트 배포

```bash
# 코드 변경 후
git pull

# 재빌드 및 재시작
docker compose -f docker-compose-prod.yaml up -d --build backend
```

---

## 6. 프로젝트 구조

```
backend/
├── src/main/java/com/example/backend/
│   ├── BackendApplication.java              # 애플리케이션 진입점
│   ├── account/                             # 계정(회원가입/로그인)
│   │   ├── application/AccountService.java
│   │   ├── domain/                          # Account, Password 엔티티
│   │   └── presentation/AccountController.java
│   ├── auth/                                # JWT 인증
│   │   ├── TokenService.java                # 토큰 생성/검증
│   │   ├── BearerTokenExtractor.java        # Authorization 헤더 파싱
│   │   ├── AuthArgumentResolver.java        # @Auth 어노테이션 처리
│   │   └── config/AuthConfig.java
│   ├── profile/                             # 프로필/양치/사진
│   │   ├── application/
│   │   │   ├── ProfileService.java
│   │   │   ├── BrushingService.java
│   │   │   └── PhotoService.java
│   │   ├── domain/                          # Profile, BrushingLog, Photo 엔티티
│   │   └── presentation/
│   │       ├── ProfileController.java
│   │       ├── BrushingController.java
│   │       └── PhotoController.java
│   ├── region/                              # 지역/캐릭터
│   │   ├── application/
│   │   │   ├── RegionService.java
│   │   │   └── CharacterService.java
│   │   ├── domain/                          # Region, Character 엔티티
│   │   └── presentation/
│   │       ├── RegionController.java
│   │       └── CharacterController.java
│   ├── global/                              # 공통 설정
│   │   ├── config/JpaConfig.java
│   │   ├── domain/BaseDomain.java           # createdAt/updatedAt 공통 필드
│   │   └── exception/                       # 전역 예외 처리
│   └── deployment/
│       └── controller/HealthCheckController.java
├── src/main/resources/
│   ├── application.yaml                     # 기본 설정 (프로파일: local)
│   ├── application-prod.yaml                # 운영 설정
│   ├── application-local.yaml               # 로컬 설정 (git 제외, 직접 생성)
│   ├── logback-spring.xml                   # 로그 설정
│   └── db/migration/                        # Flyway 마이그레이션 SQL
│       ├── V1__init.sql
│       ├── V2__insert_default_regions_and_characters.sql
│       ├── V3__update_ddl_and_data_delete.sql
│       ├── V4__add_current_play_regions_fk_to_profiles.sql
│       └── V5__update_characters_and_regions.sql
├── build.gradle                             # 빌드 설정
├── Dockerfile                               # Docker 이미지 빌드
├── docker-compose-prod.yaml                 # 운영 Docker Compose
└── .env                                     # 환경 변수 (git 제외, 직접 생성)
```

---

## 7. 주요 의존성

| 라이브러리 | 버전 | 용도 |
|-----------|------|------|
| Spring Boot | 3.5.11 | 애플리케이션 프레임워크 |
| Spring Data JPA | Boot 관리 | ORM (Hibernate) |
| Spring Web | Boot 관리 | REST API |
| Spring Validation | Boot 관리 | 요청 유효성 검사 |
| MySQL Connector J | Boot 관리 | MySQL 8.0 드라이버 |
| Flyway Core + MySQL | Boot 관리 | DB 마이그레이션 |
| JJWT | 0.12.6 | JWT 토큰 생성/검증 |
| Lombok | Boot 관리 | 보일러플레이트 코드 제거 |
| Spring Actuator | Boot 관리 | 애플리케이션 모니터링 |
| Micrometer Prometheus | Boot 관리 | 메트릭 수집 |

---

## 8. 데이터베이스 마이그레이션

Flyway를 사용하여 DB 스키마를 자동으로 관리합니다.
마이그레이션 파일 위치: `src/main/resources/db/migration/`

| 파일 | 내용 |
|------|------|
| `V1__init.sql` | 테이블 생성 (accounts, profiles, regions, characters, brushing_logs, photos) |
| `V2__insert_default_regions_and_characters.sql` | 기본 지역/캐릭터 데이터 삽입 |
| `V3__update_ddl_and_data_delete.sql` | 스키마 수정 및 데이터 정리 |
| `V4__add_current_play_regions_fk_to_profiles.sql` | profiles 테이블 FK 추가 |
| `V5__update_characters_and_regions.sql` | 캐릭터 이름/설명/이미지 URL 업데이트 |

> 애플리케이션 실행 시 Flyway가 자동으로 미적용 마이그레이션을 순서대로 실행합니다.
> 최종 V8 버전까지 작성했습니다.

---

## 9. API 엔드포인트

### 계정

| 메서드 | 경로 | 설명 |
|--------|------|------|
| POST | `/api/accounts/signup` | 회원가입 |
| POST | `/api/accounts/login` | 로그인 (JWT 발급) |

### 프로필

| 메서드 | 경로 | 설명 |
|--------|------|------|
| GET | `/api/profiles` | 프로필 목록 조회 |
| POST | `/api/profiles` | 프로필 생성 |
| PUT | `/api/profiles/{profileId}` | 프로필 수정 |
| DELETE | `/api/profiles/{profileId}` | 프로필 삭제 |


### 캐릭터 / 도감

| 메서드 | 경로 | 설명 |
|--------|------|------|
| GET | `/api/characters` | 전체 캐릭터 목록 |
| GET | `/api/collections/all?profileId={id}` | 보유 캐릭터 목록 |
| GET | `/api/collections/detail?profileId={id}&characterId={id}` | 캐릭터 상세 + 스토리 영상 URL |
| PUT | `/api/collections/select` | 메인 캐릭터 변경 |
| GET | `/api/collections/{characterId}/story-video` | 스토리 영상 스트리밍 |

### 양치

| 메서드 | 경로 | 설명 |
|--------|------|------|
| GET | `/api/brushing/ready?profileId={id}` | 양치 준비 정보 (메인 캐릭터, 구조 캐릭터) |
| POST | `/api/brushing/result` | 양치 결과 전송 |

### 사진

| 메서드 | 경로 | 설명 |
|--------|------|------|
| POST | `/api/photos` | 양치 사진 업로드 |
| GET | `/api/photos?profileId={id}` | 사진 목록 조회 |

### 인증

모든 API는 로그인 후 발급된 JWT를 헤더에 포함해야 합니다(회원가입, 로그인 제외): 

```
Authorization: Bearer {accessToken}
```

### 모니터링

| 경로 | 설명 |
|------|------|
| `/actuator/prometheus` | Prometheus 메트릭 |
| `/health` | 헬스 체크 |

---

## 10. 자주 발생하는 문제 해결

### Flyway 마이그레이션 실패

```
FlywayException: Found non-empty schema(s) but no schema history table
```

`application-prod.yaml`에 `baseline-on-migrate: true`가 설정되어 있는지 확인합니다.

### JPA Validation 오류 (`ddl-auto: validate`)

엔티티와 실제 DB 스키마가 맞지 않을 때 발생합니다. Flyway 마이그레이션이 모두 적용되었는지 확인합니다:

```sql
SELECT * FROM flyway_schema_history ORDER BY installed_rank;
```

### MySQL 한글 깨짐

MySQL 컨테이너가 `utf8mb4`로 설정되어 있는지 확인합니다. docker-compose의 DB 환경 변수에 아래 추가:

```yaml
MYSQL_CHARSET: utf8mb4
MYSQL_COLLATION: utf8mb4_unicode_ci
```

또는 직접 접속하여 확인:

```sql
SHOW VARIABLES LIKE 'character_set%';
```

### Docker 빌드 시 Gradle 다운로드 실패

네트워크 문제로 Gradle wrapper 다운로드가 실패하는 경우:

```bash
# Gradle 캐시 초기화 후 재시도
./gradlew --stop
docker compose -f docker-compose-prod.yaml build --no-cache backend
```

### JWT 인증 오류 (401 Unauthorized)

- `SECRET_KEY` 환경 변수가 올바르게 설정되었는지 확인
- 토큰 만료 여부 확인 (`EXPIRATION_MILLIS` 값)
- Authorization 헤더 형식: `Bearer {token}` (공백 포함)


### 사진 업로드 실패

`LOCAL_PATH` 디렉토리가 존재하고 쓰기 권한이 있는지 확인:

```bash
mkdir -p /home/ubuntu/teeth-cure/photos
chmod 755 /home/ubuntu/teeth-cure/photos
```
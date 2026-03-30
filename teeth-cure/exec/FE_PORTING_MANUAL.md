# TeethCure Frontend 포팅 매뉴얼

## 목차

1. [개발 환경 요구사항](#1-개발-환경-요구사항)
2. [프로젝트 클론 및 초기 설정](#2-프로젝트-클론-및-초기-설정)
3. [local.properties 설정](#3-localproperties-설정)
4. [빌드 및 실행](#4-빌드-및-실행)
5. [프로젝트 구조](#5-프로젝트-구조)
6. [주요 의존성](#6-주요-의존성)
7. [권한 및 매니페스트 설정](#7-권한-및-매니페스트-설정)
8. [API 연동](#8-api-연동)
9. [자주 발생하는 문제 해결](#9-자주-발생하는-문제-해결)

---

## 1. 개발 환경 요구사항

| 항목 | 버전 |
|------|------|
| Android Studio | Ladybug (2024.2.x) 이상 권장 |
| JDK | 17 이상 |
| Android SDK | API 35 (Android 15) |
| Gradle | 9.0.0 (wrapper로 자동 관리) |
| Android Gradle Plugin | 8.7.3 |
| Kotlin | 2.0.21 |
| Min SDK | 26 (Android 8.0) |
| Target SDK | 35 (Android 15) |

### Android Studio SDK Manager에서 설치 필요

- **SDK Platforms**: Android 15 (API 35)
- **SDK Tools**: Android SDK Build-Tools 35, Android Emulator, Android SDK Platform-Tools

---

## 2. 프로젝트 클론 및 초기 설정

```bash
git clone <repository-url>
cd teeth-cure/frontend
```

Android Studio에서 `teeth-cure/frontend` 폴더를 열면 Gradle sync가 자동으로 실행됩니다.

---

## 3. local.properties 설정

`local.properties`는 **버전 관리에 포함되지 않으므로** 직접 생성해야 합니다.

프로젝트 루트(`frontend/`)에 `local.properties` 파일을 생성하고 아래 내용을 작성합니다:

```properties
# Android SDK 경로 (Android Studio가 자동 생성, 환경에 맞게 수정)
sdk.dir=C\:\\Users\\{사용자명}\\AppData\\Local\\Android\\Sdk

# 백엔드 API 서버 Base URL
profileApiBaseUrl=https://j14b208.p.ssafy.io
```

> **주의**: `profileApiBaseUrl`은 빌드 시 `BuildConfig.PROFILE_API_BASE_URL`로 주입됩니다.
> 서버 URL이 변경된 경우 이 값을 수정 후 재빌드해야 합니다.

### Mac/Linux 환경에서의 sdk.dir 예시

```properties
sdk.dir=/Users/{사용자명}/Library/Android/sdk
```

---

## 4. 빌드 및 실행

### Android Studio에서 실행

1. Android Studio에서 프로젝트 열기
2. Gradle Sync 완료 대기
3. 상단 Run 버튼 클릭 또는 `Shift+F10`

### 커맨드라인 빌드

```bash
# Debug APK 빌드
./gradlew assembleDebug

# 연결된 기기에 설치 및 실행
./gradlew installDebug
```

빌드된 APK 위치: `app/build/outputs/apk/debug/app-debug.apk`

---

## 5. 프로젝트 구조

```
frontend/
├── app/
│   ├── src/main/
│   │   ├── java/com/teethcure/demo/
│   │   │   ├── MainActivity.kt                  # 앱 진입점
│   │   │   ├── TeethCureApp.kt                  # 메인 Composable, 화면 전환 관리
│   │   │   ├── TeethCureViewModel.kt            # 메인 ViewModel (상태 관리)
│   │   │   ├── Theme.kt                         # 앱 테마 정의
│   │   │   ├── SplashScreen.kt                  # 스플래시 화면
│   │   │   ├── MyPageScreen.kt                  # 마이페이지 (프로필 관리)
│   │   │   ├── WorldMapJourneyScreen.kt         # 월드맵 / 캐릭터 도감
│   │   │   ├── InstructionScreens.kt            # 양치 안내 화면
│   │   │   ├── GameCatalog.kt                   # 캐릭터/지역 메타데이터
│   │   │   ├── StrokeCounter.kt                 # 양치 스트로크 카운팅
│   │   │   ├── AssetImageLoader.kt              # Assets 이미지 로더
│   │   │   ├── CharacterRepository.kt           # 캐릭터 API 통신
│   │   │   ├── ProfileRepository.kt             # 프로필 API 통신
│   │   │   ├── brushing/                        # 양치 분석 관련
│   │   │   │   ├── BrushingAnalyzer.kt
│   │   │   │   └── BrushingResultScreens.kt
│   │   │   ├── filter/                          # 카메라 필터/오버레이
│   │   │   │   ├── PngFilterOverlay.kt
│   │   │   │   ├── CharacterHatOverlay.kt
│   │   │   │   └── engine/
│   │   │   ├── photo/                           # 사진 촬영/저장
│   │   │   │   ├── BrushingPhotoCapture.kt
│   │   │   │   ├── BrushingPhotoRepository.kt
│   │   │   │   └── PhotoApiRepository.kt
│   │   │   ├── tracker/                         # 얼굴/손 트래킹
│   │   │   │   ├── FaceTracker.kt
│   │   │   │   └── HandMouthTracker.kt
│   │   │   └── gargle/                          # 가글 화면
│   │   │       └── GargleScreen.kt
│   │   ├── assets/
│   │   │   ├── characters/                      # 캐릭터 이미지 (정상 상태)
│   │   │   ├── Bad_characters/                  # 캐릭터 이미지 (세균 상태)
│   │   │   ├── models/                          # MediaPipe ML 모델 파일
│   │   │   ├── world_map/                       # 월드맵 그래픽
│   │   │   ├── gargle/                          # 가글 화면 에셋
│   │   │   ├── instructions/                    # 안내 이미지
│   │   │   └── characters_filter/               # 필터 오버레이 에셋
│   │   ├── res/
│   │   │   ├── values/themes.xml                # 앱 테마
│   │   │   ├── values/colors.xml                # 색상 정의
│   │   │   ├── font/                            # 커스텀 폰트
│   │   │   └── layout/                          # XML 레이아웃 (가이드뷰 등)
│   │   └── AndroidManifest.xml
│   └── build.gradle.kts                         # 앱 빌드 설정
├── build.gradle.kts                             # 프로젝트 빌드 설정
├── gradle.properties                            # Gradle JVM 설정
├── local.properties                             # 로컬 환경 설정 (git 제외)
└── gradle/wrapper/gradle-wrapper.properties     # Gradle 버전 설정
```

---

## 6. 주요 의존성

### UI

| 라이브러리 | 버전 | 용도 |
|-----------|------|------|
| Jetpack Compose BOM | 2025.01.01 | Compose UI 프레임워크 |
| Material3 | BOM 관리 | UI 컴포넌트 |
| Coil | 2.7.0 | 이미지 로딩 (URL, Assets) |

### Android Core

| 라이브러리 | 버전 | 용도 |
|-----------|------|------|
| core-ktx | 1.15.0 | Kotlin 확장 |
| activity-compose | 1.10.1 | Compose 액티비티 |
| lifecycle-viewmodel-compose | 2.8.7 | ViewModel + Compose |
| navigation-compose | 2.8.6 | 화면 전환 |

### 카메라 / AI

| 라이브러리 | 버전 | 용도 |
|-----------|------|------|
| CameraX (camera-core, camera2, lifecycle, view) | 1.4.1 | 카메라 미리보기 및 캡처 |
| MediaPipe Tasks Vision | 0.10.21 | 얼굴/손 트래킹 (양치 분석) |

---

## 7. 권한 및 매니페스트 설정

### 선언된 권한

```xml
<uses-permission android:name="android.permission.CAMERA" />
<uses-permission android:name="android.permission.INTERNET" />
```

- **CAMERA**: 양치 분석 및 사진 촬영에 필요 (런타임 권한 요청)
- **INTERNET**: 백엔드 API 통신에 필요

### 주요 설정

```xml
android:usesCleartextTraffic="true"
```

HTTP 트래픽도 허용합니다. 운영 환경(HTTPS)에서는 제거 가능합니다.

---

## 8. API 연동

### 서버 URL 설정

`local.properties`의 `profileApiBaseUrl`을 통해 주입됩니다.

```
profileApiBaseUrl=https://j14b208.p.ssafy.io
```

빌드 후 코드에서는 `BuildConfig.PROFILE_API_BASE_URL`로 접근합니다.

### 주요 API 엔드포인트

| 기능 | 메서드 | 엔드포인트 |
|------|--------|-----------|
| 프로필 목록 조회 | GET | `/api/profiles` |
| 프로필 생성 | POST | `/api/profiles` |
| 프로필 수정 | PUT | `/api/profiles/{id}` |
| 캐릭터 전체 조회 | GET | `/api/characters` |
| 보유 캐릭터 조회 | GET | `/api/collections/all?profileId={id}` |
| 캐릭터 상세 조회 | GET | `/api/collections/detail?profileId={id}&characterId={id}` |
| 메인 캐릭터 변경 | PUT | `/api/collections/select` |
| 양치 준비 정보 | GET | `/api/brushing/ready?profileId={id}` |
| 양치 결과 전송 | POST | `/api/brushing/result` |

### 인증

JWT Bearer 토큰 방식을 사용합니다. 로그인 후 발급된 Access Token을 모든 요청 헤더에 포함합니다:

```
Authorization: Bearer {accessToken}
```

토큰은 `SharedPreferences`에 저장되며, 앱 재시작 시 자동으로 복원됩니다.

---

## 9. 자주 발생하는 문제 해결

### Gradle Sync 실패

- Android SDK가 올바르게 설치되었는지 확인
- `local.properties`의 `sdk.dir` 경로가 정확한지 확인
- Android Studio → File → Invalidate Caches and Restart 시도

### `Unresolved reference: BuildConfig`

`local.properties`에 `profileApiBaseUrl`이 없는 경우 발생합니다.

```properties
profileApiBaseUrl=https://j14b208.p.ssafy.io
```

추가 후 Gradle Sync → Rebuild Project

### 에뮬레이터에서 API 통신 안 됨

에뮬레이터는 `10.0.2.2`로 로컬호스트에 접근합니다. 로컬 백엔드를 사용할 경우:

```properties
profileApiBaseUrl=http://10.0.2.2:8080
```

### 카메라 권한 거부 후 블랙 화면

기기 설정 → 앱 → TeethCure Demo → 권한 → 카메라 허용 후 재실행

### 스토리 영상이 재생되지 않음

백엔드의 `VIDEO_PATH` 환경변수가 접근 가능한 HTTPS URL로 설정되어 있어야 합니다:

```
VIDEO_PATH=https://j14b208.p.ssafy.io/teeth-cure/characters/videos
```

### 생년월일 DatePicker에서 미래 날짜 선택 불가

의도된 동작입니다. 오늘 날짜 이후는 선택할 수 없도록 제한되어 있습니다.

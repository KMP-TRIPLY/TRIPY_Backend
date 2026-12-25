# TRIPLY — 충청을 무대로 한 방탈출 여행 게임

충청의 관광지를 직접 걸으며 GPS로 도착을 인증하고, 퀴즈와 사진 미션을 풀어 코스를 완주하는 여행 게임입니다.
"사진만 찍고 떠나는 여행"을 "한 곳에 더 머무는 여행"으로 바꾸는 것이 목표입니다.

이 저장소는 TRIPLY의 **백엔드 API 서버**입니다.

| | |
|---|---|
| **심사용 링크** | **https://triply-six.vercel.app/?judge=1** (가입 없이 바로 시작) |
| 서비스 | https://triply-six.vercel.app |
| API 문서 (Swagger) | https://triply-backend.duckdns.org/swagger-ui/index.html |

---

## 심사위원 안내

가입하거나 충청에 직접 가지 않아도 게임을 처음부터 끝까지 해볼 수 있습니다.

### 혼자 둘러보기

1. **[심사용 링크](https://triply-six.vercel.app/?judge=1)** 를 엽니다. 체험 계정이 자동으로 만들어져 가입이나 로그인이 필요 없습니다.
2. **여행 성향 검사** 7문항에 답하면 여행 타입과 오각형 결과가 나옵니다.
3. 홈에서 **충청 인기 관광지**(한국관광공사 데이터)와 내 성향 점수가 붙은 **추천 코스**를 봅니다.
4. **심사용 추천 코스** 배지가 붙은 **우산 쓰고 가는 겨레의 기억**을 고르고 **혼자**를 선택하면 바로 게임이 시작됩니다. 스팟 2곳, 미션 6개로 짧은 코스입니다.
5. **이 장소로 이동**을 눌러 도착 처리하고 퀴즈를 풉니다. 체험 계정은 현장 GPS 확인을 건너뜁니다.
6. 사진 미션에서 **예시 사진으로 제출**을 누르고 한국관광공사 사진 중 한 장을 고르면 **AI 판정 결과와 이유**가 나옵니다.
   - 미션과 상관없는 사진을 직접 올리면 **불통과** 판정도 볼 수 있습니다. 체험 계정은 불통과여도 다음으로 진행됩니다.
7. 두 스팟을 마치고 게임을 종료하면 결과·리워드·코스 랭킹을 볼 수 있습니다.

> 충청 인기 관광지는 한국관광공사 데이터를 새로 불러올 때 몇 초 늦게 나타날 수 있습니다.

<details>
<summary>추천 코스 정답 보기</summary>

| 스팟 | 문제 | 정답 |
|---|---|---|
| 독립기념관 | 문을 연 해 | ② 1987년 |
| 독립기념관 | 중심 건물의 이름 | 겨레의 집 |
| 온양민속박물관 | 온양은 임금들이 찾던 온천이다 | O |
| 온양민속박물관 | 박물관이 있는 시 | 아산시 |

</details>

### 팀 플레이와 실시간 동기화 보기

1. 방을 만들 때 **팀**을 선택하고, 대기방에서 초대 링크를 복사합니다.
2. **시크릿 창에서 그 링크를 한 번 더 열면** 체험 계정이 자동으로 만들어지고 두 번째 팀원으로 바로 들어옵니다. 비밀번호를 건 방이면 비밀번호를 입력합니다.
3. 두 창을 나란히 두고 게임을 시작합니다. 한쪽에서 미션을 풀면 다른 쪽에도 점수와 진행 상황이 바로 반영됩니다.

> 새 팀원은 게임을 **시작하기 전에만** 들어올 수 있습니다.
> 대기 중인 방은 다른 체험 사용자의 홈에도 **팀원을 기다리는 체험 팀**으로 보일 수 있습니다. 따로 보고 싶다면 방을 만들 때 숫자 5자리 비밀번호를 걸어 주세요.

### 체험 계정은 일반 계정과 무엇이 다른가요

| | 일반 계정 | 체험 계정 |
|---|---|---|
| 스팟 도착 | 현장 GPS로 확인 | GPS 확인을 건너뛸 수 있음 |
| 사진 미션 | 직접 찍은 사진만 제출 | 직접 찍은 사진 외에 그 장소의 한국관광공사 사진(최대 6장)에서 골라 제출 가능 |
| AI 판정 | 통과해야 진행 | **판정은 실제로 실행**하고 결과를 보여주되, 불통과여도 진행 |
| 코스 랭킹 | 일반 계정끼리 순위 | 체험 계정끼리 순위를 따로 보여줌 (일반 순위에 섞이지 않음) |
| 쿠폰 | 조건에 맞으면 발급 | 똑같이 발급하되 제휴처 발급 한도에는 세지 않음 |
| 함께하는 방 | 일반 계정끼리 | 체험 계정끼리 |
| 계정 유지 | 계속 | 24시간 뒤 자동 정리 |

**예시 사진과 직접 올린 사진은 AI 판정 기준이 다릅니다.** 예시 사진은 미션의 세부 조건 대신 "그 관광지를 찍은 사진인지"만 봅니다. 공식 사진에는 미션이 요구하는 장면이 없는 경우가 많기 때문입니다. 직접 올린 사진은 체험 계정이어도 일반 계정과 똑같이 미션 내용에 맞는지 판정합니다.

---

## 기능설명서 핵심 기능 확인 위치

| 기능설명서 | 어디서 확인 |
|---|---|
| 1. 성향 분석 기반 코스 추천 | 처음 들어올 때 성향 검사 → 오각형 결과 → 홈 추천 코스의 "나와 N% 맞아요" (`/api/courses/recommend`의 `matchScore`) |
| 2. 위치 기반 관광지 정보, GPS 도착 인증 | 홈 "내 주변 관광지"(위치 허용 필요), 게임 지도의 도착 처리 |
| 3. 방탈출 미션, AI 사진 인증 | 게임 중 퀴즈·사진 미션, 사진 제출 후 AI 판정 결과와 이유 |
| 4. 실시간 팀전 | 위 [팀 플레이와 실시간 동기화 보기](#팀-플레이와-실시간-동기화-보기) |
| 5. 여행 일정 등록, D-Day | 홈 "첫 여행을 등록해볼까요?" → 저장하면 홈에 D-Day |

> 성향 검사를 건너뛰면 맞춤 점수가 나오지 않습니다. **마이 → 여행 스타일 관리**에서 다시 할 수 있습니다.

---

## 주요 기능

- **스토리 코스**: 충남의 역사·자연을 이야기로 엮은 코스와 스팟별 미션
- **게임방**: 혼자 또는 최대 10명이 한 팀으로 플레이. 튕겨도 하던 방으로 복귀
- **미션**: GPS 도착 인증, 객관식·OX·주관식 퀴즈, 사진 인증, 힌트(감점)
- **AI 사진 판정**: 사진이 미션 내용에 맞는지 판정하고 이유를 함께 제공
- **실시간 동기화**: 도착·정답·점수·종료를 WebSocket으로 팀원에게 전달
- **성향·날씨 코스 추천**: 성향 검사 결과와 코스의 특징을 비교해 맞춤 점수(0~100)가 높은 코스부터 추천. 점수가 같으면 날씨에 더 맞는 코스가 먼저이고, 비·눈·더위·추위에는 야외 전용 코스를 제외 (홈 화면은 맑은 날 기준)
- **랭킹과 리워드**: 코스별 방·개인 순위, 게임 종료 시 자동 정산
- **여행 관리**: 여행 일정과 장소, D-Day, 여행 성향 프로필

## 한국관광공사 OpenAPI 활용

| API | 가져오는 정보 | 쓰는 곳 |
|---|---|---|
| 기초지자체 중심 관광지 정보<br>`LocgoHubTarService1` | 시군구별 방문 순위, 이름, 좌표, 분류 | 홈의 충청 인기 관광지, 관광지 목록 |
| 국문 관광정보<br>`KorService2` | 사진, 주소, 위치 기반 관광지 | 주변 관광지, 명소·스팟 사진, 예시 사진 후보 |
| 관광사진 정보<br>`PhotoGalleryService1` | 관광공사 촬영 사진 | 국문 관광정보에 사진이 없는 스팟 보완 |
| 관광지별 연관 관광지 정보<br>`TarRlteTarService1` | 함께 찾은 관광지·식당·숙소 | 코스를 끝낸 뒤 가 볼 곳 API |

인기 관광지는 충북·충남·대전·세종의 시군구 10곳에서 가져옵니다. 숙박시설·역·백화점은 빼고, 한 도시에 몰리지 않게 서로 다른 시군구에서 3곳을 고릅니다.
사진은 이름이 맞는 장소의 것만 쓰고, 찾지 못하면 비워 둡니다.

## 심사 화면과 API

| 화면 | API | 화면에 쓰는 값 |
|---|---|---|
| 체험 시작 | `POST /api/auth/demo` | `accessToken`, `refreshToken` |
| 성향 검사 | `GET·POST /api/users/me/travel-profile` | 조회 결과가 `null`이면 아직 검사 전 |
| 홈 추천 코스 | `GET /api/courses/recommend?weather=CLEAR` | `matchScore`(0~100). 성향 검사 전이면 `null` |
| 충청 인기 관광지 | `GET /api/main/dashboard` | `recommendedSpots[]`의 `title`, `signguNm`, `categoryMiddle`, `rank`, `imageUrl` |
| 혼자 / 팀 선택 | `POST /api/game-rooms` | `maxMembers`가 1이면 혼자, 2~10이면 팀 |
| 사진 미션 | `POST /api/missions/{missionId}/photo` | `aiPassed`, `aiReason`, `demoPassThrough` |
| 예시 사진 고르기 | `GET /api/missions/{missionId}/photo/samples` | `photos[]`의 `url`, `title` |
| 예시 사진 제출 | `POST /api/missions/{missionId}/photo/sample` | 고른 사진을 `imageUrl`로 보냄. 결과는 사진 미션과 같음 |
| 내 주변 관광지 | `GET /api/tourism/spots/nearby` | 현재 위치 주변의 이름, 주소, 거리 |
| 여행 일정·D-Day | `POST /api/trips`, `GET /api/main/d-day` | 여행 제목, 기간, 남은 날짜 |
| 코스 랭킹 | `GET /api/rankings/courses/{courseId}` | 체험 계정으로 보면 체험 계정끼리의 순위 |
| 실시간 동기화 | STOMP `/ws` → `/topic/game-rooms/{roomId}` | `MEMBER_JOINED`, `MISSION_SOLVED`, `SCORE_UPDATED` 등 |

전체 API는 Swagger에서, 게임방의 상태와 이벤트는 [docs/game-room.md](docs/game-room.md)에서 볼 수 있습니다.

## 구조

```mermaid
flowchart LR
    Web[웹 클라이언트] -->|REST| API[Spring Boot API]
    Web <-->|STOMP / SockJS| API
    API --> DB[(PostgreSQL)]
    API --> Redis[(Redis)]
    API --> Storage[(OCI Object Storage)]
    API --> Tour[한국관광공사 OpenAPI 4종]
    API --> AI[OpenAI Vision]
    API --> OAuth[카카오 · 네이버 · 구글 로그인]
```

| 구분 | 기술 |
|---|---|
| 언어·프레임워크 | Java 21, Spring Boot 4, Spring Security, Spring Data JPA |
| 데이터 | PostgreSQL(서비스 데이터), Redis(로그인 상태, 체험 계정 발급 제한) |
| 실시간 | WebSocket, STOMP, SockJS |
| 사진 | OCI Object Storage 저장, OpenAI Vision 판정 |
| 인증 | OAuth2 소셜 로그인, JWT |
| 배포 | GitHub Actions → OCI (실패 시 이전 버전으로 복구) |

```
src/main/java/com/kmp/Triply
├── domain
│   ├── course    코스 · 스팟 · 미션
│   ├── game      게임방 · 진행 · 미션 제출 · AI 사진 판정
│   ├── tourism   한국관광공사 API 연동
│   ├── ranking   실시간 · 코스 순위
│   ├── reward    리워드 · 쿠폰
│   ├── trip      여행 일정
│   ├── place     여행에 담은 장소
│   ├── main      홈 대시보드
│   └── user      로그인 · 체험 계정 · 성향 프로필 · 알림
└── global        보안 · 설정 · 공통 응답 · 예외 처리
```

## 실행 방법

Java 21, PostgreSQL, Redis가 필요합니다. 프로젝트 루트에 `.env`를 만들고 값을 채웁니다. `.env`는 커밋되지 않습니다.

```properties
SPRING_DATASOURCE_URL=jdbc:postgresql://localhost:5432/triply
SPRING_DATASOURCE_USERNAME=
SPRING_DATASOURCE_PASSWORD=
SPRING_DATA_REDIS_HOST=localhost
SPRING_DATA_REDIS_PORT=6379

JWT_SECRET=
JWT_ACCESS_TOKEN_EXPIRY=1800000
JWT_REFRESH_TOKEN_EXPIRY=1209600000

KAKAO_CLIENT_ID=
KAKAO_CLIENT_SECRET=
NAVER_CLIENT_ID=
NAVER_CLIENT_SECRET=
GOOGLE_CLIENT_ID=
GOOGLE_CLIENT_SECRET=

TOURISM_API_KEY=

# 사진 미션 (비어 있으면 사진 제출이 503으로 거절됩니다)
OPENAI_API_KEY=
OCI_S3_ENDPOINT=
OCI_S3_BUCKET=
OCI_S3_ACCESS_KEY=
OCI_S3_SECRET_KEY=

# 처음 한 번 코스 데이터 등록
APP_SEED_ENABLED=true
# 심사위원·체험 모드
TRIPLY_DEMO_ENABLED=true
```

```bash
./gradlew bootRun
```

DB 없이 실행할 수 있는 테스트입니다.

```bash
./gradlew test --tests 'com.kmp.Triply.domain.*' --tests 'com.kmp.Triply.global.*'
```

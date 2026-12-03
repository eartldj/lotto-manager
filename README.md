# Lotto Manager

로또 구매 번호와 회차별 당첨 결과를 관리하고, 당첨 여부 확인, 번호 출현 통계, 다음 회차 번호 추천을 제공하는 개인용 웹 앱입니다.
동시에 다른 프로젝트에서 재사용할 **공통 Starter Kit** 역할을 합니다. 공통 모듈은 `com.starter.common` 패키지에 모아 두었습니다.

> 로또는 독립 시행입니다. 추천 번호와 통계는 참고용이며 당첨을 보장하지 않습니다.

## 기술 스택

| 영역 | 사용 기술 |
|---|---|
| 언어·프레임워크 | Java 17, Spring Boot 3.3.5 |
| 데이터 접근 | MyBatis 3.0.3 (XML 매퍼), Flyway (스키마 버전 관리) |
| 데이터베이스 | Oracle Free 23 (Docker Compose), 테스트는 H2 Oracle 호환 모드 |
| 보안 | Spring Security 폼 로그인, CSRF(쿠키 기반), CSP 헤더, 로그인 잠금 |
| 프런트엔드 | 정적 HTML + jQuery 3.7.1 (WebJars), Tailwind CSS v4, shadcn/ui 디자인 토큰 |
| 빌드 | Gradle wrapper 8.10.2, Tailwind standalone CLI (Node 불필요) |

## 주요 기능

- **회차 관리**: 당첨 번호 등록·수정·삭제, CSV 가져오기(한 행이라도 틀리면 전체 취소)
- **구매 관리**: 회차별 구매 등록(게임 최대 5개, 1게임 1,000원), 이력 조회, 삭제
- **당첨 판정**: 1~5등 자동 판정. 회차 등록·수정이나 구매 추가 시 자동으로 다시 계산
- **당첨 결과**: 회차별 등수 집계, 구매 금액 합계
- **번호 통계**: 핫·콜드 번호, 번호별 출현·최근 출현·미출현 기간, 홀수·구간·합계 분포
- **번호 추천**: 빈도형·미출현형·균형형 전략, 추천 이력 저장, 추천 번호 바로 구매, 전략별 적중 성과
- **로그인**: 단일 사용자 계정, 연속 5회 실패 시 15분 잠금

## 사전 준비

| 항목 | 용도 | 확인 명령 |
|---|---|---|
| JDK 17 | 빌드·실행 | `java -version` |
| Docker Desktop | Oracle 실행 (앱 실행 시 필요) | `docker --version` |
| Tailwind standalone CLI | CSS 빌드 | `tools/tailwindcss.exe --help` |

테스트(`./gradlew test`)는 H2로 동작하므로 Docker 없이도 실행할 수 있습니다.

### Tailwind CLI 내려받기

CLI 바이너리는 약 111MB라서 저장소에 올리지 않습니다(`tools/`는 `.gitignore`에 있습니다). 처음 한 번만 받으면 됩니다.

```powershell
mkdir tools
curl -L -o tools/tailwindcss.exe https://github.com/tailwindlabs/tailwindcss/releases/latest/download/tailwindcss-windows-x64.exe
```

다른 경로에 두었다면 Gradle 속성으로 지정합니다: `./gradlew processResources -PtailwindBin=C:\path\to\tailwindcss.exe`

## 환경 변수 설정

프로젝트 루트의 `.env.example`을 복사해 `.env`를 만들고 값을 채웁니다. `.env`는 Git에 올라가지 않습니다.

```powershell
copy .env.example .env
```

| 변수 | 설명 | 필수 |
|---|---|---|
| `ORACLE_PASSWORD` | Oracle SYS/SYSTEM 관리자 비밀번호 (Docker 컨테이너 초기화용) | 예 |
| `DB_URL` | JDBC 접속 주소 (기본: `jdbc:oracle:thin:@localhost:1521/FREEPDB1`) | 예 |
| `DB_USERNAME` | 앱이 쓸 DB 사용자 (컨테이너 기동 시 생성됨) | 예 |
| `DB_PASSWORD` | 앱 DB 사용자 비밀번호 | 예 |
| `SERVER_PORT` | 웹 서버 포트 (기본 8080) | 아니오 |
| `APP_ADMIN_USERNAME` | 로그인 아이디 | 예 |
| `APP_ADMIN_PASSWORD` | 로그인 비밀번호 (**12자 이상**, 값이 없거나 짧으면 기동이 실패합니다) | 예 |

> `.env.example`의 값은 예시입니다. 반드시 실제 값으로 바꾸세요.

## 실행 방법

### 1. Oracle 기동

```powershell
docker compose up -d
docker compose ps        # STATUS 가 healthy 가 될 때까지 기다림 (처음에는 수 분 걸림)
```

`docker-compose.yml`은 Oracle 포트를 `127.0.0.1`에만 엽니다. 다른 PC에서 접속할 필요가 없다면 그대로 두세요.

### 2. 앱 실행

PowerShell에서 `.env` 값을 환경 변수로 올린 뒤 실행합니다.

```powershell
Get-Content .env | Where-Object { $_ -match '^[A-Z_]+=' } | ForEach-Object {
  $name, $value = $_ -split '=', 2
  [Environment]::SetEnvironmentVariable($name, $value, 'Process')
}
.\gradlew.bat bootRun
```

Git Bash를 쓴다면 `set -a; source .env; set +a; ./gradlew bootRun`이 같은 역할을 합니다.

브라우저에서 `http://localhost:8080`에 접속하면 로그인 화면이 나옵니다. `.env`에 설정한 계정으로 로그인하세요.

### 3. 테스트

```powershell
.\gradlew.bat test
```

H2(Oracle 호환 모드)로 동작하며, 현재 96건이 있습니다. 테스트 결과는 `build/reports/tests/test/index.html`에서 볼 수 있습니다.

## 프런트엔드 빌드

화면 CSS는 `src/main/frontend/css/app.css`를 Tailwind CLI로 빌드해서 만듭니다. Gradle이 `processResources` 때 자동으로 실행하고, 결과는 `build/generated/tailwind/static/css/app.css`에 생깁니다. 결과물은 저장소에 올리지 않습니다.

- 화면을 추가하거나 클래스를 바꾸면 `src/main/resources/static/` 아래 HTML·JS에 쓰인 클래스만 CSS에 포함됩니다.
- 디자인 토큰(색상, 반경)은 `app.css`의 `:root`와 `.dark`, `@theme inline`에서 바꿉니다. `tailwind.config` 파일은 쓰지 않습니다.
- CLI가 없으면 빌드가 실패하고 위 "Tailwind CLI 내려받기" 절차를 안내합니다.

## 화면과 API

| 화면 | 경로 | 주요 API |
|---|---|---|
| 홈 | `/` | — |
| 회차 관리 | `/draws.html` | `GET/POST /api/draws`, `PUT/DELETE /api/draws/{drawNo}`, `POST /api/draws/import` |
| 구매 관리 | `/tickets.html` | `POST /api/tickets`, `GET /api/tickets?drawNo=`, `DELETE /api/tickets/{id}` |
| 당첨 결과 | `/results.html` | `GET /api/draws/{drawNo}/result` |
| 번호 통계 | `/stats.html` | `GET /api/stats?window=` |
| 번호 추천 | `/recommend.html` | `POST /api/recommendations`, `GET /api/recommendations?targetDrawNo=`, `GET /api/recommendations/performance` |
| 로그인 | `/login.html` | `POST /login`, `POST /logout`, `GET /api/auth/me` |

모든 API 응답은 같은 형식입니다.

```json
{ "success": true, "code": "OK", "message": "정상 처리되었습니다.", "data": { } }
```

실패 응답의 `code`는 `ErrorCode` 이름(`INVALID_INPUT`, `NOT_FOUND`, `DUPLICATE_RESOURCE`, `UNAUTHORIZED` 등)입니다. 응답 헤더 `X-Trace-Id`로 로그를 추적할 수 있습니다.

## 프로젝트 구조

```
src/main/java/com/starter/
├─ common/                  # 재사용 Starter Kit (다른 프로젝트로 그대로 가져갈 부분)
│  ├─ api/                  # ApiResponse, PageResponse
│  ├─ exception/            # ErrorCode, BusinessException, GlobalExceptionHandler
│  ├─ security/             # 폼 로그인, CSRF, CSP, 로그인 잠금, 인증 응답
│  ├─ web/                  # TraceIdFilter (요청 추적)
│  └─ constant/             # 공통 상수
└─ lotto/                   # 도메인 (로또 기능)
   ├─ constant/             # LottoRule, PrizeRank
   ├─ domain/               # LottoNumbers (번호 6개 검증)
   ├─ draw/                 # 회차 관리, CSV 파싱, 회차 이벤트
   ├─ ticket/               # 구매 이력
   ├─ result/               # 당첨 판정(PrizeJudge), 결과 집계
   ├─ stats/                # 번호 통계, 분포
   └─ recommend/            # 추천 전략(플러그인), 균형 규칙, 성과 집계

src/main/resources/
├─ db/migration/            # Flyway 스키마 (Oracle·H2 공통 문법)
├─ mapper/                  # MyBatis XML 매퍼
└─ static/                  # 화면(HTML), 스크립트(js/), 정적 파일

src/main/frontend/css/app.css   # Tailwind v4 진입점 (디자인 토큰, 컴포넌트 클래스)
```

도메인 모듈(`lotto`)은 `common`을 사용하지만, `common`은 `lotto`를 모릅니다. 그래서 `common`만 복사해도 다른 프로젝트에서 바로 쓸 수 있습니다.

## 다른 프로젝트에 재사용하는 방법

1. `common` 패키지, `static/js/common.js`, `src/main/frontend/css/app.css`, `build.gradle`의 Tailwind 태스크, `SecurityConfig`를 복사합니다.
2. `application.yml`의 `app.auth` 설정과 `.env.example` 항목을 옮깁니다.
3. 새 도메인은 `lotto`와 같은 구조로 만듭니다: `Controller` → `Service` → `Mapper`(인터페이스 + XML), 요청·응답은 `record`로 둡니다.
4. 도메인 간 연결은 이벤트(`ApplicationEventPublisher`)로 합니다. 예: `DrawChangedEvent`를 결과 모듈이 받아 재판정합니다.
5. 오류는 `BusinessException(ErrorCode, message)`로 던지면 `GlobalExceptionHandler`가 응답으로 바꿉니다.
6. DB 스키마는 `db/migration`에 `V{n}__설명.sql`로 추가합니다. 기존 파일은 고치지 않습니다.
7. 화면을 추가하면 `common.js`의 `NAV_ITEMS`에 메뉴를 넣고, 새 페이지는 `common.js`와 `#site-nav`를 포함하게 합니다.

## 보안 설정 요약

- **인증**: 모든 경로는 로그인을 요구합니다. 공개 경로는 로그인 페이지, 정적 파일(`/css`, `/js`, `/webjars`)뿐입니다.
- **계정**: 단일 계정이며 비밀번호는 시작 시 BCrypt로 해시해서 메모리에만 둡니다.
- **잠금**: 연속 5회 실패하면 15분 동안 로그인을 막습니다. 단일 계정 실패만 셉니다.
- **CSRF**: 쿠키(`XSRF-TOKEN`)와 헤더(`X-XSRF-TOKEN`)로 검사합니다. 화면 스크립트는 `common.js`의 `call()`/`upload()`를 쓰면 자동으로 헤더를 붙입니다.
- **CSP**: `default-src 'self'`, 인라인 스크립트 금지, `frame-ancestors 'none'`. 스타일은 막대 그래프 너비 때문에 `'unsafe-inline'`을 허용합니다.
- **입력 검증**: 요청 DTO에 Bean Validation, 도메인 객체(`LottoNumbers`, `LottoDraw`)에서 규칙을 한 번 더 검사합니다. DB에도 `CHECK` 제약이 있습니다.
- **SQL**: MyBatis 파라미터는 모두 `#{}`로 바인딩합니다. `${}`는 쓰지 않습니다.
- **오류 노출**: 서버 내부 예외의 메시지는 응답에 넣지 않고 로그에만 남깁니다.
- **추적**: `X-Trace-Id`는 길이와 문자를 제한해서 로그 위조를 막습니다.

## 알려진 한계

- **HTTPS가 없습니다.** 로컬 실행을 전제로 합니다. 외부에 노출하려면 리버스 프록시에서 HTTPS를 적용하고, 세션·CSRF 쿠키에 `Secure` 속성을 붙여야 합니다.
- **잠금 상태는 메모리에만 있습니다.** 재기동하면 초기화되고, 서버를 여러 대 두면 공유되지 않습니다.
- **IP 기준 제한이 없습니다.** 계정 단위로만 잠급니다.
- **비밀번호 변경 화면이 없습니다.** 바꾸려면 `.env`의 값을 바꾸고 재기동합니다.
- **당첨금 합계와 수익률을 계산하지 않습니다.** 2~5등 금액 규칙을 정한 뒤 추가할 수 있습니다.
- **Oracle 실제 연동은 아직 검증하지 않았습니다.** 테스트는 모두 H2로 통과했습니다. 첫 실행 때 `docker compose`로 Oracle을 띄우고 Flyway 마이그레이션이 적용되는지 확인하세요.
- **화면 동작은 실제 브라우저에서 한 번 확인해 주세요.** 서버 쪽은 MockMvc 테스트로 확인했습니다.
- **추천은 과거 통계 기반 무작위 선택입니다.** 당첨 확률을 높인다는 근거는 없습니다.

## 라이선스 및 면책

개인 학습·개인 사용 목적의 프로젝트입니다. 도박과 관련한 결정은 본인의 책임으로 하세요.

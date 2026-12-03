# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## 명령어

Windows 기준이며 셸은 PowerShell 또는 Git Bash입니다. 모든 명령은 프로젝트 루트에서 실행합니다.

```powershell
.\gradlew.bat test                                          # 전체 테스트 (H2, Docker 불필요)
.\gradlew.bat test --tests "com.starter.lotto.result.PrizeJudgeTest"        # 클래스 단위
.\gradlew.bat test --tests "com.starter.lotto.LottoFlowIntegrationTest.회차_등록_후_구매하면_즉시_판정된다"   # 메서드명은 한글 그대로 지정
.\gradlew.bat build                                         # 컴파일 + 테스트 + Tailwind CSS 빌드
.\gradlew.bat buildTailwind                                 # CSS만 다시 빌드 (tools/tailwindcss.exe 필요)
.\gradlew.bat bootRun                                       # 앱 실행 (Oracle 필요, 아래 참고)
```

- 로컬에서 Oracle 없이 실행하려면 `SPRING_PROFILES_ACTIVE=local`을 켭니다. 파일 기반 H2(`data/`)를 씁니다. 운영 용도가 아닙니다.
- 실행 전 `.env`의 값을 환경 변수로 올려야 합니다(`APP_ADMIN_PASSWORD`는 12자 이상, 없으면 기동 실패). 설정 키는 `application.yml`에 있습니다.
- Oracle은 `docker compose up -d`로 띄웁니다. 기동 전 `DB_*` 환경 변수가 필요합니다.
- 린터·포매터는 설정되어 있지 않습니다. 따로 찾지 말고 테스트로 검증합니다.
- `processResources`는 `buildTailwind`에 의존합니다. `tools/tailwindcss.exe`가 없으면 리소스 처리 단계에서 실패합니다. 이 바이너리는 저장소에 없으므로 README의 "Tailwind CLI 내려받기" 절차로 받아야 합니다.

## 아키텍처 큰 그림

### 패키지 경계
- `com.starter.common`은 다른 프로젝트로 옮겨 쓰는 스타터 킷입니다. **`common`은 `lotto`를 import하면 안 됩니다.** 반대 방향(`lotto` → `common`)만 허용됩니다.
- `com.starter.lotto`는 도메인입니다. 하위 패키지(`draw`, `ticket`, `result`, `stats`, `recommend`)마다 `Controller → Service → Mapper` 계층을 따릅니다.
- 요청·응답 DTO는 `record`이고, 도메인 객체(`LottoNumbers`, `LottoDraw`)가 규칙을 한 번 더 검사합니다.

### 모듈 간 연결은 이벤트로 한다
결과(당첨 판정) 모듈은 회차·구매 모듈을 직접 호출하지 않습니다.
- `LottoDrawService`가 회차를 등록·수정·삭제하면 `DrawChangedEvent`를, `TicketService.purchase`가 구매를 추가하면 `TicketChangedEvent`를 발행합니다.
- `ResultService`가 두 이벤트를 `@EventListener`로 받아 `judgeDraw(drawNo)`를 호출합니다. 이 메서드는 해당 회차의 `lotto_result`를 **전부 지우고 다시 계산**합니다. 개인 규모 데이터라서 증분 계산을 하지 않습니다.
- 리스너는 발행자와 같은 트랜잭션에서 동기로 실행됩니다. 재판정이 실패하면 회차 등록·구매도 함께 롤백됩니다.
- 새 기능이 판정 결과에 영향을 주면 발행자에 이벤트를 추가하고, 이를 받는 리스너를 구현하는 방식을 따릅니다.

### 추천 전략은 플러그인
- `RecommendStrategy` 구현체를 `@Component`로 등록하면 `RecommendService`가 `List<RecommendStrategy>`로 받아 `StrategyType`별 `EnumMap`에 넣습니다. 새 전략을 추가할 때 서비스 코드를 고칠 필요가 없습니다.
- 한 게임 생성 과정: `propose`(후보 생성) → `isAcceptable`(전략 규칙, 예: `BalanceRule`) → 같은 회차의 구매·기존 추천과 중복 검사. 1000번 안에 통과하지 못하면 예외입니다.
- 난수는 `seed`로 고정할 수 있어 같은 조건을 재현할 수 있습니다. 추천 번호는 `recommendation` 테이블에 저장합니다.
- 전략별 성과(`performance`)는 저장하지 않고, 요청할 때마다 추천 기록을 실제 당첨 번호와 다시 비교해 계산합니다.

### 보안과 프런트엔드가 맞물리는 부분
- `SecurityConfig`: `PUBLIC_PATHS`(로그인 페이지, 정적 파일)만 열고 나머지는 로그인이 필요합니다. 폼 로그인의 성공·실패 응답은 JSON입니다(`AuthJsonHandlers`).
- CSRF는 쿠키(`XSRF-TOKEN`)를 읽어 헤더(`X-XSRF-TOKEN`)로 보내는 방식입니다. 화면 스크립트는 `common.js`의 `LottoUi.call()` / `upload()`를 거치면 헤더가 자동으로 붙습니다. `fetch`나 `$.ajax`를 직접 쓰면 CSRF 검사에 막힙니다.
- CSP가 `script-src 'self'`라서 **인라인 `<script>`와 인라인 이벤트 핸들러는 동작하지 않습니다.** 스크립트는 `static/js/`의 외부 파일로 둡니다. 스타일 속성(`style=`)은 허용됩니다.
- 로그인 실패 잠금(`LoginAttemptTracker`)은 메모리에만 있습니다. 재기동하면 초기화됩니다.

### 오류 응답과 추적
- 비즈니스 오류는 `BusinessException(ErrorCode, 메시지)`로 던집니다. `GlobalExceptionHandler`가 `ApiResponse.fail(...)`로 바꿉니다. 내부 예외 메시지는 응답에 넣지 않고 로그에만 남깁니다.
- 모든 응답 형식은 `ApiResponse<T>`(`success`, `code`, `message`, `data`)입니다. `TraceIdFilter`가 `X-Trace-Id`를 MDC에 넣고, 로그 패턴(`application.yml`)에 그 값이 찍힙니다.

### 프런트엔드
- 화면은 `static/*.html` 정적 페이지입니다. 각 페이지는 jQuery(WebJars)와 `js/common.js`를 읽은 뒤, 페이지 전용 `js/<page>.js`를 읽습니다.
- `common.js`는 `window.LottoUi` 모듈 하나입니다. 메뉴(`NAV_ITEMS`), 메시지, 공 색상, 다크 모드를 담당합니다. 서버 값은 `.text()`로 넣어 XSS를 막습니다. 메뉴를 추가하려면 `NAV_ITEMS`에 넣습니다.
- CSS는 `src/main/frontend/css/app.css`에서 Tailwind v4로 빌드합니다. Tailwind는 `static/` 아래 HTML·JS에 쓰인 클래스만 포함하므로, 새 클래스는 그 파일에 쓰여야 빌드 결과에 나옵니다. 디자인 토큰은 `app.css`의 `:root`/`.dark`에서 바꿉니다.

### DB와 매퍼
- 스키마는 `src/main/resources/db/migration/V{n}__설명.sql`(Flyway)입니다. 이미 적용된 마이그레이션 파일은 고치지 않고 새 버전을 추가합니다. Oracle과 H2(테스트, `MODE=Oracle`)가 같은 SQL을 실행하므로 문법은 둘 다 통하는 것만 씁니다.
- MyBatis는 `Mapper` 인터페이스와 `mapper/*.xml` 쌍입니다. XML의 `namespace`는 인터페이스의 FQCN과 같아야 합니다. `map-underscore-to-camel-case`가 켜져 있어 컬럼은 snake_case, 필드는 camelCase입니다.

### 테스트 구성
- 통합 테스트는 `@SpringBootTest` + `@AutoConfigureMockMvc` + `@ActiveProfiles("test")`이며, H2 인메모리 DB를 씁니다. `LottoFlowIntegrationTest`처럼 클래스에 `@Transactional`을 붙인 테스트는 끝나면 롤백되어 데이터가 남지 않습니다.
- `DefaultAuthenticatedMockMvcConfig`가 모든 MockMvc 요청에 로그인 사용자와 CSRF 토큰을 기본으로 붙입니다. 그래서 일반 API 테스트는 인증을 신경 쓰지 않아도 됩니다. **인증·CSRF 자체를 검증하는 테스트**(`AuthFlowIntegrationTest`, `LoginLockIntegrationTest`)는 이 기본값 없이 MockMvc를 직접 만듭니다.
- 테스트 계정(`test-admin`)은 `application-test.yml`에 있습니다. 운영 값이 아닙니다.

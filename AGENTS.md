# CreatorFlow 작업 지침

새 세션은 이 문서, README.md, docs/REQUIREMENTS_TRACEABILITY.md, docs/DEVELOPMENT_LOG.md,
docs/PROMPT_HISTORY.md 및 docs/prompts/COMMON_GUIDELINES.md를 먼저 읽는다.

## 현재 승인 범위
STEP05 기능 구현·검증은 완료됐으며, 사용자가 feature Push, main PR, STEP05 검토 APK 배포 및 정상 검증 시 main Merge를 승인했다.
STEP05 변경은 feature/step05-ocr에 커밋 49583c5 및 후속 인계 문서 커밋으로 보존한다. Merge는 원격 PR 검토 후 오류가 없을 때만 수행한다.
원격 main Merge 이후 STEP06은 별도 사용자 승인 전 시작하지 않는다. 실제 OCR/캡처 정확도/Android Migration/실기기 QA는 NOT RUN이다.
STEP04/이전 APK·서명 키·사용자 데이터·기존129개 테스트를 보존한다.
ML Kit bundled 한국어/Latin 온디바이스 OCR, 이미지 반입/공유·회전/크롭·확인·중복/충돌 보호·명시적 v1 Migration을 구현했다.
엔진·파서·수집 출처·저장을 분리하며 서버·API 인증·다른 편의 기능은 추가하지 않는다.
실제 실행과 컴파일을 구분하고 미실행 엔진/Android/기기 QA는 NOT RUN으로 기록한다.
실기기 종합 QA·디버깅은 사용자 결정으로 STEP06 로컬 Codex에서 진행한다.
사용자 보고 UI 문제와 정적 감사 잠재 결함을 구분하고 이번 기기 실행/캡처/디자인 최종 승인을 주장하지 않는다.
6개 주요 Fragment·4개 탭·인디고/바이올렛·콘텐츠 발행 방향을 유지한다.
OCR_STEP05_PRIORITY.md와 커밋3800207을 보존한다. ML Kit OCR은 STEP05 최우선 구현 대상이다.
STEP04 추가 승인: 이전 서명 키가 없는 클라우드에서 별도 새 Debug 키와 .review applicationIdSuffix를 사용한다.
검토 APK는 기존 com.jimin.creatorflow와 동시 설치하며 기존 앱 업데이트/데이터 이전을 지원하지 않는다.
키스토어·비밀번호는 저장소 외부 비공개 경로/환경변수로만 관리한다. STEP05도 같은 정책을 유지한다.
STEP06에서 장기 서명 키를 확정/안전 백업한다. 기존 앱 삭제/사용자 데이터 초기화는 금지한다.
격리된 기존 체크아웃을 사용하고 사용자 요청 없이 worktree를 만들지 않는다.

## 고정 기술
com.jimin.creatorflow / Kotlin / JDK 17 / Gradle 8.11.1 / minSdk 26 / compileSdk·targetSdk 35.
XML + ViewBinding + Material 3 Light, MVVM + Repository, Room SQLite, Navigation Component,
Coroutines + Flow를 유지한다. Compose, 로그인, 외부 API·서버, Firebase를 임의 도입하지 않는다.
Version Catalog 및 Wrapper를 유지하고 버전 변경 이유와 실제 검증을 기록한다.
개인 SDK·절대 경로는 저장소 파일에 넣지 않는다. local.properties는 무시한다.

## 구현 원칙
완료는 실제 파일 구현과 검증을 기준으로 보고한다. 동작하지 않는 제품 버튼이나 가짜 통계를
완성 기능으로 남기지 않는다. 개발용 화면 표시는 2단계에서 실제 화면으로 교체한다.
필요 없는 빈 클래스와 추상 계층을 만들지 않는다. 타이포그래피·여백 중심 디자인,
통합 리소스 토큰, 일관된 24dp 벡터 아이콘, 48dp 터치 영역과 큰 글씨를 고려한다.
Edge-to-Edge와 systemBars·displayCutout·IME Insets를 적용하고 각 기기에서 검증한다.
색상만으로 상태를 표현하지 않는다. 로딩·빈 상태·오류·성공을 명확하게 구분한다.

## 데이터 원칙 (STEP03 실제 구현)
기존6테이블/v1 원본을 보존하고 STEP05에서 명시적 Migration1→2와 OCR 보조2테이블을 구현한다. 스키마는 app/schemas에 보존한다.
FK·인덱스, 콘텐츠+체크리스트 단일 트랜잭션, Room Singleton과 Repository를 적용한다.
Fragment는 DB에 접근하지 않는다. ViewModel StateFlow와 repeatOnLifecycle을 사용한다.
ViewBinding은 onDestroyView에서 해제한다. allowMainThreadQueries를 사용하지 않는다.
무분별한 destructive migration을 금지한다. 샘플 식별과 사용자 데이터 보호를 보장한다.
STEP05 성과는 실제 OCR 후보 확인 저장을 우선하고 수동 입력을 보조로 유지한다. MANUAL/OCR/API 출처와 측정 기준/단위를 구분하고 API 실제 수집은 미구현이다. 오프라인 정책을 유지한다. 비밀·인증정보·불필요한 권한은 넣지 않는다.

## 단계와 검증
1 초기 개발 / 2 화면 / 3 기능 / 4 실제 오류 해결 기록 / 5 승인된 개선 / 6 최종 검증.
오류는 발생 즉시 해결하고 ERROR_LOG에 증거와 재검증 결과를 남긴다.
각 단계에서 ./gradlew assembleDebug, testDebugUnitTest, lintDebug,
assembleDebugAndroidTest를 실행한다. 연결된 기기가 있을 때 connectedDebugAndroidTest를 실행한다.
PASS·FAIL·NOT RUN·BLOCKED 및 실제 실행 테스트 수를 구분한다.
0개 실행, NO-SOURCE, 테스트 APK 빌드는 테스트 통과가 아니다.
기기 UI 검증과 정적 XML 검증을 구분한다. 스크린샷·영상은 실제 실행 자료만 사용한다.
실패한 테스트를 삭제·비활성화하거나 Lint 경고를 숨겨 통과시키지 않는다.
Windows Android Studio 빌드 방법을 문서화한다.

## 기록과 과제
docs의 개발·프롬프트·오류·테스트·설계·요구사항 추적 기록을 각 단계 갱신한다.
요구사항 상태는 NOT STARTED / IN PROGRESS / IMPLEMENTED / VERIFIED / NOT RUN / BLOCKED.
중간 기획안은 사용자 제공 전 작성하지 않는다. 최종 보고서 소감도 임의 작성하지 않는다.
프롬프트 원문은 실제 확인한 것만 보존하며 개인정보 포함 원문은 docs/private에 두고
공개 기록에는 비식별 사본을 사용한다. 실물 제출용 개인정보·ZIP은 Git에 포함하지 않는다.

## Git
기존 jimnnieo-svg/creatorflow-android 저장소만 사용한다. 최초 작업 전에는 빈 원격과 unborn work 브랜치였다.
최초 main 브랜치 생성·원격 반영 및 초기 커밋 승인은 위 현재 승인 범위를 따른다.
공개 커밋의 작성자·커미터 이메일에도 개인 이메일이 포함되지 않도록 확인한다.
그 후 feature 브랜치 기반으로 작업하며 Push·PR·Merge도 별도 승인이 필요하다.
강제 Push, 기존 커밋 삭제, 무단 Merge를 금지한다.
기존 정상 기능·사용자 파일·데이터를 보존한다. SDK·캐시·인증·개인정보는 제외하고
Wrapper JAR와 빌드 필수 파일은 반드시 버전 관리한다.
단계 완료 보고는 사용자가 지정한 12항목 형식을 따른다.

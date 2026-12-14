# CreatorFlow 작업 지침

새 세션은 이 문서, README.md, docs/REQUIREMENTS_TRACEABILITY.md, docs/DEVELOPMENT_LOG.md,
docs/PROMPT_HISTORY.md 및 docs/prompts/COMMON_GUIDELINES.md를 먼저 읽는다.

## 현재 승인 범위
STEP 02-R 리디자인 및 UI 모델 확장이 승인됨. feature/step02-ui와 기존 PR #1을 보존한다.
6개 Fragment·4개 탭, 미디어/발행/알림/성장 UI와 미리보기 모델, 6개 테이블 설계를 구현한다.
실제 Room, 파일 가져오기/저장, 재생, Clipboard/SNS 공유, 예약 알림, OCR은 후속 단계다.
로컬 커밋, STEP02-R feature/step02-ui Push, 기존 PR #1 갱신, 별도 APK 배포가 승인됨.
새 PR 생성·main Merge·STEP03 착수는 금지한다. 이전 STEP02 APK를 보존한다.
Galaxy S25+의 CreatorFlow 앱에 한정한 ADB 설치/업데이트·실행·화면/로그·계측 QA와
현재 단계 오류 수정은 승인됨. 개인 미디어/다른 앱 데이터 접근, 초기화·데이터 삭제·
다른 앱 설치/제거·보안 설정 임의 변경은 금지한다. 민감한 QA 증빙은 공개하지 않는다.
실제 데이터·파일·계정 연결처럼 표시하지 않고 작고 명확한 미리보기/예시 안내를 유지한다.
기존 체크리스트·입력 보호·검색·필터·샘플 보호·테스트를 보존한다.
각 작업은 격리된 기존 체크아웃을 사용하고 사용자 요청 없이 Git worktree를 생성하지 않는다.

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

## 데이터 원칙 (구현은 3단계)
channels, contents, checklists를 유지하며 content_media, content_reminders, channel_metrics로 6개 연관 테이블을 설계한다. 실제 구현은 STEP03이다.
FK·인덱스, 콘텐츠+체크리스트 단일 트랜잭션, Room Singleton과 Repository를 적용한다.
Fragment는 DB에 접근하지 않는다. ViewModel StateFlow와 repeatOnLifecycle을 사용한다.
ViewBinding은 onDestroyView에서 해제한다. allowMainThreadQueries를 사용하지 않는다.
무분별한 destructive migration을 금지한다. 샘플 식별과 사용자 데이터 보호를 보장한다.
조회수는 수동 입력이며 오프라인으로 동작한다. 비밀·인증정보·불필요한 권한은 넣지 않는다.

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
요구사항 상태는 NOT STARTED / IN PROGRESS / IMPLEMENTED / VERIFIED / BLOCKED.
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

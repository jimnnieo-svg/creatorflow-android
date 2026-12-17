# 개발 기록

## 1단계 — 초기 개발
작업일 2026-12-14 (Asia/Seoul).
사용자 STEP01 프롬프트로 프로젝트 초기 생성·기본 이동·설계 및 빌드가 승인되었다.
작업 시작 시 원격 refs가 없고 로컬은 커밋 없는 work 브랜치였다. 기존 파일은 .git뿐이었다.
기존 JDK 17·SDK 35·Gradle 8.11.1을 재사용한다.

완료 대상으로 프로젝트/Version Catalog/Wrapper, 5개 개발용 Fragment와 Navigation,
Material 3 Light·Insets·브랜드 리소스·앱 아이콘, 로컬/계측 테스트, 설계와 과제 추적 문서를 구성했다.
1단계는 데이터 기능 구현 범위가 아니므로 DB 클래스·Repository·사용하지 않는 ViewModel을 만들지 않았다.
새 패키지는 필요한 파일이 생길 때 생성한다.

공개 저장소 개인정보 노출 방지를 위해 STEP01 원본을 ignored docs/private에 보존했다.
docs/prompts/STEP01.md는 제출 ZIP 파일명의 학번·이름만 비식별 처리한 공개용 사본이다.
공통 개발 지침은 docs/prompts/COMMON_GUIDELINES.md에 기록한다.

실제 빌드·검증·오류 결과는 TEST_REPORT 및 ERROR_LOG를 참조한다.
화면의 개발용 표시와 이동 버튼은 2단계에서 실제 제품 UI로 대체한다.
Git 초기 커밋·main 생성·Push·PR은 실행하지 않으며 별도 사용자 승인 후 진행한다.

## 이후 단계
2 화면 구현 / 3 기능 구현 / 4 실제 오류 해결 과정 정리 / 5 승인된 개선 / 6 최종 검증.
현재 모두 NOT STARTED. 오류는 실제 발생 시점에 즉시 해결하고 기록한다.

## 1단계 최종 검증
네 Gradle 명령 모두 PASS. 단위 9개 통과, Lint 0 errors/0 warnings.
실제 계측 실행 0개/NOT RUN. APK 7,089,196 bytes, 서명·SDK·패키지 확인.
실제 오류 2건 해결 및 비차단 도구 경고 1건 기록. 최종 보고 STEP01_REPORT.md.
요구사항 61개 등록. 기능 완성 0/15개이며 후속 단계 범위를 유지한다.

## 1단계 Git 초기 반영 승인 — 2026-12-15 (Asia/Seoul)
사용자가 main 최초 생성·초기 커밋·origin main Push 및 이후 로컬 feature/step02-ui 생성을 승인했다.
실제 승인 프롬프트는 prompts/STEP01_GIT_APPROVAL.md에 보존한다.
초기 커밋 직전 Wrapper 전체/필수 파일, 개인정보·인증 정보 패턴 검사, ignore 설정,
1단계 원문 SHA-256과 4개 성공 로그·JUnit 9개·Lint 0건 증빙을 재확인했다.
원본은 docs/private/STEP01_original.txt 및 체크아웃 외부의 비공개 로컬 사본으로 보존했다.
이번 초기 커밋에는 공개 GitHub noreply 이메일을 사용하고 기존 전역 Git 설정은 변경하지 않는다.
커밋 메시지는 chore: initialize CreatorFlow Android project.
이 기록은 최초 커밋에 포함되므로 Push 이후 결과를 미리 완료로 기재하지 않는다.
원격 반영은 실행 후 실제 origin refs와 커밋 파일 목록으로 확인하고 사용자에게 보고한다.
이후 feature/step02-ui는 초기 main과 동일한 커밋에서 로컬 생성한다. 2단계 구현은 미착수다.

## 2단계 — 화면 구현 — 2026-12-15T00:38:52+09:00
사용자의 STEP02 프롬프트로 단계 내부의 UI 구현·수정·빌드·테스트가 승인되었다.
feature/step02-ui의 d5835bec67fdb6aa2cc815e07211d4163ffd5bc2에서 시작했다.
이 초기 main 커밋과 원격 반영은 전 단계에서 확인 완료했다.

5개 XML 화면, 콘텐츠·체크리스트·채널 ListAdapter,
완전한 Navigation action, 날짜/채널/유형/원고 입력, UI 오류·로딩·빈 상태,
미리보기 저장·삭제·체크·조회수 및 샘플 예시 초기화 확인 동작을 구현했다.
데이터는 별도 Preview 계층의 메모리 전용이며 실제 Room 기능은 시작하지 않았다.
상단 안내, 확인창, Snackbar와 문서로 실제 저장이 없음을 표시한다.

기존 9개 로컬 테스트를 유지/확장하고 총 35개가 모두 통과했다.
Lint 0 errors/0 warnings, 앱·계측 APK 빌드 PASS. 계측 3개 작성, 실행 0개/NOT RUN.
코드·토큰 검사를 실제 화면 렌더링과 구분하고 SCREENSHOTS에 가짜 이미지를 넣지 않았다.
중간 발생 오류와 재검증은 ERROR_LOG, 실제 명령 원문은 evidence/step02에 보존한다.
공통 지침과 1단계 증빙은 유지하고 STEP02 원문을 공개/비공개 사본에 보존했다.
입력 길이·조회수 범위와 sw600dp 여백은 이번 UI 단계의 구현 결정으로 SCREEN_DESIGN에 기록했다.
원격 Push·PR·Merge는 수행하지 않는다. 완료 결과는 로컬 feature 브랜치에 보존한다.

## STEP 02-R — 실제 설치 검토 후 UI 재설계
사용자가2단계 APK를 스마트폰에 설치해 검토했다고 보고했다.
밋밋한 브랜드, 기본 컴포넌트 느낌, 큰 제목/안내, 텍스트·체크리스트 중심 목록,
단순 채널 통계와 미디어·발행·알림 부족을 실제 사용자 보고로 기록한다.
개발자가 해당 기기를 직접 확인했다는 뜻은 아니다. 전달된4화면 이미지는 새 디자인 시안이다.

승인 범위는 현재 로컬 UI/모델/문서/테스트/빌드/커밋이다.
feature/step02-ui의1950ce7에서 작업했고 main/PR #1/기존 원격 커밋은 변경하지 않는다.
6개 화면·4개 탭, 간결한 헤더, 히어로/주간 캘린더/채널 미니 카드,
미디어 중심 카드와 입력/상세, 날짜/시간·복수 알림, 성장 차트/필터, 설정 패널을 구현했다.
큰 미리보기 배너는 작은 부제·예시 라벨로 대체하고 도구는 설정에 분리했다.
예시 미디어 교체·제거·순서, 원고/설명, 발행 지원 안내와 수동 완료 확인을 메모리에 연결했다.
발행 미정 항목을 예정 건수로 세지 않고 확인된 발행 시각을 달력/카드에 사용하도록 리뷰에서 보완했다.
성장 합계는 다른 성격의 지표를 섞지 않고 누락/중복 기록의 임의 보간을 피한다.
실제 파일·재생·클립보드·SNS 공유·예약·OCR·Room은 구현하지 않았다.

기존35개 단위 테스트의 검증 범위는 유지하고 화면6개/탭4개/경로9개 및 확장 fixture에 맞춘 이유를 TEST_REPORT에 기록한다.
개발 중 실제 실패와 수정은 ERROR_LOG 및 evidence/step02r에 보존한다.
기기 실행은 Cloud에서 불가능하며 새 가상 스크린샷을 만들지 않는다.
최종 수치와 산출물은 STEP02_REDESIGN_REPORT와 TEST_REPORT에 기록한다.

## STEP 02-R 배포 및 QA 준비 — 2026-12-15

사용자가 feature Push·기존 PR #1 갱신·새 APK 별도 배포와 Galaxy S25+ ADB QA를 승인했다.
새 PR·main Merge·STEP03는 승인되지 않았다. AGENTS의 현재 범위를 갱신했다.
ADB 실행은 성공했지만 기기/mDNS 목록이 비었고 USB 버스가 없다.
실기기 항목은 모두 NOT RUN/BLOCKED로 기록하고 로컬 Windows 절차를 작성했다.
앱 코드를 변경하지 않았고 원본 STEP02-R 빌드/68개 실행 증빙을 보존했다.
기존 STEP02와 새 APK의 동일 인증서·새 APK와 로컬 빌드의 동일 SHA를 재확인했다.
공개 산출물은 기존 APK를 보존한 별도 브랜치에 배포하고 공개 다운로드 해시를 검증한다.
배포 결과는 PR #1과 비공개 publication receipt에 기록한다.

### 실제 배포 확인
feature/step02-ui의1950ce7→43db13f Push가 성공했다. 별도 artifacts/step02r-ui 브랜치에
APK·SHA·README만 게시했다. 공개 새 APK와 로컬 빌드의 SHA 및 전체 바이트가 일치했고
공개 APK 서명 검증도 성공했다. 기존 공개STEP02 APK를 다시 받아 원래 해시 유지도 확인했다.
상세 URL/해시는 STEP02R_PUBLICATION_REPORT.md와 공개 다운로드 검증 JSON에 보존한다.
후속 문서 커밋을 같은 feature 브랜치에 반영하고 기존 PR #1 본문을 갱신한다.

## STEP03 A~G 실제 구현 — 2026-12-15T08:04:20+09:00
PR #1 base main/head faffb9f1fd7b0d69eef48822eda36290b7884274를 확인하고 merge 방식으로 병합했다.
원격 merge `10adb36d1891211d7b9e9791074edf046b9c979c`, 로컬 main fast-forward, feature/step03-core 생성. 기존 커밋은 보존했다.
A:6 Entity/DAO/DB/Repository, KSP 최초schema1·기본 채널·트랜잭션·제약·샘플 보호.
B:Room CRUD·복합 검색·상태·체크·준비/지연·날짜/시각·수정 충돌 방어를 기존 UI에 연결.
C:SAF/내부 스트리밍/실측 메타데이터/썸네일·Media3/사진/교체/순서·실패/중단 보상.
D:Clipboard·FileProvider/단복수 공유·미설치 대안·직접 게시 확인/URL/조회수.
E:DB 복수 알림·권한·정확/일반 예약·취소/복구·수신 claim·냉시작/상세.
F:MANUAL 성과 CRUD·중복 수정 확인·날짜별 지표·실제 차트/홈·누락 구간.
G:기존68+신규46 JVM114 PASS, 호스트 DDL10 PASS, Lint0/0, 앱/계측 APK 생성.
계측34개는 작성·컴파일만 했고 Android 실제 실행0/NOT RUN이다.
실기기 UI·Android Room/SQLite·설치/재실행·재생·외부 공유·실제 알림 수신·재부팅/Doze·접근성·Windows 빌드는 NOT RUN이다. 사용자 결정으로 기기 QA는 STEP06으로 연기했으며 디자인 최종 승인/실기기 검증 완료를 의미하지 않는다.
원문은 비공개 보존했다. 앱 소스 로컬 커밋 `b1d067eb135a755fc46ac796d1c4dd63fcd72b08`.
이번 단계 원격 Push·새 PR·새 APK 공개 배포·STEP04/05/06 착수는 하지 않았다.

## STEP03 배포 전 확인
사용자가 feature Push·main 대상 신규 PR #2·STEP03 APK 별도 배포를 승인했다.
기존 코드/앱 빌드 입력을 변경하지 않았다. 원본114개 XML·Lint0/0·계측34 컴파일 및 host DDL10개 증거를 재확인했다.
세 단계의 APK 서명/패키지를 다시 검증해 동일 인증서를 확인했고 새 APK와 로컬 빌드의 기대 SHA 및 전체 바이트가 같다.
기존STEP02/02R 브랜치/파일은 보존한다. 실기기 설치·Android 런타임은 NOT RUN이다.

### STEP03 실제 원격 배포 결과
feature/step03-core 원격 Push 성공, main 대상 PR #2 생성 성공(https://github.com/jimnnieo-svg/creatorflow-android/pull/2).
별도 artifacts/step03-core에 APK/해시/README만 게시했다. 공개 다운로드본의 SHA/전체 바이트와 서명이 로컬과 같다.
기존STEP02/02R 공개 파일도 재다운로드해 원래 해시/서명 및 refs 불변을 확인했다.
전체 내용/제약/실제 증거를 PR과 STEP03_PUBLICATION_REPORT.md에 보존한다. main Merge/STEP04는 미실행이다.

## STEP03 배포 재확인 및 로컬 Codex QA 정책
사용자가 동일 STEP03 배포 요청과 STEP06 로컬 Codex QA 정책을 재확인했다.
이미 OPEN인 main 대상 PR #2와 원격 feature를 확인했고 기존 PR을 갱신한다.
이번 클라우드 작업 폴더는 main 상태로 다시 열렸으며 이전 비추적 도구/빌드/비공개 자료가 남아 있지 않았다.
원격 feature와 artifact Git blob의 원본 서명 APK를 복원했다. 앱을 새로 빌드하지 않았다.
새 공개 다운로드본은 복원한 원본과 전체 바이트/SHA/유효 인증서/패키지/버전/용량이 일치했다.
이전 환경에서 원본 로컬 빌드와 직접 비교한 증빙은 그대로 보존하며 이번 복원 비교와 구분한다.
현재 클라우드에서 실기기 테스트나 STEP04 작업을 시작하지 않았다.

## OCR 중심 성과 등록으로 우선순위 변경 — 사용자 요구 반영
사용자는 실제 앱 확인 후 수동 성과 입력이 핵심 UX와 다르다고 전달했다. 이는 제품 요구 변경이다.
STEP04 기존 오류 해결 범위를 유지하고 STEP05 P0를 ML Kit Text Recognition v2 한국어/영어 온디바이스 OCR로 지정했다.
현행4지표/Long/날짜 유일 키가 시간·추정·기간/누적·다중 캡처를 표현하기 부족함을 소스에서 확인했다.
새 지표/단위/기간 의미·원본 hash/측정 key 중복·카드 확인·8테이블 후보/명시적 v1 Migration 정책을 기록했다.
OCR_STEP05_PRIORITY.md는 설계이고 실제 Kotlin/XML/라이브러리/Room v1/배포 APK는 변경하지 않았다.
실제 통계 캡처 세트 미제공, Android 엔진/정확도/새 migration은 NOT RUN/NOT STARTED다.
가상 결과/가짜 오류/새 테스트 PASS를 만들지 않았고 원문은 비공개 보존했다. 원격 Push/PR/main Merge는 하지 않는다.

## STEP04 — 2026-12-17 (Asia/Seoul)

- 사용자 승인 범위에서 feature/step04-fixes를3800207에서 생성했다. 원격 작업/STEP05는 하지 않는다.
- 사용자 보고 UI8개를 수정하고 별도 정적 감사 잠재 결함 A01~A09를 보강했다. 상세는 STEP04_CODE_AUDIT.md.
- 성과 revision 확인·삭제 transaction, 발행 상태 안전성, 알림 claim rollback, lifecycle ticker, 가져오기 취소/편집 방어, 중복 상세 진입을 수정했다.
- 기존114 JVM 테스트 유지, 새15개 추가. Android43개는 컴파일만 하며 실제 실행0.
- 첫 Lint 실패5건은 사용하지 않는 리소스/중복 namespace였다. 제거 후 오류·경고0. 실패/성공 로그 보존.
- 기존 키 부재로 추가 승인된 .review 별도 키/패키지 APK 생성. 원본STEP03 APK SHA 그대로 보존. 기존 앱 업데이트 미지원.
- Room6테이블/v1 JSON은 기준 커밋과 바이트 동일. 데이터 삭제/마이그레이션/가상 OCR 미실행.
- OCR 우선순위 문서 SHA와3800207 유지. 원문2개 비공개 보존, 공개본은 요청 요약만 기록.
- 기기 QA는 STEP06 연기 유지. 이번 UI 실기기 재검수·디자인 최종 승인 아님.

## STEP04 최종 반영 승인
추가 사용자 승인에 따라 최종 회귀129개·DDL10개·Lint0/0·빌드/계측43개 컴파일을 재검증했다.
검토 APK 별도 배포 후 공개 재다운로드의 전체 바이트/SHA/서명 일치를 확인했다.
main에는 아직 없는 STEP03 이력도 STEP04 PR에 포함하며 merge commit으로 보존한다.
STEP04_PUBLICATION_REPORT.md/실제 PR 상태를 따르고 실기기 NOT RUN/STEP05 미착수를 유지한다.

STEP04 PR #3 생성 완료. GitHub MERGEABLE/CLEAN/별도 CI 없음 확인. 링크/증빙 문서 변경만 반영 후 최종 head를 제한해 병합한다. 최종 remote main SHA와 결과는 PR/배포 브랜치 최종 기록에 보존한다.

## STEP05 — OCR 실제 구현 (2026-12-17 Asia/Seoul)

최신 main9e1676c를 확인하고 feature/step05-ocr 생성. 원격 Push/PR/Merge/STEP06 미승인·미실행.
기존 review 키 보존을 확인해 같은 .review 서명/패키지로 code4/0.5.0을 준비했다.
ML Kit bundled 한국어/Latin16.0.1 process, gallery/share URI, 임시 이미지/회전/크롭/복원·재시도,
플랫폼/라벨/수치/날짜·측정 의미 parser, 카드 확인/선택·정정·중복·stale 보호를 실제 연결했다.
Room v1 원본 보존+명시적1→2+8테이블 export, 수집 출처/키/단위/기간·확인 transaction을 구현했다.
기간과 누적/보유 수를 분리한 홈/차트 Flow 갱신, 추정/음수/시간 표시, 수동 보조 유지.
기존129개 테스트 파일 그대로 + 신규60개 =189 JVM 통과. 호스트 v1DDL10/실제 migrationSQL10 통과.
Android61개는 컴파일만 했고 실행0. 실제 캡처 세트/실기기/엔진 정확도는 NOT RUN.
실제 build/test/Lint 실패/수정/성공 원문을 evidence/step05에 보존하고 가상 OCR·가짜 스크린샷 없음.
세부 결과 STEP05_REPORT.md, OCR_IMPLEMENTATION.md, ROOM_MIGRATION_STEP05.md 참조.

## STEP05 승인 반영 및 로컬 QA 인계 준비 — 2026-12-17
사용자가 STEP05 검증을 승인하고 feature Push, main PR, 별도 검토 APK 배포 및 이상 없을 시 main Merge를 허가했다. 기존 49583c5 커밋, 이전 APK/키/사용자 데이터는 그대로 유지한다.
Windows 로컬 Codex 설치·ADB·서명 복원·Room Migration·실제 OCR·전체 기기 QA·Logcat·제출 요구사항을 docs/STEP06_LOCAL_CODEX_HANDOFF.md에 정리했다. 비공개 프롬프트 원문과 키/비밀번호는 저장소에서 제외한다.
실제 ML Kit 엔진/통계 캡처 정확도/Android Migration/실기기 UI 및 업데이트 설치는 STEP06에서 수행할 예정이며 현 시점에 실행하거나 완료로 기록하지 않는다. STEP06 자체는 별도 승인 전 착수하지 않는다.

## STEP06 로컬 환경 인계 및 아이콘 적용 (2026-12-17, 진행 중)
사용자 승인에 따라 `feature/step06-final-qa`를 최신 `main`(c73a3a6e8fe7717a4b0208104212c5678d1a3290)에서 생성했다. 변경은 아직 로컬에만 있다.
Windows 10, Android Studio, JDK17.0.12, SDK Platform35, Build Tools35.0.0, Platform Tools/ADB, Git, Gradle Wrapper8.11.1을 확인했다. SDK 경로는 실행 세션 환경변수로만 전달했고 local.properties/개인 경로를 저장소에 쓰지 않았다.
사용자 원본 1024x1024 RGBA 아이콘을 원본 그대로 보존하고 density mipmap, adaptive icon, API31+ splash icon을 연결했다. Android 빌드 PASS. One UI 홈화면에서 잘림/아이콘 실제 모양 검수는 ADB 연결 불안정으로 NOT RUN.
AGP를 8.9.3 호환 패치로 갱신해 Gradle8.11.1/API35 빌드 확인. JVM189 PASS. Lint 66건 중 API31 splash/경로/미사용 오류를 수정해 35 errors/0 warnings까지 감소했으나 최신 라이브러리 권고와 monochrome 권고가 남음.
STEP05 검토 APK 길이/SHA-256/서명 지문 확인. 기존 서명 키는 로컬에서 복원되지 않았으며, com.jimin.creatorflow.review 설치본은 보존. 새 로컬 APK는 독립 `.review.step06` QA 패키지로 생성해 실행했다.
Galaxy S25+ / Android17 연결 후 STEP05 `.review` APK 설치/실행 및 기존 앱과 공존 확인. 첫 Android 계측 61개 중55 PASS/6 FAIL; Android17 Espresso 호환 업데이트 후 OCR 버튼 단독 UI 테스트 PASS. 후속 오류 분석/수정 후 Samsung Pass 팝업과 반복 USB 끊김으로 현재 QA 재검증 대기. 사용자 YouTube Studio 캡처 1장을 확보했으나 실제 ML Kit 캡처 분석/정확도·저장 아직 NOT RUN.

## STEP06 실기기 재검증 갱신 — 2026-12-18

최종 소스에서 `testDebugUnitTest --rerun-tasks` 189/189 PASS, 호스트 SQLite v1 스키마10 + v1→v2 실제 SQL10 PASS.
`lintDebug`는 35 errors/0 warnings로 실패: AndroidGradlePluginVersion2, GradleDependency32, MonochromeLauncherIcon1. Lint 비활성화/baseline/Suppress 없음. AGP9.5.3은 고정 Wrapper8.11.1과 비호환, Core1.20은 compileSdk36.1 요구, monochrome 생성은 원본 색상·디자인 유지 조건과 충돌한다.
최신 QA APK `app/build/outputs/apk/step06/app-step06.apk`: package `com.jimin.creatorflow.review.step06`, versionCode4/versionName0.5.0-step06-qa, SHA-256 `18495A707B4EACC3F4917B237FEBBFD847FF48148D85429050E871E21AC7D9F2`.
Android 계측 완전 실행은 61개 중60 PASS/1 FAIL. 남은 회전 테스트는 Activity manager가 아니라 NavHost child FragmentManager에서 MetricEditorDialog를 조회해야 했으며, 올바른 관리자로 수정한 단독 테스트 PASS. 최신 전체 실행은 USB가 APK 설치 전에 사라져 0 tests 실행으로 종료했다. 별도 콘텐츠 등록·검색·상세·수정·삭제 및 file:// URI 차단 단독 테스트도 PASS.
60개 PASS 안에는 Android Room v1→v2 계측 및 합성 한·영 OCR 엔진 검사가 포함된다. 사용자가 제공한 YouTube Studio 이미지의 실제 ML Kit 인식·저장·홈/차트 반영은 NOT RUN; Instagram/Naver 자료 미제공.
STEP05 `.review` 앱 프로세스는 테스트 중 전면 태스크 간섭을 분리하기 위해 force-stop 했으나 패키지/사용자 데이터는 그대로이며, APK 재설치/실제 사용자 데이터 migration은 수행하지 않았다. One UI 홈화면 아이콘 육안 확인, USB가 유지되는 최종 앱 설치·실행, 실제 캡처 OCR은 기기 연결 복구 후 수행한다.

## STEP06 최종 현장 재검증 — 2026-12-18 (위 중간 기록 갱신)

Galaxy S25+ USB 연결이 유지된 재실행에서 Android 계측61개 PASS/실패0/오류0/건너뜀0. JUnit 전체190개 PASS, SQLite 호스트 검사20개 PASS. Lint는 다시 실행해 35 errors/0 warnings로 남았다.

사용자가 제공한 YouTube Studio 캡처 1장을 Android 공유 Intent의 content URI로 QA 앱에 넣고 bundled ML Kit OCR을 실행했다. 실제 후보4개가 생성됐다. 조회수/시청시간 일부는 화면과 대조됐고, 구독자/댓글 수치와 날짜 정보는 확인 필요로 남았다. 최초 파서가 본문 콘텐츠 조회수를 댓글 후보에 잘못 붙여 이를 저장하지 않고 원인을 수정했다. 인접 숫자와 지표 라벨 연결 범위를 축소하고 회귀 검사를 추가했다. 수정 후 같은 이미지에서 오연결이 없어졌고 전체 JVM/기기 계측을 다시 통과했다. 추출 누락 항목은 임의 입력하지 않았고 OCR/Room 저장은 수행하지 않았다.

최종 SHA-256 `458ECAD494BCE7795B7A5B357C8AF5E22F76F7F9EA896DF13D29434D83852B95`, 54,908,974 bytes APK를 별도 `com.jimin.creatorflow.review.step06`로 실기기 설치·실행했다. `.review` 기존 설치와 데이터는 보존했다. S25+ One UI 앱 서랍에서 Adaptive Icon이 표시되고 마스크 안쪽 주요 심벌 잘림이 없는 것을 육안 확인했다. 홈 화면 배치/스플래시 전체 상태는 NOT RUN. 실기기 확인 후 사용자가 제공한 캡처의 QA 복사본과 UI 계층 임시 파일만 제거했다. 전체 기능·ANR 스트레스, OCR 회전/크롭/다중 이미지·저장, Instagram/Naver OCR은 NOT RUN이다.

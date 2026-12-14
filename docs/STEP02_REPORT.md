# STEP02 완료 보고

## 1. 작업 목표
XML + ViewBinding 기반 5개 제품 화면과 Navigation, RecyclerView, 입력·상태 UI를 구현한다.
실제 Room DB와 영속 CRUD는 범위에서 제외하고 명시적 UI 미리보기로 검증한다.

## 2. 구현 완료 항목
홈의 통합 현황·가까운 일정·D-Day·제작 중 목록과 등록/보관함 이동.
보관함의 제목·캡션·태그 검색, 채널·상태 조합, 검색어 삭제, 콘텐츠 행과 상태 UI.
등록/수정의 채널별 유형·제목·DatePickerDialog·다중행 원고/태그,
오류 표시·미리보기 적용·중복 클릭 차단·취소/뒤로 가기 확인.
상세의 채널/상태·일정·진행률, 체크리스트 RecyclerView·작업 추가,
원고·수동 조회수·수정·삭제 확인.
설정의 채널별 예시 통계, 명시적 로컬 저장 계획, 샘플 초기화 확인과 보호 정책·앱 정보.
임시 데이터 계층, ViewModel StateFlow 수집, 가변 높이·큰 화면 여백·접근성 및 Insets 처리.

## 3. 실제 생성 및 수정 파일
MainActivity와 5개 Fragment를 수정하고 DevelopmentFragment/fragment_development를 제거했다.
BindingFragment, Accessibility, RecyclerSections, UiFormatting을 추가했다.
ui/adapter에 SingleBindingAdapter, ContentAdapter, ChecklistAdapter, StateAdapter, ChannelAdapter를 추가했다.
ui/preview에 PreviewModels, PreviewFixtures, PreviewSource, PreviewViewModel을 추가했고
ui/add/EditorViewModel을 추가했다.
fragment_home/content_list/content_add/content_detail/channel_settings,
각 헤더/푸터/콘텐츠/체크리스트/채널 행, view_state/dialog_task XML을 추가했다.
NavGraph, Activity XML, 문자열/스타일/간격을 수정하고 sw600dp 간격 및 아이콘·배경을 추가했다.
기존 NavigationContractTest와 NavigationSmokeTest를 확장하고
PreviewRulesTest, PreviewSourceTest, ScreenStructureTest, DesignContrastTest를 추가했다.
설계·흐름·보고 문서와 기존 기록/추적 표를 갱신했다.
전체 실제 구조는 PROJECT_TREE.md, 실제 Git 변경 목록은 evidence/step02/git-changes.txt 참조.

## 4. 기술적 의사결정과 이유
JDK17, Gradle8.11.1, AGP8.9.2, Kotlin2.1.21, KSP2.1.21-2.0.1,
Room2.7.2, Navigation2.8.9, Material1.12.0 등 기존 버전을 유지했다. 의존성 추가 없음.
별도 UI PreviewSource와 ViewModel 명령으로 실제 DB와 구분하고 다음 단계 교체 지점을 명확히 했다.
화면당 단일 RecyclerView + ConcatAdapter로 섹션을 구성해 중첩 스크롤을 피했다.
안정 ID, DiffUtil, 리스너 해제 후 체크 바인딩, PREVENT_WHEN_EMPTY를 적용했다.
고정 FAB 대신 본문 CTA를 선택했다. 태블릿 여백은 48dp/24dp로 확장했다.
제목120·원고10000·태그2000·작업80자, 조회수0~9,999,999,999를 UI 제한으로 정했다.
이는 별도 사용자 지정이 없는 구현 결정이며 SCREEN_DESIGN.md에 근거와 적용 범위를 기록했다.
기존 앱 아이콘은 유지했으며 추가 디자인을 제공받거나 사용자 최종 디자인 승인을 받았다고 간주하지 않는다.

## 5. 실제 오류와 해결
보조 생성 스크립트의 줄 연결 문법 오류, 긴 fixture 문자열 개행 이스케이프 오류,
Lint 16건을 실제로 확인하고 수정했다.
WindowInsets deprecated 호출 두 곳도 현재 API로 교체했다.
원문 실패·경고 로그와 재검증은 ERROR_LOG 및 evidence/step02에 보존했다.
Navigation 문자열 인자의 리소스 기본값은 코드 검토에서 예방적으로 제거했다.
기기 예외를 관측한 것처럼 기록하지 않는다. 최종 미해결 빌드·단위·Lint 실패는 없다.

## 6. 실제 빌드 결과
assembleDebug PASS, assembleDebugAndroidTest PASS.
Debug APK app/build/outputs/apk/debug/app-debug.apk.
8,197,519 bytes / 7.82 MiB.
SHA-256 d23cbfef88a14d71082436c47bc304950f7462e3ce4f98f64dee82f57b5b537c.
com.jimin.creatorflow / version0.1.0 / minSdk26 / targetSdk35 / compileSdk35.
apksigner v2 서명 검증 성공. 실제 기기 설치는 NOT RUN.

## 7. 테스트 결과와 명령
- ./gradlew assembleDebug — PASS, exit0.
- ./gradlew testDebugUnitTest — PASS, exit0, 35개 실행, 실패0/오류0/skipped0.
- ./gradlew lintDebug — PASS, exit0, 0 errors/0 warnings.
- ./gradlew assembleDebugAndroidTest — PASS, exit0, 계측 APK 컴파일/생성.
- ./gradlew connectedDebugAndroidTest — NOT RUN/BLOCKED, 연결 기기·AVD·KVM 없음.
기존 로컬 9개를 유지하고 변경된 Navigation 계약을 확장했다.
계측 3개는 컴파일했으나 실제 실행 0개다. 자세한 클래스별 개수는 TEST_REPORT.md에 기록했다.

## 8. UI 검증 범위
실제 XML·Vector 컴파일, Lint, Navigation 계약·스크롤 구조·입력 규칙·색상 대비 단위 검증 완료.
실제 360dp/일반/태블릿, 큰 글씨, IME·시스템 바, 회전, TalkBack, 런처 마스크는 NOT RUN.
Android Studio Layout Preview도 실행하지 않았다. 생성된 시안을 실행 스크린샷으로 사용하지 않았다.
콘텐츠·로딩·오류 상태는 UI 시뮬레이션이며 실제 서버/DB 동작이 아니다.

## 9. 미구현 및 제한 사항
실제 Entity/DAO/AppDatabase/Repository, DB CRUD·영속성·트랜잭션은 3단계 미착수다.
미리보기는 Activity/Fragment ViewModel로 회전/화면 이동 중 유지하지만 프로세스 종료 시 초기화된다.
미리보기 동작을 15개 실제 핵심 기능 완료로 집계하지 않았으며 해당 완료 수는 0/15다.
요구사항 73개 중 VERIFIED10 / IMPLEMENTED24 / IN PROGRESS11 / NOT STARTED25 / BLOCKED3.
기기·Windows 실행, 실제 기획안 비교, 제출 영상·PDF·소감은 미검증/미작성 상태다.

## 10. Git 상태 및 변경사항
feature/step02-ui에서만 작업했다. 기준 main은 d5835bec67fdb6aa2cc815e07211d4163ffd5bc2.
로컬 변경과 문서를 보존하며 검증 완료 결과를 로컬 커밋으로 정리한다.
제안 커밋 메시지 feat: implement CreatorFlow screen UI previews.
Push·PR·Merge는 승인 전 수행하지 않는다. 최종 로컬 해시는 git log와 사용자 보고로 확인한다.
개인정보 포함 원문과 SDK/캐시/인증 정보는 Git에서 제외하며 공개용 noreply 커밋 메타데이터를 사용한다.

## 11. 다음 단계 계획
3단계 승인 프롬프트를 받으면 실제 Entity·DAO·Singleton·Repository와 트랜잭션을 구현하고
현재 UI의 미리보기 공급을 실제 데이터 흐름으로 교체한다.
실제 DB CRUD, 샘플 보호, 영속성, 복합 필터, 체크리스트 및 통계의 기능 테스트를 수행한다.
기기 환경이 확보되면 실제 화면·접근성·IME·회전과 계측 테스트를 실행한다.
현재 3단계 구현을 시작하지 않았다.

## 12. 사용자 승인 요청
로컬 feature 변경 및 APK·검증 자료를 검토한 후 feature/step02-ui Push와 PR 생성의 승인 여부를 요청한다.
Merge는 별도 승인받는다. 3단계는 사용자의 별도 개발 프롬프트 이후 진행한다.

## 후속 STEP 02-R
이 보고서는 기존2단계의 역사적 검증 기록이다.
추가 실기기 사용자 검토와 리디자인 결과는 STEP02_REDESIGN_REPORT.md를 참조한다.
현재 화면 수·하단 탭·모델·테스트 수는 새 보고서를 기준으로 확인한다.

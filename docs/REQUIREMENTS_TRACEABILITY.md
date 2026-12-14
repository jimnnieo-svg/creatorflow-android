# 요구사항 추적

상태 NOT STARTED / IN PROGRESS / IMPLEMENTED / VERIFIED / NOT RUN / BLOCKED.
IMPLEMENTED는 실제 화면 실행 PASS를 뜻하지 않는다. VERIFIED는 해당 검증 범위와 증거가 있는 경우에만 사용한다.
15개 핵심 기능 F01~F15는 3단계 구현 대상이며 현재 모두 미구현이다.
본 표는 교수님 요구사항 A01~A15, 기능 F01~F15, 공통 및 초기화 요구사항 P01~P31을 등록한다.
세부 원문은 prompts/COMMON_GUIDELINES.md와 prompts/STEP01.md에 보존한다.

| ID | 요구사항 | 대응 기능/문서 | 단계 | 관련 소스 | 검증 방법 | 실제 검증 결과 | 증빙 | 상태 |
|---|---|---|---|---|---|---|---|---|
| A01 | Kotlin Android 네이티브 앱 | 앱 | 1 | app/build.gradle.kts | assembleDebug | Kotlin Android 앱 빌드·APK 메타데이터 확인 | evidence/step01/assembleDebug.log | VERIFIED |
| A02 | 주요 기능 4개 이상 | 15개 핵심 기능 | 3 | 예정 | 실제 시나리오 | 미실행 | — | NOT STARTED |
| A03 | Fragment 4개 이상 | 5개 Fragment | 1~2 | app/src/main/java/com/jimin/creatorflow/ui | 계측 이동 테스트 | 6개 Fragment·4개 탭, XML 계약·컴파일 PASS, 실기기NOT RUN | STEP02_REDESIGN_REPORT.md | IMPLEMENTED |
| A04 | Navigation Component | 5개 목적지·하단 메뉴 | 1 | app/src/main/res/navigation/main_navigation.xml | 단위·계측 테스트 | XML 계약·메뉴 정책 9개 PASS, 기기 이동 NOT RUN | TEST_REPORT.md | IMPLEMENTED |
| A05 | RecyclerView와 Adapter | 콘텐츠 목록 | 2~3 | app/src/main/java/com/jimin/creatorflow/ui/adapter | 목록 표시·변경 검증 | 콘텐츠·체크리스트·채널 RecyclerView/ListAdapter 구현·컴파일, 기기 실행 NOT RUN | ui/adapter/, step02 테스트 증빙 | IMPLEMENTED |
| A06 | Room SQLite 실제 사용 | 로컬 영속성 | 3 | data/db 예정 | 기기 DB 테스트·재시작 | 미실행 | — | NOT STARTED |
| A07 | Entity·DAO·AppDatabase | 3개 데이터 테이블 | 3 | data 예정 | Room schema·CRUD 테스트 | 미실행 | — | NOT STARTED |
| A08 | 테이블·컬럼·타입·PK·FK 명시 | DB 설계 문서 | 1 | docs/DATABASE_DESIGN.md | 설계 검토 | 6개 테이블 컬럼/제약/관계 설계 검토, 실제 Entity 미구현 | DATABASE_DESIGN.md | VERIFIED |
| A09 | Git/GitHub 버전 관리 | 기존 저장소 | 1~6 | AGENTS.md | 승인 후 실제 commit·remote refs 확인 | 초기 main d5835be 원격 반영 확인, 2단계는 로컬 feature 작업 | Git 기록 | IN PROGRESS |
| A10 | 중간 기획안과 결과 연계 | 비교 문서 | 6 | docs/PLAN_COMPARISON.md | 실제 기획안 대응 | 기획안 미제공 | — | BLOCKED |
| A11 | 설치와 실행 방법 | README | 1~6 | README.md | Windows·기기 실행 | 기반 작성, 이후 단계·검증 필요 | 관련 문서 | IN PROGRESS |
| A12 | 실제 AI 프롬프트 기록 | 6단계 프롬프트 | 1~6 | docs/prompts/ | 실제 원문과 대조 | 공통/1/2/2R 실제 원문 보존, 후속 프롬프트 미수신 | PROMPT_HISTORY.md | IN PROGRESS |
| A13 | 실제 오류 해결 기록 | 오류 기록 | 1~6 | docs/ERROR_LOG.md | 실제 로그·재검증 | 1·2단계 실제 오류 및 재검증 기록, 이후 계속 갱신 | ERROR_LOG.md | IN PROGRESS |
| A14 | 실제 실행 화면·시연 영상 | 캡처·3~5분 MP4 | 2~6 | docs/SCREENSHOTS, docs/DEMO_SCRIPT.md | 기기 실행·재생 | 연결 기기·에뮬레이터 없음 | — | BLOCKED |
| A15 | 최종 개발 결과보고서 | PDF | 6 | docs/FINAL_REPORT.md | 필수 목차·실제 내용 검토 | 미실행 | — | NOT STARTED |
| F01 | 콘텐츠 등록 | 핵심 기능 | 3 | data·ui 예정 | DB·UI 기능 시나리오 | 미실행 | — | NOT STARTED |
| F02 | 콘텐츠 조회 | 핵심 기능 | 3 | data·ui 예정 | DB·UI 기능 시나리오 | 미실행 | — | NOT STARTED |
| F03 | 콘텐츠 수정 | 핵심 기능 | 3 | data·ui 예정 | DB·UI 기능 시나리오 | 미실행 | — | NOT STARTED |
| F04 | 콘텐츠 삭제 | 핵심 기능 | 3 | data·ui 예정 | DB·UI 기능 시나리오 | 미실행 | — | NOT STARTED |
| F05 | 3개 채널·4개 콘텐츠 유형 관리 | 핵심 기능 | 3 | data·ui 예정 | DB·UI 기능 시나리오 | 미실행 | — | NOT STARTED |
| F06 | 채널·상태·키워드 복합 검색 | 핵심 기능 | 3 | data·ui 예정 | DB·UI 기능 시나리오 | 미실행 | — | NOT STARTED |
| F07 | 목표 발행일·D-Day | 핵심 기능 | 3 | data·ui 예정 | DB·UI 기능 시나리오 | 미실행 | — | NOT STARTED |
| F08 | 체크리스트 확인·변경 | 핵심 기능 | 3 | data·ui 예정 | DB·UI 기능 시나리오 | 미실행 | — | NOT STARTED |
| F09 | 제작 진행률 자동 계산 | 핵심 기능 | 3 | data·ui 예정 | DB·UI 기능 시나리오 | 미실행 | — | NOT STARTED |
| F10 | 발행 상태 관리 | 핵심 기능 | 3 | data·ui 예정 | DB·UI 기능 시나리오 | 미실행 | — | NOT STARTED |
| F11 | 조회수 직접 입력 | 핵심 기능 | 3 | data·ui 예정 | DB·UI 기능 시나리오 | 미실행 | — | NOT STARTED |
| F12 | 채널별 성과 통계 | 핵심 기능 | 3 | data·ui 예정 | DB·UI 기능 시나리오 | 미실행 | — | NOT STARTED |
| F13 | 채널별 체크리스트 자동 생성 | 핵심 기능 | 3 | data·ui 예정 | DB·UI 기능 시나리오 | 미실행 | — | NOT STARTED |
| F14 | 샘플 생성·안전한 초기화 | 핵심 기능 | 3 | data·ui 예정 | DB·UI 기능 시나리오 | 미실행 | — | NOT STARTED |
| F15 | 오프라인 데이터 영속성 | 핵심 기능 | 3 | data·ui 예정 | DB·UI 기능 시나리오 | 미실행 | — | NOT STARTED |
| P01 | JDK17·Gradle8.11.1·API26/35/35 | 빌드 설정 | 1 | gradle/libs.versions.toml, app/build.gradle.kts | 도구·APK 메타데이터 | JDK17·Gradle8.11.1·APK API26/35/35 확인 | evidence/step01/apk-final-metadata.log | VERIFIED |
| P02 | Kotlin DSL·Catalog·Wrapper 전체 | 재현 빌드 | 1 | gradle/, gradlew, gradlew.bat | Wrapper SHA·빌드 | Wrapper JAR 공식 SHA 일치, ZIP 체크섬 고정, 빌드 성공 | evidence/step01/apk-metadata.log | VERIFIED |
| P03 | 호환 안정 버전 및 이유 기록 | 기술 결정 | 1 | docs/ARCHITECTURE.md | AAR 메타데이터·빌드 | AAR 메타데이터·KSP·컴파일 PASS, Room DB 동작은 3단계 | ARCHITECTURE.md, TEST_REPORT.md | VERIFIED |
| P04 | XML·ViewBinding·Material3 Light | UI 기본 구조 | 1~2 | layout/, values/themes.xml | 리소스·ViewBinding 컴파일·기기 | 소스/문서 작성, 최종 검사 결과는 TEST_REPORT 참조 | TEST_REPORT.md | IMPLEMENTED |
| P05 | 홈·보관함·등록/수정·상세·설정 | 5개 화면 상세 UI | 2 | ui/, res/layout/ | 실제 화면 크기·상태 검증 | 6개 발행 워크스페이스 XML UI, 실기기NOT RUN | SCREEN_DESIGN.md | IMPLEMENTED |
| P06 | MVVM·Repository 패키지 설계 | 설계 및 실제 데이터 흐름 | 1~3 | ui/preview/, ui/add/ | ViewModel·Repository 연결 | UI는 ViewModel/StateFlow/PreviewSource, 실제 Repository·Room은 3단계 | ARCHITECTURE.md | IN PROGRESS |
| P07 | 상단·하단 메뉴·뒤로 가기 | Navigation shell | 1 | MainActivity.kt, NavigationSmokeTest.kt | 계측 테스트 | 코드·정적 계약 PASS, 기기 뒤로 가기 NOT RUN | NavigationSmokeTest.kt | IMPLEMENTED |
| P08 | Edge-to-Edge·Insets·IME | 시스템 영역 대응 | 1~2 | MainActivity.kt | 제스처·3버튼·키보드 기기 테스트 | 소스/문서 작성, 최종 검사 결과는 TEST_REPORT 참조 | TEST_REPORT.md | IMPLEMENTED |
| P09 | 브랜드 토큰·타이포그래피 | 리소스 체계 | 1 | values/colors.xml, dimens.xml, styles.xml | XML 컴파일·실제 가독성 | 소스/문서 작성, 최종 검사 결과는 TEST_REPORT 참조 | TEST_REPORT.md | IMPLEMENTED |
| P10 | Adaptive·일반·모노크롬 앱 아이콘 | 런처 아이콘 | 1 | mipmap-anydpi*, drawable/ | 리소스 컴파일·런처 마스크 | 일반/원형 Adaptive·monochrome·브랜드 SVG 제공, 런처 실행 NOT RUN | res/mipmap-anydpi/, branding/ | IMPLEMENTED |
| P11 | 24dp 일관된 Vector·색상 selector | UI 아이콘 | 1 | drawable/, color/ | 리소스 컴파일 | 필요한 24dp Vector·selector AAPT 및 Lint PASS | evidence/step01/lintDebug.log | VERIFIED |
| P12 | 48dp·글자 크기·접근성·대비 | 접근성 | 2~6 | ui/common/Accessibility.kt, res/ | Lint·TalkBack·큰 글씨 | 48dp·대비·제목/체크 접근성 구현 및 정적 대비 PASS, TalkBack NOT RUN | ScreenStructureTest, DesignContrastTest | IN PROGRESS |
| P13 | Loading·Empty·Error·Success | 화면 상태 | 2~3 | ui/adapter/StateAdapter.kt | 각 상태 표시·복구 | 빈 목록·검색 없음·로딩·오류·정상 상태와 복구 UI 구현 | SCREEN_DESIGN.md | IMPLEMENTED |
| P14 | 6개 연관 테이블·FK·인덱스·CASCADE | DB | 3 | docs/DATABASE_DESIGN.md | Room·DB 테스트 | 6개 테이블 설계 완료, 실제 FK/쿼리/DB 구현은STEP03 | DATABASE_DESIGN.md | NOT STARTED |
| P15 | 콘텐츠·체크리스트 트랜잭션 | 원자성 | 3 | data/repository 예정 | 실패 롤백 테스트 | 미실행 | — | NOT STARTED |
| P16 | Singleton·메인 스레드 쿼리 금지 | DB 스레드 안전 | 3 | data/db 예정 | 코드·기기 검증 | 미실행 | — | NOT STARTED |
| P17 | StateFlow·repeatOnLifecycle | UI 상태 수집 | 3 | ui/common/BindingFragment.kt, ui/preview/ | 수명주기·회전 검증 | UI 미리보기 ViewModel StateFlow와 repeatOnLifecycle 사용, Room 연동은 후속 | ARCHITECTURE.md | IMPLEMENTED |
| P18 | Fragment ViewBinding 해제 | 뷰 수명주기 | 1~3 | ui/common/BindingFragment.kt | 소스·회전·반복 이동 | BindingFragment에서 해제, RecyclerView adapter·dialog도 해제 | 소스·Lint | IMPLEMENTED |
| P19 | 중복 저장·입력 검증 | 저장 안전성 | 3 | ui/add/, ui/preview/ | 연타·잘못된 입력 테스트 | UI 입력 검증·중복 적용 차단 구현, 실제 DB 중복 저장 방지는 3단계 | 35개 단위 테스트 | IN PROGRESS |
| P20 | 샘플/사용자 구분·안전 삭제 | 사용자 데이터 보호 | 3 | docs/DATABASE_DESIGN.md | 샘플 삭제·편집 데이터 보존 | 미실행 | — | NOT STARTED |
| P21 | 무분별한 destructive migration 금지 | 데이터 보존 | 3~6 | data/db 예정 | migration 테스트 | 미실행 | — | NOT STARTED |
| P22 | 완전 오프라인·권한 최소화 | 외부 서비스 없음 | 1~3 | AndroidManifest.xml | APK 권한·기능 오프라인 | 기반 작성, 이후 단계·검증 필요 | 관련 문서 | IN PROGRESS |
| P23 | Windows Android Studio 재빌드 | 이식성 | 1~6 | README.md | Windows 실제 빌드 | 기반 작성, 이후 단계·검증 필요 | 관련 문서 | IN PROGRESS |
| P24 | Debug APK·테스트 APK 생성 | 설치 산출물 | 1 | app/build/outputs/apk | APK 메타데이터·서명 | 앱 및 테스트 APK 생성, 패키지·SDK·서명 확인, 설치 NOT RUN | evidence/step01/apk-final-metadata.log | VERIFIED |
| P25 | 4개 Gradle 검사·실제 테스트 수 | 테스트 증거 | 1~6 | docs/evidence/step02/ | 명령 종료·XML 결과 | STEP02R 네 명령PASS, 단위68개PASS, 계측3개 컴파일/실행0개 | TEST_REPORT.md | VERIFIED |
| P26 | 기기 테스트의 실제 실행 구분 | 실행 증거 | 1~6 | NavigationSmokeTest.kt | connectedDebugAndroidTest | 연결 기기·에뮬레이터 없음 | — | BLOCKED |
| P27 | Git ignore·개인정보/비밀 보호 | 공개 저장소 보호 | 1~6 | .gitignore, docs/private | ignore·원문 비식별 검토 | ignore 및 개인정보 원문 제외·공개 사본 비식별 확인 | TEST_REPORT.md | VERIFIED |
| P28 | main·원격 반영·Push·PR 승인 | Git 보호 | 1~6 | AGENTS.md | 사용자 승인·Git 상태 | 초기 main Push 승인/완료, feature Push·PR·Merge 별도 승인 필요 | STEP01_GIT_APPROVAL, STEP02 | IN PROGRESS |
| P29 | 진실한 6단계 기록·12항목 보고 | 개발 기록 | 1~6 | docs/ | 실제 작업·증거 대조 | 기반 작성, 이후 단계·검증 필요 | 관련 문서 | IN PROGRESS |
| P30 | 최종 ZIP·5개 제출 항목 | 제출 패키징 | 6 | docs/FINAL_REPORT.md | PDF·MP4·소스·ZIP 검사 | 미실행 | — | NOT STARTED |
| P31 | 2단계·3단계 임의 진행 금지 | 범위 관리 | 1~6 | AGENTS.md | 승인 범위와 실제 diff | STEP02R 승인 범위만 구현, 원격/실제Room/STEP03 미착수 | AGENTS.md | VERIFIED |
| U01 | 홈 통합 현황·일정·진행 목록 | 2단계 UI | 2 | HomeFragment, item_home_header | 컴파일·필터/진행률 단위 | 구현·컴파일 및 명시한 정적/단위 범위 확인, 실제 화면 실행 NOT RUN | TEST_REPORT.md, evidence/step02/ | IMPLEMENTED |
| U02 | 보관함 검색·채널/상태 필터·입력 삭제 | 2단계 UI | 2 | ContentListFragment, item_library_header | 필터 규칙 단위 | 구현·컴파일 및 명시한 정적/단위 범위 확인, 실제 화면 실행 NOT RUN | TEST_REPORT.md, evidence/step02/ | IMPLEMENTED |
| U03 | ListAdapter·DiffUtil·안정 ID·체크 상태 | 2단계 UI | 2 | ui/adapter/ | 컴파일·미리보기 ID/체크 단위 | 구현·컴파일 및 명시한 정적/단위 범위 확인, 실제 화면 실행 NOT RUN | TEST_REPORT.md, evidence/step02/ | IMPLEMENTED |
| U04 | 등록/수정 UI·채널 유형·날짜·원고 | 2단계 UI | 2 | ContentAddFragment, fragment_content_add | 입력 규칙·XML 단위 | 구현·컴파일 및 명시한 정적/단위 범위 확인, 실제 화면 실행 NOT RUN | TEST_REPORT.md, evidence/step02/ | IMPLEMENTED |
| U05 | 제목 오류·저장/취소·미적용 이탈 확인 | 2단계 UI | 2 | ContentAddFragment, EditorViewModel | 단위·계측 컴파일, UI실행NOT RUN | 구현·컴파일 및 명시한 정적/단위 범위 확인, 실제 화면 실행 NOT RUN | TEST_REPORT.md, evidence/step02/ | IMPLEMENTED |
| U06 | 상세 체크리스트·진행률·상태·조회수 | 2단계 UI | 2 | ContentDetailFragment, ChecklistAdapter | 규칙 단위·컴파일 | 구현·컴파일 및 명시한 정적/단위 범위 확인, 실제 화면 실행 NOT RUN | TEST_REPORT.md, evidence/step02/ | IMPLEMENTED |
| U07 | 수정 이동·삭제 확인 MaterialDialog | 2단계 UI | 2 | ContentDetailFragment, NavGraph | 6경로 계약·컴파일 | 구현·컴파일 및 명시한 정적/단위 범위 확인, 실제 화면 실행 NOT RUN | TEST_REPORT.md, evidence/step02/ | IMPLEMENTED |
| U08 | 채널 통계·안전한 샘플 UI 초기화 | 2단계 UI | 2 | ChannelSettingsFragment, PreviewSource | 초기화 보호 단위 | 구현·컴파일 및 명시한 정적/단위 범위 확인, 실제 화면 실행 NOT RUN | TEST_REPORT.md, evidence/step02/ | IMPLEMENTED |
| U09 | 정상/빈 목록/검색 없음/로딩/오류 UI | 2단계 UI | 2 | StateAdapter, PreviewViewModel | 컴파일·계측 컴파일 | 구현·컴파일 및 명시한 정적/단위 범위 확인, 실제 화면 실행 NOT RUN | TEST_REPORT.md, evidence/step02/ | IMPLEMENTED |
| U10 | 명시적 임시 모델·데이터 계층·안내 | 2단계 UI | 2 | ui/preview/, activity_main | 소스·비영속성 단위 | 구현·컴파일 및 명시한 정적/단위 범위 확인, 실제 화면 실행 NOT RUN | TEST_REPORT.md, evidence/step02/ | IMPLEMENTED |
| U11 | 스크롤·큰 글씨·sw600dp·Insets·대비 | 2단계 UI | 2 | res/layout/, res/values-sw600dp, MainActivity | 정적 구조·대비, 실제기기NOT RUN | 구현·컴파일 및 명시한 정적/단위 범위 확인, 실제 화면 실행 NOT RUN | TEST_REPORT.md, evidence/step02/ | IMPLEMENTED |
| U12 | 2단계 화면·흐름·완료 보고 기록 | 2단계 UI | 2 | SCREEN_DESIGN, NAVIGATION_FLOW, STEP02_REPORT | 문서·실제 로그 대조 | 구현·컴파일 및 명시한 정적/단위 범위 확인, 실제 화면 실행 NOT RUN | TEST_REPORT.md, evidence/step02/ | IMPLEMENTED |
| R01 | 콘텐츠 발행 워크스페이스 서비스 정의 | STEP02R | 2-R | README, PUBLISHING_FLOW | 소스·문서·실제 로그 대조 | 소스/설계/명시한 단위·정적 범위 확인, 실기기UI NOT RUN | STEP02_REDESIGN_REPORT.md | IMPLEMENTED |
| R02 | 시안 기반 컬러·밀도·헤더·미리보기 라벨 | STEP02R | 2-R | SCREEN_DESIGN, res/ | 소스·문서·실제 로그 대조 | 소스/설계/명시한 단위·정적 범위 확인, 실기기UI NOT RUN | STEP02_REDESIGN_REPORT.md | IMPLEMENTED |
| R03 | 6개 Fragment와4개 하단 탭 | STEP02R | 2-R | NavGraph, menu, NavigationDestinations | 소스·문서·실제 로그 대조 | 소스/설계/명시한 단위·정적 범위 확인, 실기기UI NOT RUN | STEP02_REDESIGN_REPORT.md | IMPLEMENTED |
| R04 | 9개 경로와 Back/입력 보호 | STEP02R | 2-R | MainActivity, NavGraph, Editor | 소스·문서·실제 로그 대조 | 소스/설계/명시한 단위·정적 범위 확인, 실기기UI NOT RUN | STEP02_REDESIGN_REPORT.md | IMPLEMENTED |
| R05 | READY와 별도 발행 지연 | STEP02R | 2-R | PreviewModels, PublishingRules | 소스·문서·실제 로그 대조 | 소스/설계/명시한 단위·정적 범위 확인, 실기기UI NOT RUN | STEP02_REDESIGN_REPORT.md | IMPLEMENTED |
| R06 | 유형별 자료 준비 조건·선택 항목 | STEP02R | 2-R | PublishingRules | 소스·문서·실제 로그 대조 | 소스/설계/명시한 단위·정적 범위 확인, 실기기UI NOT RUN | STEP02_REDESIGN_REPORT.md | IMPLEMENTED |
| R07 | 같은 지표 원천의 히어로 통계 | STEP02R | 2-R | HomeFragment, GrowthFixtures | 소스·문서·실제 로그 대조 | 소스/설계/명시한 단위·정적 범위 확인, 실기기UI NOT RUN | STEP02_REDESIGN_REPORT.md | IMPLEMENTED |
| R08 | 주간 날짜·예정/완료·선택 캘린더 | STEP02R | 2-R | HomeFragment, PublishingRules | 소스·문서·실제 로그 대조 | 소스/설계/명시한 단위·정적 범위 확인, 실기기UI NOT RUN | STEP02_REDESIGN_REPORT.md | IMPLEMENTED |
| R09 | 채널 미니 카드와 보관함 필터 이동 | STEP02R | 2-R | HomeFragment | 소스·문서·실제 로그 대조 | 소스/설계/명시한 단위·정적 범위 확인, 실기기UI NOT RUN | STEP02_REDESIGN_REPORT.md | IMPLEMENTED |
| R10 | 미디어·시각·남은 시간 중심 타임라인 | STEP02R | 2-R | ContentAdapter | 소스·문서·실제 로그 대조 | 소스/설계/명시한 단위·정적 범위 확인, 실기기UI NOT RUN | STEP02_REDESIGN_REPORT.md | IMPLEMENTED |
| R11 | 미디어 카드와검색·채널/상태 복합필터 | STEP02R | 2-R | ContentListFragment, ContentAdapter | 소스·문서·실제 로그 대조 | 소스/설계/명시한 단위·정적 범위 확인, 실기기UI NOT RUN | STEP02_REDESIGN_REPORT.md | IMPLEMENTED |
| R12 | 미디어 없음/예시/접근 불가 상태 | STEP02R | 2-R | PublishingModels | 소스·문서·실제 로그 대조 | 소스/설계/명시한 단위·정적 범위 확인, 실기기UI NOT RUN | STEP02_REDESIGN_REPORT.md | IMPLEMENTED |
| R13 | 예시 파일 첨부·교체·제거·순서 | STEP02R | 2-R | ContentAddFragment | 소스·문서·실제 로그 대조 | 소스/설계/명시한 단위·정적 범위 확인, 실기기UI NOT RUN | STEP02_REDESIGN_REPORT.md | IMPLEMENTED |
| R14 | 날짜/시간 및 과거 일정 안내 | STEP02R | 2-R | ContentAddFragment, PreviewRules | 소스·문서·실제 로그 대조 | 소스/설계/명시한 단위·정적 범위 확인, 실기기UI NOT RUN | STEP02_REDESIGN_REPORT.md | IMPLEMENTED |
| R15 | 콘텐츠 복수 미리 알림 | STEP02R | 2-R | ReminderSettings, configureReminders | 소스·문서·실제 로그 대조 | 소스/설계/명시한 단위·정적 범위 확인, 실기기UI NOT RUN | STEP02_REDESIGN_REPORT.md | IMPLEMENTED |
| R16 | 기존 입력·알림 재생성 보존 | STEP02R | 2-R | EditorViewModel | 소스·문서·실제 로그 대조 | 소스/설계/명시한 단위·정적 범위 확인, 실기기UI NOT RUN | STEP02_REDESIGN_REPORT.md | IMPLEMENTED |
| R17 | 상세 플레이어·갤러리·원고 UI | STEP02R | 2-R | ContentDetailFragment | 소스·문서·실제 로그 대조 | 소스/설계/명시한 단위·정적 범위 확인, 실기기UI NOT RUN | STEP02_REDESIGN_REPORT.md | IMPLEMENTED |
| R18 | 복사·SNS 발행 지원 예정 안내 | STEP02R | 2-R | PublishingPresentation, Detail | 소스·문서·실제 로그 대조 | 소스/설계/명시한 단위·정적 범위 확인, 실기기UI NOT RUN | STEP02_REDESIGN_REPORT.md | IMPLEMENTED |
| R19 | 직접 게시 확인·시각/URL UI | STEP02R | 2-R | Detail, PreviewSource | 소스·문서·실제 로그 대조 | 소스/설계/명시한 단위·정적 범위 확인, 실기기UI NOT RUN | STEP02_REDESIGN_REPORT.md | IMPLEMENTED |
| R20 | 성장 채널·지표·7/30일 필터 | STEP02R | 2-R | GrowthInsightsFragment | 소스·문서·실제 로그 대조 | 소스/설계/명시한 단위·정적 범위 확인, 실기기UI NOT RUN | STEP02_REDESIGN_REPORT.md | IMPLEMENTED |
| R21 | 경량 Area Chart·텍스트 대안 | STEP02R | 2-R | AreaChartView | 소스·문서·실제 로그 대조 | 소스/설계/명시한 단위·정적 범위 확인, 실기기UI NOT RUN | STEP02_REDESIGN_REPORT.md | IMPLEMENTED |
| R22 | 누적 지표·누락/0기준·합산 정책 | STEP02R | 2-R | GrowthCalculator | 소스·문서·실제 로그 대조 | 소스/설계/명시한 단위·정적 범위 확인, 실기기UI NOT RUN | STEP02_REDESIGN_REPORT.md | IMPLEMENTED |
| R23 | OCR 예정과 예시 수동 기록 구분 | STEP02R | 2-R | GrowthFixtures, item_growth_header | 소스·문서·실제 로그 대조 | 소스/설계/명시한 단위·정적 범위 확인, 실기기UI NOT RUN | STEP02_REDESIGN_REPORT.md | IMPLEMENTED |
| R24 | 워크스페이스·채널·관리 예정 패널 | STEP02R | 2-R | Settings, ChannelAdapter | 소스·문서·실제 로그 대조 | 소스/설계/명시한 단위·정적 범위 확인, 실기기UI NOT RUN | STEP02_REDESIGN_REPORT.md | IMPLEMENTED |
| R25 | 기본 알림 설정과 권한 미구현 안내 | STEP02R | 2-R | Settings, PreviewViewModel | 소스·문서·실제 로그 대조 | 소스/설계/명시한 단위·정적 범위 확인, 실기기UI NOT RUN | STEP02_REDESIGN_REPORT.md | IMPLEMENTED |
| R26 | Room6개 테이블 확장 설계 | STEP02R | 2-R | DATABASE_DESIGN | 소스·문서·실제 로그 대조 | 소스/설계/명시한 단위·정적 범위 확인, 실기기UI NOT RUN | STEP02_REDESIGN_REPORT.md | VERIFIED |
| R27 | 안전한 미디어 파일·공유 설계 | STEP02R | 2-R | MEDIA_STORAGE_DESIGN | 소스·문서·실제 로그 대조 | 소스/설계/명시한 단위·정적 범위 확인, 실기기UI NOT RUN | STEP02_REDESIGN_REPORT.md | VERIFIED |
| R28 | OS 예약·권한·복구 설계 | STEP02R | 2-R | REMINDER_DESIGN | 소스·문서·실제 로그 대조 | 소스/설계/명시한 단위·정적 범위 확인, 실기기UI NOT RUN | STEP02_REDESIGN_REPORT.md | VERIFIED |
| R29 | 실제 피드백·시안·프롬프트·문서 보존 | STEP02R | 2-R | DEVELOPMENT_LOG, PROMPT_HISTORY | 소스·문서·실제 로그 대조 | 소스/설계/명시한 단위·정적 범위 확인, 실기기UI NOT RUN | STEP02_REDESIGN_REPORT.md | IMPLEMENTED |
| R30 | 기존35개 회귀 기준과 실제 검증 | STEP02R | 2-R | TEST_REPORT, evidence/step02r | 소스·문서·실제 로그 대조 | 소스/설계/명시한 단위·정적 범위 확인, 실기기UI NOT RUN | STEP02_REDESIGN_REPORT.md | VERIFIED |
| R31 | 새 APK·권한·해시·서명 | STEP02R | 2-R | evidence/step02r/apk-metadata.log | 소스·문서·실제 로그 대조 | 소스/설계/명시한 단위·정적 범위 확인, 실기기UI NOT RUN | STEP02_REDESIGN_REPORT.md | VERIFIED |
| R32 | 기존 이력/PR 보존·로컬만 작업 | STEP02R | 2-R | AGENTS.md, Git 상태 | 소스·문서·실제 로그 대조 | 소스/설계/명시한 단위·정적 범위 확인, 실기기UI NOT RUN | STEP02_REDESIGN_REPORT.md | VERIFIED |
| R33 | 독립 예시 데이터와 개발 도구 분리 | STEP02R | 2-R | PreviewSource, Settings | 소스·문서·실제 로그 대조 | 소스/설계/명시한 단위·정적 범위 확인, 실기기UI NOT RUN | STEP02_REDESIGN_REPORT.md | IMPLEMENTED |
| R34 | 기존 앱 아이콘 유지 | STEP02R | 2-R | mipmap, SCREEN_DESIGN | 소스·문서·실제 로그 대조 | 소스/설계/명시한 단위·정적 범위 확인, 실기기UI NOT RUN | STEP02_REDESIGN_REPORT.md | IMPLEMENTED |
| R35 | 실기기·글씨·IME·회전·TalkBack 검증 | STEP02R | 2-R | TEST_REPORT | 소스·문서·실제 로그 대조 | Cloud 연결 기기/에뮬레이터/KVM 없음 | STEP02_REDESIGN_REPORT.md | NOT RUN |
| X01 | 실제 Room6테이블·DAO·Repository | 후속 실제 기능 | 3 | 기술 설계 문서 | 후속 기기·기능 테스트 | 현재 실제 기능 미구현 | 설계 문서 | NOT STARTED |
| X02 | 실제 미디어 가져오기·영속 저장 | 후속 실제 기능 | 3 | 기술 설계 문서 | 후속 기기·기능 테스트 | 현재 실제 기능 미구현 | 설계 문서 | NOT STARTED |
| X03 | 실제 영상/사진/썸네일 | 후속 실제 기능 | 3 | 기술 설계 문서 | 후속 기기·기능 테스트 | 현재 실제 기능 미구현 | 설계 문서 | NOT STARTED |
| X04 | 실제 Clipboard/SNS 공유 | 후속 실제 기능 | 3 | 기술 설계 문서 | 후속 기기·기능 테스트 | 현재 실제 기능 미구현 | 설계 문서 | NOT STARTED |
| X05 | 실제 발행 기록·URL 영속성 | 후속 실제 기능 | 3 | 기술 설계 문서 | 후속 기기·기능 테스트 | 현재 실제 기능 미구현 | 설계 문서 | NOT STARTED |
| X06 | 실제 예약·알림·냉시작 상세 | 후속 실제 기능 | 3 | 기술 설계 문서 | 후속 기기·기능 테스트 | 현재 실제 기능 미구현 | 설계 문서 | NOT STARTED |
| X07 | 날짜별 수동 성과 기록 | 후속 실제 기능 | 3 | 기술 설계 문서 | 후속 기기·기능 테스트 | 현재 실제 기능 미구현 | 설계 문서 | NOT STARTED |
| X08 | OCR 후보확인·사용자 승인 저장 | 후속 실제 기능 | 5 | 기술 설계 문서 | 후속 기기·기능 테스트 | 현재 실제 기능 미구현 | 설계 문서 | NOT STARTED |
| X09 | 다시 알림·알림 썸네일 | 후속 실제 기능 | 5 | 기술 설계 문서 | 후속 기기·기능 테스트 | 현재 실제 기능 미구현 | 설계 문서 | NOT STARTED |
| X10 | 템플릿·해시태그 프리셋 | 후속 실제 기능 | 5 | 기술 설계 문서 | 후속 기기·기능 테스트 | 현재 실제 기능 미구현 | 설계 문서 | NOT STARTED |
| X11 | 백업·복원 | 후속 실제 기능 | 5 | 기술 설계 문서 | 후속 기기·기능 테스트 | 현재 실제 기능 미구현 | 설계 문서 | NOT STARTED |
| X12 | 미디어 공간 관리 | 후속 실제 기능 | 5 | 기술 설계 문서 | 후속 기기·기능 테스트 | 현재 실제 기능 미구현 | 설계 문서 | NOT STARTED |
| X13 | 월간 캘린더 | 후속 실제 기능 | 5 | 기술 설계 문서 | 후속 기기·기능 테스트 | 현재 실제 기능 미구현 | 설계 문서 | NOT STARTED |
| X14 | 별도 승인 후 검토할 SNS 자동게시/수집 | 후속 실제 기능 | 별도승인 | 기술 설계 문서 | 후속 기기·기능 테스트 | 현재 실제 기능 미구현 | 설계 문서 | NOT STARTED |



등록 요구사항 122개. BLOCKED 3개, IMPLEMENTED 52개, IN PROGRESS 11개, NOT RUN 1개, NOT STARTED 39개, VERIFIED 16개.
실제 Room·영속 CRUD의 기존15개 핵심 기능 완료는0/15개다. UI·설계·미리보기 동작을 실제 기능 완료로 세지 않는다.

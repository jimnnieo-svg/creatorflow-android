# 요구사항 추적

상태 NOT STARTED / IN PROGRESS / IMPLEMENTED / VERIFIED / NOT RUN / BLOCKED.
IMPLEMENTED는 실제 화면 실행 PASS를 뜻하지 않는다. VERIFIED는 해당 검증 범위와 증거가 있는 경우에만 사용한다.
15개 핵심 기능 F01~F15는 STEP03 실제 코드에 연결했다. IMPLEMENTED는 Android 런타임 검증 완료를 뜻하지 않는다.
본 표는 교수님 요구사항 A01~A15, 기능 F01~F15, 공통 및 초기화 요구사항 P01~P31을 등록한다.
세부 공개 기록은 prompts/에, 새STEP03 실제 원문은 비공개 docs/private에 보존한다.
U/R 행은 이전 UI 단계 기록이며 S 행은 현재 실제 기능과 검증 경계다.

| ID | 요구사항 | 대응 기능/문서 | 단계 | 관련 소스 | 검증 방법 | 실제 검증 결과 | 증빙 | 상태 |
|---|---|---|---|---|---|---|---|---|
| A01 | Kotlin Android 네이티브 앱 | 앱 | 1 | app/build.gradle.kts | assembleDebug | Kotlin Android 앱 빌드·APK 메타데이터 확인 | evidence/step01/assembleDebug.log | VERIFIED |
| A02 | 주요 기능 4개 이상 | 15개 핵심 기능 | 3 | 예정 | 실제 시나리오 | CRUD·검색·체크·미디어·알림·성과의 코드 연결, 기기 사용 시나리오 NOT RUN | STEP03_REPORT.md, TEST_REPORT.md | IMPLEMENTED |
| A03 | Fragment 4개 이상 | 5개 Fragment | 1~2 | app/src/main/java/com/jimin/creatorflow/ui | 계측 이동 테스트 | 6개 Fragment·4개 탭, XML 계약·컴파일 PASS, 실기기NOT RUN | STEP02_REDESIGN_REPORT.md | IMPLEMENTED |
| A04 | Navigation Component | 5개 목적지·하단 메뉴 | 1 | app/src/main/res/navigation/main_navigation.xml | 단위·계측 테스트 | XML 계약·메뉴 정책 9개 PASS, 기기 이동 NOT RUN | TEST_REPORT.md | IMPLEMENTED |
| A05 | RecyclerView와 Adapter | 콘텐츠 목록 | 2~3 | app/src/main/java/com/jimin/creatorflow/ui/adapter | 목록 표시·변경 검증 | 콘텐츠·체크리스트·채널 RecyclerView/ListAdapter 구현·컴파일, 기기 실행 NOT RUN | ui/adapter/, step02 테스트 증빙 | IMPLEMENTED |
| A06 | Room SQLite 실제 사용 | 로컬 영속성 | 3 | data/, ui/, media/, reminders/ | 기기 DB 테스트·재시작 | 실제 Room6테이블/DAO/KSP schema·앱 연결, Android Room 실행 NOT RUN | STEP03_REPORT.md, TEST_REPORT.md | IMPLEMENTED |
| A07 | Entity·DAO·AppDatabase | 3개 데이터 테이블 | 3 | data/, ui/, media/, reminders/ | Room schema·CRUD 테스트 | 6 Entity/DAO/AppDatabase 구현·KSP 생성, Android 실행 NOT RUN | STEP03_REPORT.md, TEST_REPORT.md | IMPLEMENTED |
| A08 | 테이블·컬럼·타입·PK·FK 명시 | DB 설계 문서 | 1 | docs/DATABASE_DESIGN.md | 설계 검토 | 6테이블 export JSON의 타입/PK/FK/default 확인, 호스트 SQLite DDL10 PASS | STEP03_REPORT.md, TEST_REPORT.md | VERIFIED |
| A09 | Git/GitHub 버전 관리 | 기존 저장소 | 1~6 | AGENTS.md | 승인 후 실제 commit·remote refs 확인 | PR #1 지정 head 병합·main 동기화, feature/step03-core 원격 Push·PR #2 생성, main Merge 미실행 | STEP03_REPORT.md, TEST_REPORT.md | IN PROGRESS |
| A10 | 중간 기획안과 결과 연계 | 비교 문서 | 6 | docs/PLAN_COMPARISON.md | 실제 기획안 대응 | 기획안 미제공 | — | BLOCKED |
| A11 | 설치와 실행 방법 | README | 1~6 | README.md | Windows·기기 실행 | 기반 작성, 이후 단계·검증 필요 | 관련 문서 | IN PROGRESS |
| A12 | 실제 AI 프롬프트 기록 | 6단계 프롬프트 | 1~6 | docs/prompts/ | 실제 원문과 대조 | 공통/1/2/2R/3 실제 요청 보존, 개인정보/새STEP03 원문 비공개, 후속 프롬프트 미수신 | STEP03_REPORT.md, TEST_REPORT.md | IN PROGRESS |
| A13 | 실제 오류 해결 기록 | 오류 기록 | 1~6 | docs/ERROR_LOG.md | 실제 로그·재검증 | STEP03 실제 compile/Lint 오류·수정/성공 로그 추가, 후속 단계 미착수 | STEP03_REPORT.md, TEST_REPORT.md | IN PROGRESS |
| A14 | 실제 실행 화면·시연 영상 | 캡처·3~5분 MP4 | 2~6 | docs/SCREENSHOTS, docs/DEMO_SCRIPT.md | 기기 실행·재생 | 사용자 결정으로 실기기 UI/ADB·촬영을 STEP06에 연기 | STEP03_REPORT.md, TEST_REPORT.md | NOT RUN |
| A15 | 최종 개발 결과보고서 | PDF | 6 | docs/FINAL_REPORT.md | 필수 목차·실제 내용 검토 | 미실행 | — | NOT STARTED |
| F01 | 콘텐츠 등록 | 핵심 기능 | 3 | data/, ui/, media/, reminders/ | DB·UI 기능 시나리오 | 실제 Repository/Room·관련 UI 연결·최종 컴파일 PASS, Android 기능 실행 NOT RUN | STEP03_REPORT.md, TEST_REPORT.md | IMPLEMENTED |
| F02 | 콘텐츠 조회 | 핵심 기능 | 3 | data/, ui/, media/, reminders/ | DB·UI 기능 시나리오 | 실제 Repository/Room·관련 UI 연결·최종 컴파일 PASS, Android 기능 실행 NOT RUN | STEP03_REPORT.md, TEST_REPORT.md | IMPLEMENTED |
| F03 | 콘텐츠 수정 | 핵심 기능 | 3 | data/, ui/, media/, reminders/ | DB·UI 기능 시나리오 | 실제 Repository/Room·관련 UI 연결·최종 컴파일 PASS, Android 기능 실행 NOT RUN | STEP03_REPORT.md, TEST_REPORT.md | IMPLEMENTED |
| F04 | 콘텐츠 삭제 | 핵심 기능 | 3 | data/, ui/, media/, reminders/ | DB·UI 기능 시나리오 | 실제 Repository/Room·관련 UI 연결·최종 컴파일 PASS, Android 기능 실행 NOT RUN | STEP03_REPORT.md, TEST_REPORT.md | IMPLEMENTED |
| F05 | 3개 채널·4개 콘텐츠 유형 관리 | 핵심 기능 | 3 | data/, ui/, media/, reminders/ | DB·UI 기능 시나리오 | 실제 Repository/Room·관련 UI 연결·최종 컴파일 PASS, Android 기능 실행 NOT RUN | STEP03_REPORT.md, TEST_REPORT.md | IMPLEMENTED |
| F06 | 채널·상태·키워드 복합 검색 | 핵심 기능 | 3 | data/, ui/, media/, reminders/ | DB·UI 기능 시나리오 | 실제 Repository/Room·관련 UI 연결·최종 컴파일 PASS, Android 기능 실행 NOT RUN | STEP03_REPORT.md, TEST_REPORT.md | IMPLEMENTED |
| F07 | 목표 발행일·D-Day | 핵심 기능 | 3 | data/, ui/, media/, reminders/ | DB·UI 기능 시나리오 | 실제 Repository/Room·관련 UI 연결·최종 컴파일 PASS, Android 기능 실행 NOT RUN | STEP03_REPORT.md, TEST_REPORT.md | IMPLEMENTED |
| F08 | 체크리스트 확인·변경 | 핵심 기능 | 3 | data/, ui/, media/, reminders/ | DB·UI 기능 시나리오 | 실제 Repository/Room·관련 UI 연결·최종 컴파일 PASS, Android 기능 실행 NOT RUN | STEP03_REPORT.md, TEST_REPORT.md | IMPLEMENTED |
| F09 | 제작 진행률 자동 계산 | 핵심 기능 | 3 | data/, ui/, media/, reminders/ | DB·UI 기능 시나리오 | 실제 Repository/Room·관련 UI 연결·최종 컴파일 PASS, Android 기능 실행 NOT RUN | STEP03_REPORT.md, TEST_REPORT.md | IMPLEMENTED |
| F10 | 발행 상태 관리 | 핵심 기능 | 3 | data/, ui/, media/, reminders/ | DB·UI 기능 시나리오 | 실제 Repository/Room·관련 UI 연결·최종 컴파일 PASS, Android 기능 실행 NOT RUN | STEP03_REPORT.md, TEST_REPORT.md | IMPLEMENTED |
| F11 | 조회수 직접 입력 | 핵심 기능 | 3 | data/, ui/, media/, reminders/ | DB·UI 기능 시나리오 | 실제 Repository/Room·관련 UI 연결·최종 컴파일 PASS, Android 기능 실행 NOT RUN | STEP03_REPORT.md, TEST_REPORT.md | IMPLEMENTED |
| F12 | 채널별 성과 통계 | 핵심 기능 | 3 | data/, ui/, media/, reminders/ | DB·UI 기능 시나리오 | 실제 Repository/Room·관련 UI 연결·최종 컴파일 PASS, Android 기능 실행 NOT RUN | STEP03_REPORT.md, TEST_REPORT.md | IMPLEMENTED |
| F13 | 채널별 체크리스트 자동 생성 | 핵심 기능 | 3 | data/, ui/, media/, reminders/ | DB·UI 기능 시나리오 | 실제 Repository/Room·관련 UI 연결·최종 컴파일 PASS, Android 기능 실행 NOT RUN | STEP03_REPORT.md, TEST_REPORT.md | IMPLEMENTED |
| F14 | 샘플 생성·안전한 초기화 | 핵심 기능 | 3 | data/, ui/, media/, reminders/ | DB·UI 기능 시나리오 | 실제 Repository/Room·관련 UI 연결·최종 컴파일 PASS, Android 기능 실행 NOT RUN | STEP03_REPORT.md, TEST_REPORT.md | IMPLEMENTED |
| F15 | 오프라인 데이터 영속성 | 핵심 기능 | 3 | data/, ui/, media/, reminders/ | DB·UI 기능 시나리오 | 실제 Repository/Room·관련 UI 연결·최종 컴파일 PASS, Android 기능 실행 NOT RUN | STEP03_REPORT.md, TEST_REPORT.md | IMPLEMENTED |
| P01 | JDK17·Gradle8.11.1·API26/35/35 | 빌드 설정 | 1 | gradle/libs.versions.toml, app/build.gradle.kts | 도구·APK 메타데이터 | JDK17·Gradle8.11.1·APK API26/35/35 확인 | evidence/step01/apk-final-metadata.log | VERIFIED |
| P02 | Kotlin DSL·Catalog·Wrapper 전체 | 재현 빌드 | 1 | gradle/, gradlew, gradlew.bat | Wrapper SHA·빌드 | Wrapper JAR 공식 SHA 일치, ZIP 체크섬 고정, 빌드 성공 | evidence/step01/apk-metadata.log | VERIFIED |
| P03 | 호환 안정 버전 및 이유 기록 | 기술 결정 | 1 | docs/ARCHITECTURE.md | AAR 메타데이터·빌드 | AAR 메타데이터·KSP·컴파일 PASS, Room DB 동작은 3단계 | ARCHITECTURE.md, TEST_REPORT.md | VERIFIED |
| P04 | XML·ViewBinding·Material3 Light | UI 기본 구조 | 1~2 | layout/, values/themes.xml | 리소스·ViewBinding 컴파일·기기 | 소스/문서 작성, 최종 검사 결과는 TEST_REPORT 참조 | TEST_REPORT.md | IMPLEMENTED |
| P05 | 홈·보관함·등록/수정·상세·설정 | 5개 화면 상세 UI | 2 | ui/, res/layout/ | 실제 화면 크기·상태 검증 | 6개 발행 워크스페이스 XML UI, 실기기NOT RUN | SCREEN_DESIGN.md | IMPLEMENTED |
| P06 | MVVM·Repository 패키지 설계 | 설계 및 실제 데이터 흐름 | 1~3 | data/, ui/, media/, reminders/ | ViewModel·Repository 연결 | Fragment→Workspace/Editor ViewModel→실제 Repository→Room 연결 | STEP03_REPORT.md, TEST_REPORT.md | IMPLEMENTED |
| P07 | 상단·하단 메뉴·뒤로 가기 | Navigation shell | 1 | MainActivity.kt, NavigationSmokeTest.kt | 계측 테스트 | 코드·정적 계약 PASS, 기기 뒤로 가기 NOT RUN | NavigationSmokeTest.kt | IMPLEMENTED |
| P08 | Edge-to-Edge·Insets·IME | 시스템 영역 대응 | 1~2 | MainActivity.kt | 제스처·3버튼·키보드 기기 테스트 | 소스/문서 작성, 최종 검사 결과는 TEST_REPORT 참조 | TEST_REPORT.md | IMPLEMENTED |
| P09 | 브랜드 토큰·타이포그래피 | 리소스 체계 | 1 | values/colors.xml, dimens.xml, styles.xml | XML 컴파일·실제 가독성 | 소스/문서 작성, 최종 검사 결과는 TEST_REPORT 참조 | TEST_REPORT.md | IMPLEMENTED |
| P10 | Adaptive·일반·모노크롬 앱 아이콘 | 런처 아이콘 | 1 | mipmap-anydpi*, drawable/ | 리소스 컴파일·런처 마스크 | 일반/원형 Adaptive·monochrome·브랜드 SVG 제공, 런처 실행 NOT RUN | res/mipmap-anydpi/, branding/ | IMPLEMENTED |
| P11 | 24dp 일관된 Vector·색상 selector | UI 아이콘 | 1 | drawable/, color/ | 리소스 컴파일 | 필요한 24dp Vector·selector AAPT 및 Lint PASS | evidence/step01/lintDebug.log | VERIFIED |
| P12 | 48dp·글자 크기·접근성·대비 | 접근성 | 2~6 | ui/common/Accessibility.kt, res/ | Lint·TalkBack·큰 글씨 | 48dp·대비·제목/체크 접근성 구현 및 정적 대비 PASS, TalkBack NOT RUN | ScreenStructureTest, DesignContrastTest | IN PROGRESS |
| P13 | Loading·Empty·Error·Success | 화면 상태 | 2~3 | ui/adapter/StateAdapter.kt | 각 상태 표시·복구 | 빈 목록·검색 없음·로딩·오류·정상 상태와 복구 UI 구현 | SCREEN_DESIGN.md | IMPLEMENTED |
| P14 | 6개 연관 테이블·FK·인덱스·CASCADE | DB | 3 | data/, ui/, media/, reminders/ | Room·DB 테스트 | 6 Entity/FK/index/UNIQUE/cascade/restrict·KSP schema, Android 실행 NOT RUN | STEP03_REPORT.md, TEST_REPORT.md | IMPLEMENTED |
| P15 | 콘텐츠·체크리스트 트랜잭션 | 원자성 | 3 | data/, ui/, media/, reminders/ | 실패 롤백 테스트 | 실제 Repository withTransaction·호스트 DDL rollback PASS, Android transaction NOT RUN | STEP03_REPORT.md, TEST_REPORT.md | IMPLEMENTED |
| P16 | Singleton·메인 스레드 쿼리 금지 | DB 스레드 안전 | 3 | data/, ui/, media/, reminders/ | 코드·기기 검증 | applicationContext Singleton·suspend IO·메인 쿼리 허용 없음, Android 실행 NOT RUN | STEP03_REPORT.md, TEST_REPORT.md | IMPLEMENTED |
| P17 | StateFlow·repeatOnLifecycle | UI 상태 수집 | 3 | ui/common/BindingFragment.kt, ui/preview/ | 수명주기·회전 검증 | Room Flow/StateFlow와 repeatOnLifecycle 유지, 실제 회전 테스트 NOT RUN | STEP03_REPORT.md, TEST_REPORT.md | IMPLEMENTED |
| P18 | Fragment ViewBinding 해제 | 뷰 수명주기 | 1~3 | ui/common/BindingFragment.kt | 소스·회전·반복 이동 | BindingFragment에서 해제, RecyclerView adapter·dialog도 해제 | 소스·Lint | IMPLEMENTED |
| P19 | 중복 저장·입력 검증 | 저장 안전성 | 3 | data/, ui/, media/, reminders/ | 연타·잘못된 입력 테스트 | busy/중복 요청·revision 충돌·입력 규칙·UNIQUE, JVM 관련 규칙 PASS, Android NOT RUN | STEP03_REPORT.md, TEST_REPORT.md | IMPLEMENTED |
| P20 | 샘플/사용자 구분·안전 삭제 | 사용자 데이터 보호 | 3 | data/, ui/, media/, reminders/ | 샘플 삭제·편집 데이터 보존 | isSample 수정 승격·샘플만 삭제·기본채널/성과 보호 코드, 계측 컴파일/실행 NOT RUN | STEP03_REPORT.md, TEST_REPORT.md | IMPLEMENTED |
| P21 | 무분별한 destructive migration 금지 | 데이터 보존 | 3~6 | data/, ui/, media/, reminders/ | migration 테스트 | 최초 schema v1·destructive fallback 없음, 실제 migration 실행 없음 | STEP03_REPORT.md, TEST_REPORT.md | IMPLEMENTED |
| P22 | 완전 오프라인·권한 최소화 | 외부 서비스 없음 | 1~3 | AndroidManifest.xml | APK 권한·기능 오프라인 | 실제 로컬 코드·Manifest 네트워크/갤러리 권한 없음, Android 오프라인 시나리오 NOT RUN | STEP03_REPORT.md, TEST_REPORT.md | IMPLEMENTED |
| P23 | Windows Android Studio 재빌드 | 이식성 | 1~6 | README.md | Windows 실제 빌드 | 기반 작성, 이후 단계·검증 필요 | 관련 문서 | IN PROGRESS |
| P24 | Debug APK·테스트 APK 생성 | 설치 산출물 | 1 | app/build/outputs/apk | APK 메타데이터·서명 | 앱 및 테스트 APK 생성, 패키지·SDK·서명 확인, 설치 NOT RUN | evidence/step01/apk-final-metadata.log | VERIFIED |
| P25 | 4개 Gradle 검사·실제 테스트 수 | 테스트 증거 | 1~6 | docs/evidence/step02/ | 명령 종료·XML 결과 | STEP03 네 태스크 PASS, JVM114 PASS·호스트 DDL10 PASS 별도·계측34 컴파일/실행0 | STEP03_REPORT.md, TEST_REPORT.md | VERIFIED |
| P26 | 기기 테스트의 실제 실행 구분 | 실행 증거 | 1~6 | NavigationSmokeTest.kt | connectedDebugAndroidTest | 사용자가 실기기 UI/ADB 종합 QA를 STEP06에 연기, Android 계측0개 | STEP03_REPORT.md, TEST_REPORT.md | NOT RUN |
| P27 | Git ignore·개인정보/비밀 보호 | 공개 저장소 보호 | 1~6 | .gitignore, docs/private | ignore·원문 비식별 검토 | ignore 및 개인정보 원문 제외·공개 사본 비식별 확인 | TEST_REPORT.md | VERIFIED |
| P28 | main·원격 반영·Push·PR 승인 | Git 보호 | 1~6 | AGENTS.md | 사용자 승인·Git 상태 | PR #1 지정 head Merge 승인/완료, STEP03 Push/PR 추가 승인 후 완료, main Merge는 승인 대기 | STEP03_REPORT.md, TEST_REPORT.md | IN PROGRESS |
| P29 | 진실한 6단계 기록·12항목 보고 | 개발 기록 | 1~6 | docs/ | 실제 작업·증거 대조 | 기반 작성, 이후 단계·검증 필요 | 관련 문서 | IN PROGRESS |
| P30 | 최종 ZIP·5개 제출 항목 | 제출 패키징 | 6 | docs/FINAL_REPORT.md | PDF·MP4·소스·ZIP 검사 | 미실행 | — | NOT STARTED |
| P31 | 2단계·3단계 임의 진행 금지 | 범위 관리 | 1~6 | AGENTS.md | 승인 범위와 실제 diff | 사용자 추가 승인으로 STEP03 Push/PR 완료, STEP03 Merge 및 STEP04~06 미실행 | STEP03_REPORT.md, TEST_REPORT.md | VERIFIED |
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
| R07 | 같은 지표 원천의 히어로 통계 | STEP02R | 2-R | HomeFragment, GrowthFixtures | 소스·문서·실제 로그 대조 | 현재 홈/성장은 실제 channel_metrics 원천으로 교체, Android 렌더링 NOT RUN | STEP03_REPORT.md, TEST_REPORT.md | IMPLEMENTED |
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
| R32 | 기존 이력/PR 보존·로컬만 작업 | STEP02R | 2-R | AGENTS.md, Git 상태 | 소스·문서·실제 로그 대조 | 이후 사용자 승인에 따른 PR #1 병합·기존 이력/산출물 보존, STEP03 로컬만 작업 | STEP03_REPORT.md, TEST_REPORT.md | VERIFIED |
| R33 | 독립 예시 데이터와 개발 도구 분리 | STEP02R | 2-R | PreviewSource, Settings | 소스·문서·실제 로그 대조 | 소스/설계/명시한 단위·정적 범위 확인, 실기기UI NOT RUN | STEP02_REDESIGN_REPORT.md | IMPLEMENTED |
| R34 | 기존 앱 아이콘 유지 | STEP02R | 2-R | mipmap, SCREEN_DESIGN | 소스·문서·실제 로그 대조 | 소스/설계/명시한 단위·정적 범위 확인, 실기기UI NOT RUN | STEP02_REDESIGN_REPORT.md | IMPLEMENTED |
| R35 | 실기기·글씨·IME·회전·TalkBack 검증 | STEP02R | 2-R | TEST_REPORT | 소스·문서·실제 로그 대조 | Cloud 연결 기기/에뮬레이터/KVM 없음 | STEP02_REDESIGN_REPORT.md | NOT RUN |
| X01 | 실제 Room6테이블·DAO·Repository | STEP03 실제 기능 | 3 | data/, media/, reminders/, ui/ | 후속 기기·기능 테스트 | STEP03 실제 코드·UI 연결 완료, JVM/정적 검증과 Android 실행 NOT RUN 구분 | STEP03_REPORT.md, TEST_REPORT.md | IMPLEMENTED |
| X02 | 실제 미디어 가져오기·영속 저장 | STEP03 실제 기능 | 3 | data/, media/, reminders/, ui/ | 후속 기기·기능 테스트 | STEP03 실제 코드·UI 연결 완료, JVM/정적 검증과 Android 실행 NOT RUN 구분 | STEP03_REPORT.md, TEST_REPORT.md | IMPLEMENTED |
| X03 | 실제 영상/사진/썸네일 | STEP03 실제 기능 | 3 | data/, media/, reminders/, ui/ | 후속 기기·기능 테스트 | STEP03 실제 코드·UI 연결 완료, JVM/정적 검증과 Android 실행 NOT RUN 구분 | STEP03_REPORT.md, TEST_REPORT.md | IMPLEMENTED |
| X04 | 실제 Clipboard/SNS 공유 | STEP03 실제 기능 | 3 | data/, media/, reminders/, ui/ | 후속 기기·기능 테스트 | STEP03 실제 코드·UI 연결 완료, JVM/정적 검증과 Android 실행 NOT RUN 구분 | STEP03_REPORT.md, TEST_REPORT.md | IMPLEMENTED |
| X05 | 실제 발행 기록·URL 영속성 | STEP03 실제 기능 | 3 | data/, media/, reminders/, ui/ | 후속 기기·기능 테스트 | STEP03 실제 코드·UI 연결 완료, JVM/정적 검증과 Android 실행 NOT RUN 구분 | STEP03_REPORT.md, TEST_REPORT.md | IMPLEMENTED |
| X06 | 실제 예약·알림·냉시작 상세 | STEP03 실제 기능 | 3 | data/, media/, reminders/, ui/ | 후속 기기·기능 테스트 | STEP03 실제 코드·UI 연결 완료, JVM/정적 검증과 Android 실행 NOT RUN 구분 | STEP03_REPORT.md, TEST_REPORT.md | IMPLEMENTED |
| X07 | 날짜별 수동 성과 기록 | STEP03 실제 기능 | 3 | data/, media/, reminders/, ui/ | 후속 기기·기능 테스트 | STEP03 실제 코드·UI 연결 완료, JVM/정적 검증과 Android 실행 NOT RUN 구분 | STEP03_REPORT.md, TEST_REPORT.md | IMPLEMENTED |
| X08 | STEP05 P0 통계 캡처 OCR·카드 확인·실제 저장 | 사용자 우선순위 변경 | 5 | OCR_STEP05_PRIORITY.md (설계) | 후속 기기·기능 테스트 | 요구/사전 설계 반영, 실제 OCR 미구현·엔진 NOT RUN | OCR_STEP05_PRIORITY.md | NOT STARTED |
| X09 | 다시 알림·알림 썸네일 | 후속 실제 기능 | 5 | 기술 설계 문서 | 후속 기기·기능 테스트 | 현재 실제 기능 미구현 | 설계 문서 | NOT STARTED |
| X10 | 템플릿·해시태그 프리셋 | 후속 실제 기능 | 5 | 기술 설계 문서 | 후속 기기·기능 테스트 | 현재 실제 기능 미구현 | 설계 문서 | NOT STARTED |
| X11 | 백업·복원 | 후속 실제 기능 | 5 | 기술 설계 문서 | 후속 기기·기능 테스트 | 현재 실제 기능 미구현 | 설계 문서 | NOT STARTED |
| X12 | 미디어 공간 관리 | 후속 실제 기능 | 5 | 기술 설계 문서 | 후속 기기·기능 테스트 | 현재 실제 기능 미구현 | 설계 문서 | NOT STARTED |
| X13 | 월간 캘린더 | 후속 실제 기능 | 5 | 기술 설계 문서 | 후속 기기·기능 테스트 | 현재 실제 기능 미구현 | 설계 문서 | NOT STARTED |
| X14 | 별도 승인 후 검토할 SNS 자동게시/수집 | 후속 실제 기능 | 별도승인 | 기술 설계 문서 | 후속 기기·기능 테스트 | 현재 실제 기능 미구현 | 설계 문서 | NOT STARTED |



등록 요구사항 122개. BLOCKED 3개, IMPLEMENTED 52개, IN PROGRESS 11개, NOT RUN 1개, NOT STARTED 39개, VERIFIED 16개.
실제 Room·영속 CRUD의 기존15개 핵심 기능 완료는0/15개다. UI·설계·미리보기 동작을 실제 기능 완료로 세지 않는다.

## STEP03 현재 기능과 검증 범위

| ID | 요구사항 | 대응 기능/문서 | 단계 | 관련 소스 | 검증 방법 | 실제 검증 결과 | 증빙 | 상태 |
|---|---|---|---|---|---|---|---|---|
| S01 | PR #1 정확 head 병합·main·새 feature | STEP03 | 3 | Git/merge JSON | 코드·JVM·KSP·Lint·빌드/계측 구분 | 원격 merge10adb36 및 main 일치 | STEP03_REPORT, evidence/step03 | VERIFIED |
| S02 | Room6 Entity/DAO/Singleton/schema | STEP03 | 3 | data/, app/schemas/ | 코드·JVM·KSP·Lint·빌드/계측 구분 | KSP/DDL 확인, Android Room NOT RUN | STEP03_REPORT, evidence/step03 | IMPLEMENTED |
| S03 | FK/UNIQUE/default/cascade/restrict DDL | STEP03 | 3 | scripts/verify_room_schema.py | 코드·JVM·KSP·Lint·빌드/계측 구분 | 호스트 SQLite10 PASS, Android 검증 아님 | STEP03_REPORT, evidence/step03 | VERIFIED |
| S04 | CRUD·기본 체크 transaction·revision | STEP03 | 3 | WorkspaceRepository | 코드·JVM·KSP·Lint·빌드/계측 구분 | 컴파일/관련 규칙, Android NOT RUN | STEP03_REPORT, evidence/step03 | IMPLEMENTED |
| S05 | 실제 복합 검색·홈 채널 이동 | STEP03 | 3 | List/Home/Repository | 코드·JVM·KSP·Lint·빌드/계측 구분 | 기존 검색 JVM 회귀, Android NOT RUN | STEP03_REPORT, evidence/step03 | IMPLEMENTED |
| S06 | 상태/준비/지연·체크/샘플 보호 | STEP03 | 3 | Repository/CoreRules/ChecklistAdapter | 코드·JVM·KSP·Lint·빌드/계측 구분 | JVM 규칙 PASS, DB/화면 NOT RUN | STEP03_REPORT, evidence/step03 | IMPLEMENTED |
| S07 | SAF 영상/복수 사진/썸네일 | STEP03 | 3 | ContentAdd/MediaStore | 코드·JVM·KSP·Lint·빌드/계측 구분 | Android provider 계측 컴파일, 실행 NOT RUN | STEP03_REPORT, evidence/step03 | IMPLEMENTED |
| S08 | 내부 streaming/원본·partial·경로 | STEP03 | 3 | SafeFiles/MediaStore | 코드·JVM·KSP·Lint·빌드/계측 구분 | SafeFiles JVM11 PASS, 실제 provider NOT RUN | STEP03_REPORT, evidence/step03 | IMPLEMENTED |
| S09 | 교체/정렬/hash/고아·삭제 보상 | STEP03 | 3 | Repository/EditorViewModel | 코드·JVM·KSP·Lint·빌드/계측 구분 | JVM/DDL·계측 컴파일, Android NOT RUN | STEP03_REPORT, evidence/step03 | IMPLEMENTED |
| S10 | 실제 메타데이터·썸네일/EXIF | STEP03 | 3 | MediaStore/MediaImages | 코드·JVM·KSP·Lint·빌드/계측 구분 | API26 호환 Lint PASS, 실제 코덱 NOT RUN | STEP03_REPORT, evidence/step03 | IMPLEMENTED |
| S11 | Media3 재생·사진 갤러리/확대 | STEP03 | 3 | ContentDetail/MediaDialog | 코드·JVM·KSP·Lint·빌드/계측 구분 | 컴파일/Lint, 실제 재생/뷰 NOT RUN | STEP03_REPORT, evidence/step03 | IMPLEMENTED |
| S12 | 실제 Clipboard·플랫폼 자료 | STEP03 | 3 | PublishingActions/CoreRules | 코드·JVM·KSP·Lint·빌드/계측 구분 | 자료 조합 JVM PASS, OS Clipboard NOT RUN | STEP03_REPORT, evidence/step03 | IMPLEMENTED |
| S13 | FileProvider·SEND/MULTIPLE·대안 | STEP03 | 3 | Manifest/media_paths/PublishingActions | 코드·JVM·KSP·Lint·빌드/계측 구분 | 범위 정적·계측 컴파일, 외부 공유 NOT RUN | STEP03_REPORT, evidence/step03 | IMPLEMENTED |
| S14 | 수동 완료·URL/조회수·재개방 | STEP03 | 3 | Repository/ContentDetail | 코드·JVM·KSP·Lint·빌드/계측 구분 | URL/숫자 규칙 PASS, Android transaction NOT RUN | STEP03_REPORT, evidence/step03 | IMPLEMENTED |
| S15 | UTC/ZoneId/DST·절대 시각 | STEP03 | 3 | CoreRules/Repository | 코드·JVM·KSP·Lint·빌드/계측 구분 | 명시한 순수 시각 규칙 JVM PASS, OS 변경 NOT RUN | STEP03_REPORT, evidence/step03 | VERIFIED |
| S16 | 복수 알림/설정/기본값 영속 | STEP03 | 3 | Repository/WorkspaceViewModel | 코드·JVM·KSP·Lint·빌드/계측 구분 | 시각/선택 규칙 JVM, DB/OS NOT RUN | STEP03_REPORT, evidence/step03 | IMPLEMENTED |
| S17 | 정확/일반 예약·권한·복구 | STEP03 | 3 | ReminderCoordinator/Receiver | 코드·JVM·KSP·Lint·빌드/계측 구분 | 컴파일/Lint·후보 정책 JVM PASS, 실제 OS NOT RUN | STEP03_REPORT, evidence/step03 | IMPLEMENTED |
| S18 | 알림 stale/중복/삭제/발행 방어 | STEP03 | 3 | CoreRules/DAO/Receiver | 코드·JVM·KSP·Lint·빌드/계측 구분 | 정책 JVM8 PASS, claim Android NOT RUN | STEP03_REPORT, evidence/step03 | IMPLEMENTED |
| S19 | 알림 상세 냉시작/누락 ID | STEP03 | 3 | MainActivity/NavigationSmoke | 코드·JVM·KSP·Lint·빌드/계측 구분 | 계측 컴파일, 실제 실행 NOT RUN | STEP03_REPORT, evidence/step03 | IMPLEMENTED |
| S20 | MANUAL 성과 CRUD/중복 확인 | STEP03 | 3 | MetricEditor/Repository | 코드·JVM·KSP·Lint·빌드/계측 구분 | 입력/지표 JVM, Android DB/UI NOT RUN | STEP03_REPORT, evidence/step03 | IMPLEMENTED |
| S21 | 실제 스냅샷·7/30·홈 원천 | STEP03 | 3 | GrowthCalculator/WorkspaceViewModel | 코드·JVM·KSP·Lint·빌드/계측 구분 | 기존 성장10+신규8 JVM PASS, Android NOT RUN | STEP03_REPORT, evidence/step03 | IMPLEMENTED |
| S22 | 실제 날짜 X·누락 segment·0/큰값 | STEP03 | 3 | ChartRules/AreaChartView | 코드·JVM·KSP·Lint·빌드/계측 구분 | 명시한 차트 데이터/위치 규칙 JVM PASS, Canvas 렌더링 NOT RUN | STEP03_REPORT, evidence/step03 | VERIFIED |
| S23 | 채널 정보/설정/로컬 안내 | STEP03 | 3 | Settings/Repository | 코드·JVM·KSP·Lint·빌드/계측 구분 | 컴파일/Lint, 기기 설정/저장 NOT RUN | STEP03_REPORT, evidence/step03 | IMPLEMENTED |
| S24 | 운영 Preview 제거 | STEP03 | 3 | src/test, final dex | 코드·JVM·KSP·Lint·빌드/계측 구분 | 운영 source/dex에 fixture4클래스 없음 | STEP03_REPORT, evidence/step03 | VERIFIED |
| S25 | 기존68+새46 JVM | STEP03 | 3 | testDebugUnitTest | 코드·JVM·KSP·Lint·빌드/계측 구분 | 114개 실행·실패0·오류0·skipped0 | STEP03_REPORT, evidence/step03 | VERIFIED |
| S26 | 계측34 작성/컴파일 | STEP03 | 3 | androidTest/ | 코드·JVM·KSP·Lint·빌드/계측 구분 | 계측 APK 생성 PASS, 실제 실행0개 | STEP03_REPORT, evidence/step03 | IMPLEMENTED |
| S27 | Android 전체 실기기·Room 실행 | STEP03 | 3 | DEVICE_QA_STEP03 | 코드·JVM·KSP·Lint·빌드/계측 구분 | 사용자 결정 STEP06 연기, 디자인 최종 승인 아님 | STEP03_REPORT, evidence/step03 | NOT RUN |
| S28 | 빌드/Lint·APK 서명/권한 | STEP03 | 3 | evidence/step03 | 코드·JVM·KSP·Lint·빌드/계측 구분 | 네 태스크 PASS, Lint0/0·동일 인증서·해시 | STEP03_REPORT, evidence/step03 | VERIFIED |
| S29 | 실제 원문/오류/개발 기록 | STEP03 | 3 | docs/, 비공개 원문 | 코드·JVM·KSP·Lint·빌드/계측 구분 | 요약/원문 구분·실패/성공 증거 보존 | STEP03_REPORT, evidence/step03 | IMPLEMENTED |
| S30 | STEP03 원격 Push/새 PR | STEP03 | 3 | AGENTS/Git | 코드·JVM·KSP·Lint·빌드/계측 구분 | 추가 승인 후 feature Push 및 PR #2 생성 완료, main Merge 없음 | STEP03_PUBLICATION_REPORT.md | VERIFIED |

## STEP05 P0 OCR 신규 요구 — 현재는 미구현

| ID | 요구사항 | 대응 기능/문서 | 단계 | 관련 소스 | 검증 방법 | 실제 검증 결과 | 증빙 | 상태 |
|---|---|---|---|---|---|---|---|---|
| O01 | ML Kit v2 한국어/영어 온디바이스 실제 OCR | OCR 최우선 | 5 | ocr/, data/Migrations.kt, schemas/2.json | JVM/호스트 SQL/컴파일/실제 Android 구분 | 실제 코드·빌드, JVM189/호스트10+10 PASS; Android NOT RUN | STEP05_REPORT, OCR_IMPLEMENTATION, evidence/step05 | IMPLEMENTED |
| O02 | YouTube/Instagram/Blog 플랫폼·채널·요구11지표 | OCR 최우선 | 5 | ocr/, data/Migrations.kt, schemas/2.json | JVM/호스트 SQL/컴파일/실제 Android 구분 | 실제 코드·빌드, JVM189/호스트10+10 PASS; Android NOT RUN | STEP05_REPORT, OCR_IMPLEMENTATION, evidence/step05 | IMPLEMENTED |
| O03 | 갤러리·복수·공유 진입·이미지 회전/크롭/재시도 | OCR 최우선 | 5 | ocr/, data/Migrations.kt, schemas/2.json | JVM/호스트 SQL/컴파일/실제 Android 구분 | 실제 코드·빌드, JVM189/호스트10+10 PASS; Android NOT RUN | STEP05_REPORT, OCR_IMPLEMENTATION, evidence/step05 | IMPLEMENTED |
| O04 | 축약/소수/퍼센트/시간·단위·추정/불확실 표시 | OCR 최우선 | 5 | ocr/, data/Migrations.kt, schemas/2.json | JVM/호스트 SQL/컴파일/실제 Android 구분 | 실제 코드·빌드, JVM189/호스트10+10 PASS; Android NOT RUN | STEP05_REPORT, OCR_IMPLEMENTATION, evidence/step05 | IMPLEMENTED |
| O05 | 누적/시점/7·28·30일 기간·날짜 무추정 | OCR 최우선 | 5 | ocr/, data/Migrations.kt, schemas/2.json | JVM/호스트 SQL/컴파일/실제 Android 구분 | 실제 코드·빌드, JVM189/호스트10+10 PASS; Android NOT RUN | STEP05_REPORT, OCR_IMPLEMENTATION, evidence/step05 | IMPLEMENTED |
| O06 | 통계 카드·불확실 필드만 확인·수동 보조 | OCR 최우선 | 5 | ocr/, data/Migrations.kt, schemas/2.json | JVM/호스트 SQL/컴파일/실제 Android 구분 | 실제 코드·빌드, JVM189/호스트10+10 PASS; Android NOT RUN | STEP05_REPORT, OCR_IMPLEMENTATION, evidence/step05 | IMPLEMENTED |
| O07 | 원본 hash·측정 key·기존 값 변경 확인·트랜잭션 | OCR 최우선 | 5 | ocr/, data/Migrations.kt, schemas/2.json | JVM/호스트 SQL/컴파일/실제 Android 구분 | 실제 코드·빌드, JVM189/호스트10+10 PASS; Android NOT RUN | STEP05_REPORT, OCR_IMPLEMENTATION, evidence/step05 | IMPLEMENTED |
| O08 | 실제 OCR/MANUAL 출처·정정 구분·선택 이미지 보호 | OCR 최우선 | 5 | ocr/, data/Migrations.kt, schemas/2.json | JVM/호스트 SQL/컴파일/실제 Android 구분 | 실제 코드·빌드, JVM189/호스트10+10 PASS; Android NOT RUN | STEP05_REPORT, OCR_IMPLEMENTATION, evidence/step05 | IMPLEMENTED |
| O09 | 기존6테이블 보존·확장 Entity/schema·명시적 Migration | OCR 최우선 | 5 | ocr/, data/Migrations.kt, schemas/2.json | JVM/호스트 SQL/컴파일/실제 Android 구분 | 실제 코드·빌드, JVM189/호스트10+10 PASS; Android NOT RUN | STEP05_REPORT, OCR_IMPLEMENTATION, evidence/step05 | IMPLEMENTED |
| O10 | 홈/차트 기준·단위·기간 시리즈 분리 | OCR 최우선 | 5 | ocr/, data/Migrations.kt, schemas/2.json | JVM/호스트 SQL/컴파일/실제 Android 구분 | 실제 코드·빌드, JVM189/호스트10+10 PASS; Android NOT RUN | STEP05_REPORT, OCR_IMPLEMENTATION, evidence/step05 | IMPLEMENTED |
| O11 | 파서 JVM과 실제 엔진 정확도 증거 분리 | OCR 최우선 | 5 | ocr/, data/Migrations.kt, schemas/2.json | JVM/호스트 SQL/컴파일/실제 Android 구분 | 실제 코드·빌드, JVM189/호스트10+10 PASS; Android NOT RUN | STEP05_REPORT, OCR_IMPLEMENTATION, evidence/step05 | VERIFIED |
| O12 | 실제 한국어/영어 통계 캡처 엔진·migration 실행 | OCR 최우선 | 5 | ocr/, data/Migrations.kt, schemas/2.json | JVM/호스트 SQL/컴파일/실제 Android 구분 | 실제 통계 캡처0/엔진0/Android migration0 | STEP05_REPORT, OCR_IMPLEMENTATION, evidence/step05 | NOT RUN |

## STEP04 추가 추적 — 2026-12-17

| ID | 요구사항 | 구현/증거 | 상태 |
|---|---|---|---|
| E04-U01~08 | 사용자 보고 UI8항목 수정 | STEP04_CODE_AUDIT.md U표, XML/Kotlin 실제 변경 | IMPLEMENTED |
| E04-A01~09 | 감사 잠재 결함 안정성 보강 | revision/상태/파일/알림/lifecycle 방어 | IMPLEMENTED |
| E04-JVM | 기존114+신규15 회귀 | JUnit XML129개, 실패0 | VERIFIED (JVM 범위) |
| E04-DDL | Room v1 호스트 DDL | SQLite10개, schema 바이트 동일 | VERIFIED (호스트 한정) |
| E04-BUILD | 앱/Lint/계측APK | 네 Gradle 태스크 성공, Lint0/0, 계측43개 컴파일 | VERIFIED (빌드 한정) |
| E04-DEVICE | 실제 Room/UI/OS/설치·알림·재생 | DEVICE_QA_STEP04.md | NOT RUN |
| E04-SIGN | 새 검토용 별도 패키지/키 | STEP04_SIGNING_POLICY.md, 서명/Manifest 실측 | VERIFIED (정적 서명) |
| E04-GIT | 로컬 변경 및 커밋 | feature/step04-fixes,3800207 보존 | IMPLEMENTED (원격 미반영) |
| E05-OCR | OCR 우선순위/실제 구현 | 기존 OCR_STEP05_PRIORITY.md 보존 | NOT STARTED (구현) |

교수님 과제 Native/6화면/Navigation/RecyclerView/Room6테이블/프롬프트·실제 오류 기록 대응은 유지한다.
실기기 시연·최종 PDF·미제공 중간 기획안 대조는 이번 단계에서 충족 완료로 바꾸지 않는다.

## STEP05 현재 완료/검증 경계

위 이전 단계 집계는 작성 당시 이력이다. O01~O12를 현재 STEP05 근거로 갱신했다.
OCR 구현10개 IMPLEMENTED, 증거 구분 O11 VERIFIED(기록/JVM 범위), 실제 엔진·캡처·Android Migration O12 NOT RUN.
신규 parser/숫자16·통계25·의미/집계12·충돌7=60 + 기존129 =189 JVM 실행 PASS.
호스트 v1DDL10 + 실제 Migration SQL10 PASS. Android61개 컴파일만 성공/실제0.
Room은 기존6+OCR2의 v2이며 v1 export/기존 행 보존. 서명/패키지·APK 정적 검증과 실제 업데이트 설치를 구분한다.
실기기/UI/실제 입력 캡처 정확도/미제공 중간 기획안 비교/최종 제출은 완료로 표시하지 않는다.

## STEP06 로컬 검증 추적 — 2026-12-17 (진행 중)

| ID | 요구사항 | 검증 결과 | 상태 |
|---|---|---|---|
| S06-ENV | Windows/JDK17/SDK35/BuildTools35/ADB/Git/Gradle8.11.1 재사용 | 실제 설치/버전 확인; ADB daemon 동작 | VERIFIED (환경 한정) |
| S06-GIT | 최신 main 기반 전용 로컬 브랜치 | 원격 HEAD/요청 SHA 일치, feature/step06-final-qa 생성 | VERIFIED (로컬만) |
| S06-ICON | 사용자 제공 이미지/Adaptive/Density/Splash | 원본 보존, density 리소스·splash 연결, S25+ One UI 앱 서랍에서 마스크 내 주요 심벌 잘림 없음 확인 | VERIFIED (앱 서랍 외형; 홈/스플래시 조합은 NOT RUN) |
| S06-BUILD | assembleDebug 및 QA 변형 | `.review.step06` / code4 / 0.5.0-step06-qa, SHA-256 `458ECAD494BCE7795B7A5B357C8AF5E22F76F7F9EA896DF13D29434D83852B95`, 기기 설치·실행 PASS | VERIFIED (빌드/실기기 런치; STEP06 별도 Debug 서명) |
| S06-JVM | 기존 회귀 유지 | 실제190, 실패0/오류0/skip0; 기존189+회귀1 | VERIFIED (JVM 한정) |
| S06-LINT | lintDebug | 35 errors/0 warnings: AndroidGradlePluginVersion2, GradleDependency32, MonochromeLauncherIcon1 | BLOCKED (FAIL; 고정 Wrapper/API·원본 아이콘 제약) |
| S06-ANDROIDTEST | 계측 APK/61개 실기기 실행 | Galaxy S25+ Android17에서 실제61, 실패0/오류0/skip0 | VERIFIED (기기 계측 범위) |
| S06-DEVICE | 설치·데이터·UI·미디어·예약·충돌/ANR | 별도 QA APK 설치·실행 PASS; 기존 `.review` 보존. 통합 UI/Room Migration 계측 PASS. 전체 기능·ANR/One UI 외형은 미완료 | IN PROGRESS; 전항목 미완료 |
| S06-OCR | 실제 캡처·오프라인 OCR·Migration·정확도 | YouTube 화면 PNG 1장 공유 Intent 및 기기 내 bundled ML Kit 후보4개. 일부 수치 화면 대조, 잘못된 수치 연결 수정 후 재처리. 인터넷 차단 상태, 실제 저장/중복·회전/크롭/복수/Instagram/Naver NOT RUN | IN PROGRESS |
| S06-SIGN | 기존 검토 서명키 안전 복원 | CREATORFLOW_REVIEW_KEYSTORE/비밀번호 환경변수 없음, 저장소 내 keystore 없음; 배포 APK 인증서는 확인. `.review.step06` 별도 디버그 서명으로 격리 | BLOCKED (개인키 복원) |
| S06-SUBMIT | 실물 제출 자료/시연 및 제공 원문 대조 | 기기검증/원문 자료 미확보 | NOT RUN |

## STEP06-B — 성장 인사이트 V2 (2026-12-18)

| ID | 요구사항 | 검증 결과 | 상태 |
|---|---|---|---|
| S06B-CHANNEL | 채널 구분색/독립 지표 | YouTube·Instagram·Blog signature color, channel metrics 분리 | VERIFIED |
| S06B-COMPARE | 실제 조회수 멀티채널 비교/범례/선택 날짜/합계 | 동일 x·y 축, 범례 토글, 동일 날짜 세 채널 수치가 모두 있는 경우에만 합계 | VERIFIED |
| S06B-FILTER | 채널·7/30/90/사용자 기간·actual/rate | V2 unit 및 S25+ UI 필터 테스트 PASS | VERIFIED |
| S06B-SEMANTICS | 누적/기간/지표 기준 보존, 빈 날짜 0 금지, 성장 기준 명시 | 계산 테스트 및 Room revision 계측 PASS; schema 변경 없음 | VERIFIED |
| S06B-OCR | OCR 주요 버튼·기록 이력·수정 액션 | UI 유지, source/basis 보존 수정 로직 구현; 실제 캡처 분석/저장은 이번 V2 검증에서 NOT RUN | IMPLEMENTED / NOT RUN |
| S06B-DEVICE | S25+ UI 계측 | 64 tests PASS, 실패0/오류0/skip0 | VERIFIED (계측 범위; 전체 UX/ANR는 NOT RUN) |
| S06B-LINT | lintDebug | 34 errors/0 warnings: AGP/라이브러리 최신화 권고만 잔존 | BLOCKED (Lint advisory) |

상세: STEP06B_GROWTH_DASHBOARD_REPORT.md. 외부 플랫폼 API/자동 수집/자동 게시는 향후 범위로 유지.

## STEP06-C PostCabinet 브랜드

| ID | 요구사항 | 검증 결과 | 상태 |
|---|---|---|---|
| S06C-NAME | 런처명·워드마크·앱 정보 PostCabinet(포스트캐비닛) | 리소스 및 Debug 표시명 변경, Galaxy S25+ 설정 화면에서 워드마크 확인 | VERIFIED (설정 화면) |
| S06C-ICON | 제공 시안 기반 launcher/adaptive/monochrome/splash 아이콘 및 팔레트 | 원본 보존, mdpi~xxxhdpi 리소스, aapt2 compile PASS | IMPLEMENTED / VERIFIED (정적) |
| S06C-MASK | Android 마스크 및 축소 가독성 | 안전 원/축소 크기 정적 검토 및 Galaxy S25+ 앱 서랍에서 PostCabinet 아이콘 표시 확인. 정지 스플래시 캡처는 미확보 | VERIFIED (런처 아이콘) / NOT RUN (스플래시 캡처) |
| S06C-IDENTITY | 저장소·패키지·DB·사용자 데이터 유지 | Manifest applicationId, Room 구성 및 스키마 변경 없음 | VERIFIED (diff) |
| S06C-BUILD | APK/JVM 재검증 | 격리 Gradle 홈에서 `assembleDebug`, `assembleStep06`, JVM201 및 계측APK 컴파일 PASS; 최종 STEP06 APK SHA `797C9D6B994C65E8E21F1FB5C777C7B596B6840F00BDFAB451E71BC64E8495DC` | VERIFIED (빌드/단위 범위) |

상세: STEP06C_POSTCABINET_BRAND_REPORT.md.

## STEP06-C 전체 UI/UX 리디자인 승인 후

| ID | 요구사항 | 검증 결과 | 상태 |
|---|---|---|---|
| S06C-REDESIGN | 홈·보관함·등록/수정·상세·성장·설정 디자인 통일 | 공통 팔레트/브랜드 헤더/5액션 하단 메뉴 반영; Galaxy S25+ 실제 AFTER 화면 6개 캡처 및 BEFORE 6개와 파일별 대조 가능 | VERIFIED (시각 캡처 범위; 전체 수동 E2E와 앱 아이콘·스플래시 별도) |
| S06C-LIBRARY | 보관함 복합 필터와 실제 발행일 기록 조회 | `publishedAt` 기준 완료/7·30·90일/사용자 지정, `targetDate`와 분리 구현; 계산 단위 테스트 통과, UI 동작 전체 수동 검수 미완료 | IMPLEMENTED |
| S06C-BEFORE | 기존 STEP06-B APK 6개 BEFORE 화면 캡처 | S25+에서 6개 화면과 빈 홈 실제 캡처 완료 | VERIFIED |
| S06C-AFTER | 동일 데이터·상태 6개 AFTER + 기능 과정 증빙 | 같은 QA 샘플 구성에서 `AFTER/01_home_final.png`~`06_settings_final.png` 확보; BEFORE와 중간 캡처 보존. 실제 기능별 흐름 증빙은 별도 확인 필요 | VERIFIED (화면 세트) / IN PROGRESS (기능 흐름 캡처) |
| S06C-REGRESSION | JVM / Android 계측 회귀 | 현재 201 JVM PASS, S25+ Android17 계측64 PASS; STEP06-B 기준199/64는 이력으로 보존 | VERIFIED (회귀 범위) |
| S06C-LINT | 잔여 advisory의 도구 호환성 검토 | AGP 9.5.3은 Gradle 9.6 필요, 현재 Wrapper 8.11.1 고정; Core 1.20.0은 compileSdk 36.1 요구. 무조건 업그레이드하지 않음 | IN PROGRESS |

캡처 상태/이름 계획: `SCREENSHOTS/STEP06/CAPTURE_PLAN.md`.


## STEP06-D 진행 상태

홈 7열/요약 카드/타임라인: IMPLEMENTED, 실기기 시각 검수 NOT RUN. 등록·상세·성장·설정 밀도 보정: IMPLEMENTED. 기존 Room/OCR/성과 계산 보존. 갤러리/리스트 전환 NOT STARTED.


### STEP06-D 최종 재검증 — 2026-12-18

최종 STEP06-D: assembleDebug/assembleStep06/assembleStep06AndroidTest PASS, JVM 201 PASS, Galaxy S25+ 계측 64 PASS (failure/error/skip 0). Lint FAIL 34 errors/0 warnings는 기존 버전 권고 32+2이며 신규 UI Lint 18건은 수정했다. QA APK SHA-256 31F62CB72D8410B7931B3D0A0C17F719C5F5C03482767EDB1A58A21A8C2AA68F. 실기기 정상 실행과 기존 QA 3개 유지, 오늘 일정 저장 후 홈 갱신·7열을 확인했다. 기본 앱/기존 검토 앱/QA 패키지 모두 존재. 수정 상세·캡처·제한은 STEP06D_DESIGN_CORRECTION_REPORT.md 참조. 원격 Push/Merge 없음.

## STEP06-F 요구사항 추적 추가

| 요구사항 | 상태 | 근거/제한 |
|---|---|---|
| V3 Studio 화면 및 브랜드 리소스 | IMPLEMENTED / VERIFIED (화면 캡처 범위) | Galaxy S25+ BEFORE/AFTER 홈 및 주요 AFTER 화면 |
| 홈 7열·타임라인, 보관함 목록/갤러리·보기 유지 | VERIFIED (수동 UI) | 최종 화면 캡처 및 탭 이동 후 상태 확인 |
| 실제 `publishedAt` 기준 그룹 | VERIFIED (QA 데이터 한정) | 앱에서 발행 완료 처리한 `[샘플]` 블로그 레코드가 날짜 그룹에 표시됨 |
| 체크리스트 진행률 정확성 | VERIFIED (QA 표본 한정) | 0/4 완료 → 0% 화면 일치 |
| 성장 필터/실제 데이터 원칙 | VERIFIED (필터/빈 상태 범위) | 기간 가로 스크롤, 빈 데이터; 실성과 비교 시연은 데이터 없어 NOT RUN |
| Build/JVM/계측 | PASS | assembleDebug/assembleStep06/assembleStep06AndroidTest, JVM202, 실기기64 |
| Lint 0 errors/warnings | BLOCKED | lintDebug 34 버전 업데이트 권고 errors / 0 warnings |
| 미디어·수신 알림 | NOT RUN | 실제 미디어 미제공, Android 알림 차단 |
| 캡션 복사·Android 공유 시트 | VERIFIED (진입 범위) | QA 캡션 복사 완료 토스트와 시스템 공유 시트 호출. 외부 게시 전송은 하지 않음 |
| 실계정 OCR 저장/중복/차트 갱신 | NOT RUN | YouTube/Instagram/Naver 실제 캡처 사용 불가 |
| 사용자 데이터·기본 앱·`.review` 보존 | VERIFIED (변경 없음/QA 격리) | 별도 `.review.step06` 패키지 사용, DB 스키마 변경 없음 |

# 요구사항 추적

상태 NOT STARTED / IN PROGRESS / IMPLEMENTED / VERIFIED / BLOCKED.
IMPLEMENTED는 실제 화면 실행 PASS를 뜻하지 않는다. VERIFIED는 해당 검증 범위와 증거가 있는 경우에만 사용한다.
15개 핵심 기능 F01~F15는 3단계 구현 대상이며 현재 모두 미구현이다.
본 표는 교수님 요구사항 A01~A15, 기능 F01~F15, 공통 및 초기화 요구사항 P01~P31을 등록한다.
세부 원문은 prompts/COMMON_GUIDELINES.md와 prompts/STEP01.md에 보존한다.

| ID | 요구사항 | 대응 기능/문서 | 단계 | 관련 소스 | 검증 방법 | 실제 검증 결과 | 증빙 | 상태 |
|---|---|---|---|---|---|---|---|---|
| A01 | Kotlin Android 네이티브 앱 | 앱 | 1 | app/build.gradle.kts | assembleDebug | Kotlin Android 앱 빌드·APK 메타데이터 확인 | evidence/step01/assembleDebug.log | VERIFIED |
| A02 | 주요 기능 4개 이상 | 15개 핵심 기능 | 3 | 예정 | 실제 시나리오 | 미실행 | — | NOT STARTED |
| A03 | Fragment 4개 이상 | 5개 Fragment | 1~2 | app/src/main/java/com/jimin/creatorflow/ui | 계측 이동 테스트 | Fragment 5개 컴파일·정적 계약 검사 PASS, 기기 이동 NOT RUN | NavigationContractTest XML | IMPLEMENTED |
| A04 | Navigation Component | 5개 목적지·하단 메뉴 | 1 | app/src/main/res/navigation/main_navigation.xml | 단위·계측 테스트 | XML 계약·메뉴 정책 9개 PASS, 기기 이동 NOT RUN | TEST_REPORT.md | IMPLEMENTED |
| A05 | RecyclerView와 Adapter | 콘텐츠 목록 | 2~3 | ui/adapter 예정 | 목록 표시·변경 검증 | 미실행 | — | NOT STARTED |
| A06 | Room SQLite 실제 사용 | 로컬 영속성 | 3 | data/db 예정 | 기기 DB 테스트·재시작 | 미실행 | — | NOT STARTED |
| A07 | Entity·DAO·AppDatabase | 3개 데이터 테이블 | 3 | data 예정 | Room schema·CRUD 테스트 | 미실행 | — | NOT STARTED |
| A08 | 테이블·컬럼·타입·PK·FK 명시 | DB 설계 문서 | 1 | docs/DATABASE_DESIGN.md | 설계 검토 | 3개 테이블 전체 컬럼·PK·FK 문서 검토 완료, DB 구현은 별도 | DATABASE_DESIGN.md | VERIFIED |
| A09 | Git/GitHub 버전 관리 | 기존 저장소 | 1~6 | AGENTS.md | 승인 후 실제 commit·remote refs 확인 | 초기 main·commit·Push 승인 수신, 사전 검사 완료, 원격 결과는 실행 후 확인 | Git 상태 | IN PROGRESS |
| A10 | 중간 기획안과 결과 연계 | 비교 문서 | 6 | docs/PLAN_COMPARISON.md | 실제 기획안 대응 | 기획안 미제공 | — | BLOCKED |
| A11 | 설치와 실행 방법 | README | 1~6 | README.md | Windows·기기 실행 | 기반 작성, 이후 단계·검증 필요 | 관련 문서 | IN PROGRESS |
| A12 | 실제 AI 프롬프트 기록 | 6단계 프롬프트 | 1~6 | docs/PROMPT_HISTORY.md | 실제 원문과 대조 | 공통/1단계 원문 보존, 이후 5단계 미수신 | PROMPT_HISTORY.md | IN PROGRESS |
| A13 | 실제 오류 해결 기록 | 오류 기록 | 1~6 | docs/ERROR_LOG.md | 실제 로그·재검증 | 1단계 실제 오류 2건·도구 경고 1건 기록, 이후 계속 갱신 | ERROR_LOG.md | IN PROGRESS |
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
| P05 | 홈·보관함·등록/수정·상세·설정 | 5개 화면 상세 UI | 2 | ui/, layout/ | 실제 화면 크기·상태 검증 | 미실행 | — | NOT STARTED |
| P06 | MVVM·Repository 패키지 설계 | 설계 및 실제 데이터 흐름 | 1~3 | docs/ARCHITECTURE.md | ViewModel·Repository 연결 | 기반 작성, 이후 단계·검증 필요 | 관련 문서 | IN PROGRESS |
| P07 | 상단·하단 메뉴·뒤로 가기 | Navigation shell | 1 | MainActivity.kt, NavigationSmokeTest.kt | 계측 테스트 | 코드·정적 계약 PASS, 기기 뒤로 가기 NOT RUN | NavigationSmokeTest.kt | IMPLEMENTED |
| P08 | Edge-to-Edge·Insets·IME | 시스템 영역 대응 | 1~2 | MainActivity.kt | 제스처·3버튼·키보드 기기 테스트 | 소스/문서 작성, 최종 검사 결과는 TEST_REPORT 참조 | TEST_REPORT.md | IMPLEMENTED |
| P09 | 브랜드 토큰·타이포그래피 | 리소스 체계 | 1 | values/colors.xml, dimens.xml, styles.xml | XML 컴파일·실제 가독성 | 소스/문서 작성, 최종 검사 결과는 TEST_REPORT 참조 | TEST_REPORT.md | IMPLEMENTED |
| P10 | Adaptive·일반·모노크롬 앱 아이콘 | 런처 아이콘 | 1 | mipmap-anydpi*, drawable/ | 리소스 컴파일·런처 마스크 | 일반/원형 Adaptive·monochrome·브랜드 SVG 제공, 런처 실행 NOT RUN | res/mipmap-anydpi/, branding/ | IMPLEMENTED |
| P11 | 24dp 일관된 Vector·색상 selector | UI 아이콘 | 1 | drawable/, color/ | 리소스 컴파일 | 필요한 24dp Vector·selector AAPT 및 Lint PASS | evidence/step01/lintDebug.log | VERIFIED |
| P12 | 48dp·글자 크기·접근성·대비 | 접근성 | 2~6 | layout/, values/ | Lint·TalkBack·큰 글씨 | 기반 작성, 이후 단계·검증 필요 | 관련 문서 | IN PROGRESS |
| P13 | Loading·Empty·Error·Success | 화면 상태 | 2~3 | ui 예정 | 각 상태 표시·복구 | 미실행 | — | NOT STARTED |
| P14 | 3개 테이블·FK·인덱스·CASCADE | DB | 3 | docs/DATABASE_DESIGN.md | Room·DB 테스트 | 미실행 | — | NOT STARTED |
| P15 | 콘텐츠·체크리스트 트랜잭션 | 원자성 | 3 | data/repository 예정 | 실패 롤백 테스트 | 미실행 | — | NOT STARTED |
| P16 | Singleton·메인 스레드 쿼리 금지 | DB 스레드 안전 | 3 | data/db 예정 | 코드·기기 검증 | 미실행 | — | NOT STARTED |
| P17 | StateFlow·repeatOnLifecycle | UI 상태 수집 | 3 | ViewModel 예정 | 수명주기·회전 검증 | 미실행 | — | NOT STARTED |
| P18 | Fragment ViewBinding 해제 | 뷰 수명주기 | 1~3 | ui/common/DevelopmentFragment.kt | 소스·회전·반복 이동 | 소스/문서 작성, 최종 검사 결과는 TEST_REPORT 참조 | TEST_REPORT.md | IMPLEMENTED |
| P19 | 중복 저장·입력 검증 | 저장 안전성 | 3 | ui/add·repository 예정 | 연타·잘못된 입력 테스트 | 미실행 | — | NOT STARTED |
| P20 | 샘플/사용자 구분·안전 삭제 | 사용자 데이터 보호 | 3 | docs/DATABASE_DESIGN.md | 샘플 삭제·편집 데이터 보존 | 미실행 | — | NOT STARTED |
| P21 | 무분별한 destructive migration 금지 | 데이터 보존 | 3~6 | data/db 예정 | migration 테스트 | 미실행 | — | NOT STARTED |
| P22 | 완전 오프라인·권한 최소화 | 외부 서비스 없음 | 1~3 | AndroidManifest.xml | APK 권한·기능 오프라인 | 기반 작성, 이후 단계·검증 필요 | 관련 문서 | IN PROGRESS |
| P23 | Windows Android Studio 재빌드 | 이식성 | 1~6 | README.md | Windows 실제 빌드 | 기반 작성, 이후 단계·검증 필요 | 관련 문서 | IN PROGRESS |
| P24 | Debug APK·테스트 APK 생성 | 설치 산출물 | 1 | app/build/outputs/apk | APK 메타데이터·서명 | 앱 및 테스트 APK 생성, 패키지·SDK·서명 확인, 설치 NOT RUN | evidence/step01/apk-final-metadata.log | VERIFIED |
| P25 | 4개 Gradle 검사·실제 테스트 수 | 테스트 증거 | 1~6 | docs/TEST_REPORT.md | 명령 종료·XML 결과 | 네 명령 PASS, 단위 9개 통과, 기기 테스트 별도 미실행 | TEST_REPORT.md | VERIFIED |
| P26 | 기기 테스트의 실제 실행 구분 | 실행 증거 | 1~6 | NavigationSmokeTest.kt | connectedDebugAndroidTest | 연결 기기·에뮬레이터 없음 | — | BLOCKED |
| P27 | Git ignore·개인정보/비밀 보호 | 공개 저장소 보호 | 1~6 | .gitignore, docs/private | ignore·원문 비식별 검토 | ignore 및 개인정보 원문 제외·공개 사본 비식별 확인 | TEST_REPORT.md | VERIFIED |
| P28 | main·원격 반영·Push·PR 승인 | Git 보호 | 1~6 | AGENTS.md | 사용자 승인·Git 상태 | 최초 main·commit·Push 승인 수신, PR·Merge는 별도 승인 필요 | prompts/STEP01_GIT_APPROVAL.md | IN PROGRESS |
| P29 | 진실한 6단계 기록·12항목 보고 | 개발 기록 | 1~6 | docs/ | 실제 작업·증거 대조 | 기반 작성, 이후 단계·검증 필요 | 관련 문서 | IN PROGRESS |
| P30 | 최종 ZIP·5개 제출 항목 | 제출 패키징 | 6 | docs/FINAL_REPORT.md | PDF·MP4·소스·ZIP 검사 | 미실행 | — | NOT STARTED |
| P31 | 2단계·3단계 임의 진행 금지 | 범위 관리 | 1~6 | AGENTS.md | 승인 범위와 실제 diff | 1단계 범위만 구현, DB 클래스 및 상세 제품 화면 없음 | AGENTS.md, PROJECT_TREE.md | VERIFIED |

등록 요구사항 61개. 현재 상태 BLOCKED 3개, IMPLEMENTED 8개, IN PROGRESS 10개, NOT STARTED 30개, VERIFIED 10개.
15개 기능 구현 완료 0개. 설계·컴파일 VERIFIED는 제품 동작 완료를 의미하지 않는다.

# CreatorFlow — STEP 01. 초기 개발 및 과제 요구사항 관리

공통 개발 지침에 대한 검토 결과를 확인했다.

지금부터 1단계 초기 개발을 승인한다. 추가적인 계획 설명에 그치지 말고 실제 프로젝트 파일 생성, 구현, 빌드 및 검증까지 진행한다.

기존 공통 개발 지침은 모두 유지한다.

## 1. 교수님 과제 필수 요구사항

이번 프로젝트는 대학교 학기말 AI 활용 안드로이드 네이티브 앱 개발 과제다.

다음 조건을 프로젝트 전체 개발 과정에서 반드시 충족하도록 관리한다.

- Kotlin 기반 Android 네이티브 앱
- 주요 기능 4개 이상
- Fragment 화면 4개 이상
- Navigation Component를 활용한 화면 이동
- RecyclerView 및 Adapter 활용
- Room SQLite 데이터베이스 실제 사용
- Entity, DAO, AppDatabase 구현
- DB 테이블명, 컬럼명, 자료형, PK 및 FK 명시
- Git/GitHub 버전 관리
- 중간고사 프로젝트 기획안과 최종 결과물의 연계성
- 프로젝트 설치 및 실행 방법 작성
- 실제 사용한 AI 개발 프롬프트 기록
- 실제 오류 및 문제 해결 과정 기록
- 실제 앱 실행 화면 및 시연 영상
- 최종 개발 결과보고서 작성

CreatorFlow는 최소 요구사항을 초과하여 5개 주요 Fragment, 3개 연관 Room 테이블, 15개 핵심 기능 구현을 목표로 한다.

단, 기능 개수뿐만 아니라 실제 동작 여부와 개발 과정의 신뢰성을 중요하게 평가하므로 가짜 데이터 연동, 미구현 기능의 완료 처리, 허위 테스트 결과를 금지한다.

## 2. 교수님 최종 제출 규격

최종 제출 자료는 다음 구조로 준비한다.

[학번·이름 비공개].zip

- 01_중간고사_프로젝트기획안.pdf
- 02_프로젝트_소스코드/
- 03_프로젝트_실행시연영상.mp4
- 04_실제사용_개발프롬프트.pdf
- 05_최종개발결과보고서.pdf

02_프로젝트_소스코드 폴더에는 Android Studio에서 다시 빌드하고 실행할 수 있는 전체 프로젝트와 README.md가 반드시 포함되어야 한다.

03번 시연 영상은 실제 앱에서 주요 기능을 실행하는 과정을 녹화한 3~5분 내외의 MP4 파일이다.

04번 실제 사용 프롬프트 문서는 다음 6단계로 구분한다.

1. 초기 개발
2. 화면 구현
3. 기능 구현
4. 오류 해결
5. 기능 개선
6. 최종 검증

각 주요 프롬프트에는 반드시 다음 4개 항목을 기록한다.

- 실제 입력한 프롬프트 원문
- 해당 프롬프트를 작성한 목적
- AI가 생성하거나 수정한 결과
- 추가 수정 요청 및 문제 해결 과정

05번 최종 개발 결과보고서에는 다음 내용을 포함한다.

- 프로젝트명 및 학번·이름
- 개발 목적 및 주요 기능
- 사용한 AI 도구 및 개발 기술
- 중간고사 기획안 대비 최종 구현 내용
- 주요 실행 화면 캡처
- 개발 과정에서 발생한 문제와 해결 방법
- 구현하지 못한 기능 및 향후 개선 방향
- 바이브코딩을 활용한 개발 과정에서 배운 점 및 소감

중간고사에 실제 제출한 기획안은 추후 제공할 예정이다. 제공받기 전까지 임의로 작성하거나 교수님의 예시 자료로 대체하지 않는다.

실기기 화면, 시연 영상 및 학생 개인 소감은 실제 확보한 자료를 사용한다.

학생 이름과 학번 등 제출용 개인정보는 공개 GitHub 저장소에 불필요하게 노출하지 않는다.

이번 1단계에서는 최종 제출 문서를 완성하는 것이 아니라 개발 과정 기록 및 요구사항 관리 기반을 마련한다.

## 3. 프로젝트 및 개발 환경 초기화

- 프로젝트명: CreatorFlow
- 서비스명: SNS 릴스·쇼츠·블로그 콘텐츠 플래너
- 저장소: https://github.com/jimnnieo-svg/creatorflow-android
- 기본 브랜치: main
- 패키지명: com.jimin.creatorflow
- 개발 언어: Kotlin
- JDK: 17
- Gradle: 8.11.1
- minSdk: 26
- compileSdk: 35
- targetSdk: 35
- UI: XML Layout + ViewBinding + Material 3
- 아키텍처: MVVM + Repository
- 데이터베이스: Room SQLite
- 화면 이동: Navigation Component
- 비동기 처리: Coroutines + Flow
- 빌드 설정: Kotlin DSL

기존에 구축한 클라우드 개발 환경을 재사용한다.

환경 활성화 명령:

`source /workspace/.creatorflow/activate.sh`

작업 시작 시 다음 사항을 확인한다.

- 현재 작업 디렉터리
- Git 저장소 및 원격 저장소 주소
- 현재 브랜치와 커밋 상태
- JDK 및 Android SDK 설치 상태
- Gradle 실행 상태
- 필요한 의존성 다운로드 가능 여부

AGP 8.9.2와 Kotlin 2.1.21은 초기 후보로 검토하되, 반드시 실제 호환성과 빌드 결과를 기반으로 최종 버전을 확정한다.

KSP는 선택한 Kotlin 버전과 호환되는 버전을 사용한다.

compileSdk 35와 호환되지 않는 라이브러리를 무조건 최신 버전이라는 이유로 선택하지 않는다.

프로젝트에는 클라우드 전용 절대 경로를 하드코딩하지 않는다.

Windows Android Studio에서도 정상적으로 프로젝트를 열고 빌드할 수 있도록 구성한다.

## 4. 프로젝트 기본 파일 생성

다음 파일을 포함하여 실제 Android 프로젝트를 생성한다.

- settings.gradle.kts
- build.gradle.kts
- gradle.properties
- gradle/libs.versions.toml
- Gradle Wrapper 전체 파일
- gradlew
- gradlew.bat
- app/build.gradle.kts
- app/src/main/AndroidManifest.xml
- app/src/main/java/
- app/src/main/res/
- app/src/test/
- app/src/androidTest/
- .gitignore
- README.md
- AGENTS.md

AGENTS.md에는 앞으로의 Codex 작업에서도 유지되어야 하는 기술 스택, 개발 원칙, 테스트 기준, 단계별 작업 범위 및 GitHub 관리 규칙을 기록한다.

공통 지침과 과제 요구사항을 이후 새 작업 세션에서도 확인할 수 있도록 한다.

Gradle Wrapper JAR 및 재현 가능한 빌드에 필요한 파일을 누락하지 않는다.

## 5. 의존성 구성

다음 기술을 사용한다.

- AndroidX Core KTX
- AppCompat
- Material Components
- ConstraintLayout
- RecyclerView
- Navigation Fragment KTX
- Navigation UI KTX
- Room Runtime
- Room KTX
- Room Compiler / KSP
- Lifecycle ViewModel KTX
- Lifecycle Runtime KTX
- Kotlin Coroutines
- JUnit
- AndroidX Test

의존성은 Version Catalog를 이용해 관리한다.

불필요한 외부 라이브러리는 추가하지 않는다.

Jetpack Compose, Firebase, 외부 AI API, 백엔드 서버 및 로그인 기능을 임의로 도입하지 않는다.

## 6. 패키지 및 아키텍처 설계

다음 구조를 기반으로 설계한다.

com.jimin.creatorflow

- data/entity
- data/dao
- data/db
- data/repository
- data/model
- ui/home
- ui/list
- ui/add
- ui/detail
- ui/settings
- ui/adapter
- ui/common
- util

데이터 흐름은 다음 구조를 따른다.

Fragment / XML Layout

↕ ViewBinding 및 UI 이벤트

ViewModel / StateFlow

↕ Repository

Room DAO

↕ SQLite Database

아키텍처 설계 문서를 작성하되 실제 기능 구현은 3단계에서 진행한다.

사용하지 않는 빈 클래스나 의미 없는 추상 계층은 만들지 않는다.

## 7. 최종 화면 구조 설계

향후 2단계에서 구현할 5개 주요 Fragment를 기준으로 Navigation 구조를 설계한다.

### HomeFragment

홈 대시보드, 전체 콘텐츠 현황, 발행 일정, 제작 진행률, 새 콘텐츠 등록.

### ContentListFragment

콘텐츠 보관함, RecyclerView, 검색 및 채널·상태 복합 필터.

### ContentAddFragment

콘텐츠 신규 등록 및 수정, 채널 선택, 콘텐츠 유형, 제목, 목표 날짜, 캡션, 해시태그.

### ContentDetailFragment

콘텐츠 상세 정보, 제작 체크리스트, 진행률, 발행 상태 변경, 조회수 입력, 수정 및 삭제.

### ChannelSettingsFragment

채널별 성과 통계, 로컬 데이터 저장 안내, 샘플 데이터 관리.

MainActivity에는 NavHostFragment와 BottomNavigationView를 사용한다.

하단 메뉴는 홈, 보관함, 설정으로 구성한다.

등록 및 상세 화면에서는 하단 메뉴를 숨기고 자연스러운 뒤로 가기 흐름을 제공할 수 있도록 설계한다.

1단계에서는 기본 실행 및 화면 이동 구조까지만 구현한다.

임시 화면은 개발용임을 명확히 구분하고 최종 기능이 구현된 것처럼 보고하지 않는다.

## 8. Room 데이터베이스 사전 설계

DB 이름: creatorflow_database

Room 테이블은 다음 3개를 사용한다.

### channels

- id: INTEGER, PK, AutoGenerate
- name: TEXT, NOT NULL
- type: TEXT, UNIQUE, NOT NULL
- colorHex: TEXT, NOT NULL

채널 유형:

- INSTAGRAM
- YOUTUBE
- BLOG

### contents

- id: INTEGER, PK, AutoGenerate
- channelId: INTEGER, FK → channels.id
- contentType: TEXT
- title: TEXT, NOT NULL
- targetDate: TEXT, YYYY-MM-DD
- status: TEXT
- caption: TEXT
- hashtags: TEXT
- views: INTEGER, 기본값 0
- createdAt: INTEGER
- isSample: INTEGER, Boolean

콘텐츠 유형:

- REELS
- SHORTS
- LONG_FORM
- BLOG_POST

콘텐츠 상태:

- PLANNING
- PRODUCING
- PUBLISHED

### checklists

- id: INTEGER, PK, AutoGenerate
- contentId: INTEGER, FK → contents.id
- taskName: TEXT, NOT NULL
- isCompleted: INTEGER, Boolean
- sortOrder: INTEGER

테이블 관계:

- channels 1:N contents
- contents 1:N checklists

콘텐츠 삭제 시 해당 체크리스트도 CASCADE 삭제한다.

외래키 및 인덱스, 트랜잭션, 샘플 데이터 식별, 데이터 보호 방안을 설계 문서에 명시한다.

조회수는 사용자가 직접 입력하는 데이터이며 SNS API에서 자동 수집하지 않는다.

실제 Entity, DAO, Repository 및 DB 기능 구현은 3단계에서 진행한다.

## 9. 브랜드 아이덴티티 및 디자인 시스템

CreatorFlow는 크리에이터의 전문적인 콘텐츠 제작 워크스페이스다.

디자인 키워드:

- Editorial
- Modern
- Minimal
- Professional
- Creator Workspace

실제 앱스토어에 출시할 수 있는 상용 생산성 앱 수준의 디자인을 목표로 한다.

Android 기본 템플릿을 단순히 색상만 변경한 수준의 디자인은 금지한다.

### 컬러 시스템

- Background: #F8FAFC
- Surface: #FFFFFF
- Primary: #4F46E5
- Primary Soft: #EEF2FF
- Text Primary: #0F172A
- Text Secondary: #64748B
- Border: #E2E8F0

### 채널별 시그니처 컬러

Instagram:

- Primary: #E11D48
- Background: #FFF1F2

YouTube:

- Primary: #DC2626
- Background: #FEF2F2

Naver Blog:

- Primary: #16A34A
- Background: #F0FDF4

기획 중, 제작 중, 발행 완료 상태의 컬러는 채널 컬러와 혼동되지 않도록 별도로 정의한다.

상태를 색상만으로 구분하지 않고 텍스트 또는 아이콘을 함께 사용한다.

### 타이포그래피

- 메인 화면 제목: 26~28sp
- 주요 섹션 제목: 18~20sp
- 콘텐츠 카드 제목: 15~16sp
- 일반 본문: 14sp
- 보조 정보: 12~13sp
- 핵심 통계 수치: 28~32sp

한국어 가독성을 우선하고 불필요하게 많은 글꼴을 사용하지 않는다.

### 레이아웃 및 간격

- 4dp 및 8dp 기반 간격 시스템
- 화면 좌우 여백: 20dp
- 카드 내부 여백: 16dp
- 카드 모서리: 12~16dp
- 구분선: 1dp
- 최소 터치 영역: 48dp
- 하단 시스템 네비게이션 영역 고려

모든 화면을 같은 크기의 카드와 둥근 버튼으로 반복 구성하지 않는다.

과도한 그림자, 그라데이션 및 장식적인 요소를 지양한다.

### 디자인 리소스

다음 리소스를 체계적으로 정의한다.

- colors.xml
- dimens.xml
- themes.xml
- styles.xml
- strings.xml
- 필요한 drawable 리소스
- 아이콘 및 상태별 selector

시각적 스타일과 디자인 토큰을 각 화면에서 무분별하게 하드코딩하지 않는다.

## 10. CreatorFlow 앱 아이콘

CreatorFlow만의 독자적인 Adaptive App Icon을 제작한다.

- 콘텐츠 제작 흐름을 상징하는 재생 및 플로우 심볼
- 딥 인디고 기반
- 흰색 또는 밝은 심볼
- 작은 크기에서도 알아볼 수 있는 실루엣
- 복잡한 장식 및 텍스트 금지
- Android 기본 로봇 아이콘 금지
- 런처 마스크에 따른 잘림 방지
- 일반 런처 아이콘 및 Adaptive Icon 구성

하단 메뉴 및 주요 기능에 사용할 Vector Drawable 아이콘을 제작한다.

아이콘 스타일은 24dp 기반의 일관된 선형 스타일로 구성한다.

이모지로 실제 UI 아이콘을 대체하지 않는다.

## 11. 기본 실행 및 화면 안정성

다음 기본 구조를 구현한다.

- MainActivity
- Navigation Graph
- NavHostFragment
- BottomNavigationView
- ViewBinding
- Material 3 Light Theme
- Edge-to-Edge
- WindowInsets
- 상태바 및 시스템 네비게이션 영역 처리
- 기본 뒤로 가기 동작

Fragment ViewBinding은 onDestroyView에서 해제한다.

targetSdk 35 환경에서 화면이 상태바, 시스템 하단 영역 및 키보드에 가려지지 않도록 설계한다.

불필요한 Android 권한을 요청하지 않는다.

외부 네트워크 권한은 실제 필요성이 없다면 추가하지 않는다.

## 12. 개발 과정 및 과제 증빙 관리

docs 폴더를 생성하고 다음 파일을 관리한다.

- DEVELOPMENT_LOG.md
- PROMPT_HISTORY.md
- ERROR_LOG.md
- TEST_REPORT.md
- ARCHITECTURE.md
- DATABASE_DESIGN.md
- REQUIREMENTS_TRACEABILITY.md
- PLAN_COMPARISON.md
- DEMO_SCRIPT.md
- FINAL_REPORT.md
- SCREENSHOTS/

각 파일의 목적에 맞게 실제 확인된 내용과 현재 단계의 기록을 작성한다.

향후 단계에서 작성할 내용은 미작성 또는 예정 상태로 명확히 표시한다.

### REQUIREMENTS_TRACEABILITY.md

교수님 요구사항과 프로젝트 개발 요구사항을 모두 등록하고 다음 항목을 관리한다.

- 요구사항 ID
- 요구사항 내용
- 대응 기능 또는 문서
- 개발 단계
- 관련 소스코드
- 검증 방법
- 실제 검증 결과
- 증빙 자료
- 완료 상태

완료 상태는 NOT STARTED, IN PROGRESS, IMPLEMENTED, VERIFIED, BLOCKED로 구분한다.

실제 검증되지 않은 기능을 VERIFIED로 표시하지 않는다.

### PROMPT_HISTORY.md

실제로 입력한 공통 개발 지침과 이번 1단계 개발 프롬프트를 기록한다.

각 주요 프롬프트의 원문, 작성 목적, 실제 결과, 추가 수정 및 문제 해결 내용을 기록한다.

직접 확인할 수 없는 과거 프롬프트는 추측하여 복원하지 않는다.

### ERROR_LOG.md

실제로 발생한 오류만 기록한다.

- 오류 메시지
- 발생 환경
- 원인
- 해결 방법
- 수정된 파일
- 재검증 결과

오류가 없었다면 해당 단계에서 확인된 오류 없음으로 기록한다.

### SCREENSHOTS/

실제 앱 실행 화면 확보 시 사용한다.

현재 기기 환경이 없다면 가상의 스크린샷을 생성하지 않는다.

## 13. 실제 빌드 및 테스트

프로젝트 생성 후 다음 명령을 실행한다.

`./gradlew assembleDebug`

`./gradlew testDebugUnitTest`

`./gradlew lintDebug`

`./gradlew assembleDebugAndroidTest`

실제 테스트가 존재하는지 확인하고 실행된 테스트 개수를 기록한다.

테스트가 없는 상태에서 Gradle 명령만 성공한 경우 테스트 통과로 보고하지 않는다.

빌드 오류가 발생하면 정확한 원인을 분석하고 직접 수정한 후 재빌드한다.

Debug APK 생성 여부와 파일 경로, 용량, 패키지명, SDK 설정을 확인한다.

기기 연결이 가능한 경우에만 connectedDebugAndroidTest를 실행한다.

현재 클라우드에 에뮬레이터, KVM 및 연결된 실기기가 없다는 제약을 반영한다.

실제 실행하지 못한 검증은 NOT RUN 또는 BLOCKED로 기록한다.

## 14. GitHub 및 보안 관리

GitHub 저장소는 최초 커밋이 없는 빈 저장소이므로 초기 프로젝트 생성 후 원격 반영 계획을 보고한다.

.gitignore에는 다음 항목을 포함한다.

- local.properties
- .gradle/
- 각 모듈의 build/
- 개인 IDE 설정 및 캐시
- 키스토어 및 인증 정보
- 환경변수 파일
- 불필요한 임시 파일
- 제출용 개인정보 포함 문서 및 ZIP

Gradle Wrapper JAR 등 빌드 필수 파일은 제외하지 않는다.

공개 저장소에 개인정보 및 인증 정보를 업로드하지 않는다.

원격 main 브랜치 최초 생성, Push, PR 및 Merge는 내 별도 승인 없이 실행하지 않는다.

현재 작업 결과를 보존하고 변경사항, Git 상태 및 원격 반영 계획을 보고한다.

## 15. 1단계 완료 기준

다음 항목을 모두 확인한다.

- Android 프로젝트 초기 생성
- 호환되는 기술 버전 확정 및 기록
- Gradle Wrapper 정상 구성
- 기본 Activity 및 Navigation 구조
- 브랜드 디자인 시스템
- CreatorFlow 앱 아이콘
- ViewBinding 정상 설정
- MVVM 패키지 및 아키텍처 설계
- 5개 주요 화면 구조 설계
- Room 3개 테이블 및 관계 설계
- 개발 과정 기록 파일 생성
- 교수님 요구사항 추적 문서 생성
- 실제 Gradle 빌드 성공
- Debug APK 생성
- 실행한 테스트 및 Lint 결과 기록
- 보안 및 Git 관리 설정 확인

## 16. 작업 완료 보고

기존 공통 지침에 명시된 12개 항목의 보고 형식을 유지한다.

추가로 다음 사항을 보고한다.

- 최종 확정한 기술 스택 및 버전
- 프로젝트 전체 디렉터리 구조
- 실제 생성한 APK 경로 및 용량
- 교수님 요구사항 등록 및 현재 충족 상태
- 단계별 개발 기록 및 증빙 파일 경로
- 실제 실행한 테스트 개수와 결과
- 해결하지 못한 오류 또는 제한 사항
- GitHub 최초 반영 계획
- 2단계에서 구현할 화면 및 작업 범위

가능한 검증을 모두 수행하고 실제 결과를 근거로 보고한다.

1단계 작업을 지금 시작한다.

2단계 화면 상세 구현 및 3단계 기능 구현은 아직 진행하지 않는다.

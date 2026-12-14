# CreatorFlow

SNS 릴스·쇼츠·블로그 콘텐츠 플래너. Kotlin Android 네이티브 앱.

현재 1단계 초기 개발이다. 5개 화면의 개발용 이동 구조만 제공하며 콘텐츠 저장,
Room DB, 검색, 체크리스트, 통계 기능은 아직 구현하지 않았다.

## 요구 환경과 실행
JDK 17, Android SDK Platform 35, Build Tools 35.0.0, 인터넷을 통한 초기 의존성 다운로드가 필요하다.
Gradle은 설치할 필요 없이 포함된 Wrapper 8.11.1을 사용한다.

Windows에서는 Android Studio에서 이 폴더를 열고 Gradle JDK를 JDK 17로 선택한다.
SDK Manager에서 API 35와 Build Tools 35.0.0을 설치하고 Gradle Sync 후 app을 실행한다.
Android Studio가 local.properties의 sdk.dir를 로컬 SDK 경로로 설정한다.
API 26 이상 실기기의 USB 디버깅을 허용하거나 에뮬레이터를 선택한다.
PowerShell 터미널 빌드는 .\gradlew.bat assembleDebug로 실행한다.

Linux/macOS에서는 JAVA_HOME을 JDK 17, ANDROID_HOME을 SDK 위치로 설정한 뒤 실행한다.

```sh
./gradlew assembleDebug
./gradlew testDebugUnitTest
./gradlew lintDebug
./gradlew assembleDebugAndroidTest
# 기기 연결 시에만 실행
./gradlew connectedDebugAndroidTest
```

Debug APK는 app/build/outputs/apk/debug/app-debug.apk에 생성된다.
SDK 경로·프록시·인증·컴퓨터 절대 경로를 프로젝트에 커밋하지 않는다.
클라우드 도구 활성화 방법은 해당 환경 설정의 시작 지침을 사용한다.
프로젝트 소스에는 클라우드 전용 경로가 필요하지 않다.

## 화면 이동
홈·보관함·설정은 하단 메뉴로 이동한다. 홈의 '등록 화면 구조 확인'과
보관함의 '상세 화면 구조 확인'은 개발용 이동 버튼이다.
등록·상세에서는 하단 메뉴를 숨기며 시스템 뒤로 가기와 툴바 뒤로 가기로 복귀한다.
이 화면들은 가짜 콘텐츠나 통계 데이터를 표시하지 않는다.

## 기술과 기록
AGP 8.9.2 / Kotlin 2.1.21 / KSP 2.1.21-2.0.1. 전체 버전은
gradle/libs.versions.toml과 docs/ARCHITECTURE.md를 참고한다.
DB 설계는 docs/DATABASE_DESIGN.md, 과제 추적은 docs/REQUIREMENTS_TRACEABILITY.md,
실제 검증 결과와 제약은 docs/TEST_REPORT.md에 기록한다.
공통 지침과 단계별 범위는 AGENTS.md를 우선 확인한다.

현재 기기 실행·Windows Android Studio 실행은 검증되지 않았다.
초기 Git 작업 승인은 docs/prompts/STEP01_GIT_APPROVAL.md에 기록했다.
현재 브랜치·커밋·원격 반영은 git status, git log, git ls-remote origin refs/heads/main으로 확인한다.
개인정보 포함 제출 자료와 프롬프트 원문은 docs/private 또는 submission에 별도 보관하며 Git에서 제외한다.

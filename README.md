# CreatorFlow

SNS 릴스·쇼츠·블로그 콘텐츠 플래너. Kotlin Android 네이티브 앱.

현재 STEP 02-R UI 리디자인이다. 크리에이터를 위한 올인원 콘텐츠 발행 워크스페이스를 구성한다.
슬로건은 '콘텐츠를 준비하는 순간부터, 발행하는 순간까지.'다.
홈·보관함·성장·설정4개 탭과 등록/수정·상세의6개 화면이 있다.
작은 미리보기 표시와 예시 라벨을 유지하며 변경은 메모리 안에만 존재한다.
실제 Room·파일 저장·영상 재생·SNS 공유·예약 알림·OCR은 아직 구현하지 않았다.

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

## 화면과 미리보기
홈 히어로와 성장 화면은 같은 예시 누적 지표를 사용한다.
월~일 캘린더의 날짜를 누르거나 채널 미니 카드에서 해당 채널 보관함으로 이동할 수 있다.
보관함은 제목·캡션·설명·태그와 채널/상태를 함께 검색한다.
등록에서는 영상/사진/썸네일 예시, 순서/제거/교체, 발행 날짜/시간과 복수 알림을 구성한다.
상세의 플레이어·복사·발행 버튼은 명시적 UI 안내이며 실제 파일 접근/공유/예약을 실행하지 않는다.
직접 게시 완료 확인·URL·조회수도 메모리 미리보기 반영이다.
성장은 채널·지표·7/30일 필터와 면적 차트·기록 없음 상태를 제공한다.
설정은 실제 계정 연동을 주장하지 않고 기본 알림 미리보기, 안전한 샘플 초기화,
구현 예정 관리 항목과 개발용 상태 도구를 제공한다.
편집한 미리보기는 샘플 초기화에서 보존하지만 프로세스 종료 시 모두 초기화된다.
설계/제약은 docs/SCREEN_DESIGN.md와 docs/STEP02_REDESIGN_REPORT.md를 참고한다.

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

## STEP 02-R 실기기 QA

현재 클라우드 ADB에 연결된 기기는 없다. 설치/업데이트·실행·화면·계측 QA는 NOT RUN이다.
[항목별 결과와 로컬 Windows ADB 연결 방법](docs/DEVICE_QA_STEP02R.md)을 참고한다.
승인된 별도 STEP02-R APK와 이전 STEP02 보존 링크·해시·검증 결과는 [기존 PR #1](https://github.com/jimnnieo-svg/creatorflow-android/pull/1)에서 확인한다.
STEP02-R 원본 소스 커밋은 1e8fb0cba2afd5cfdcb90cda66c61074dc87e4a7이다.
후속 커밋은 승인/QA/배포 문서만 갱신한다. main Merge와 STEP03는 진행하지 않는다.

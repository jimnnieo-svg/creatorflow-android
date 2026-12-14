# 1단계 실제 검증 결과

기록 시각 2026-12-14T23:59:41+09:00. 명령 작업 디렉터리는 프로젝트 루트.
JDK 17 및 SDK 35 환경을 활성화하고 포함된 Gradle Wrapper로 실행했다.
현재 소스는 커밋 전이므로 커밋 SHA가 없다. APK SHA-256과 원본 로그로 산출물을 식별한다.
Gradle 태스크 SKIPPED·NO-SOURCE는 테스트 성공으로 집계하지 않았다.

| 명령 | 최종 종료 코드 | 결과 | 실제 검증 범위 |
|---|---|---|---|
| ./gradlew assembleDebug | 0 | PASS | Debug 앱 APK 컴파일·패키징 |
| ./gradlew testDebugUnitTest | 0 | PASS | JUnit 9개, 실패 0, 오류 0, skipped 0 |
| ./gradlew lintDebug | 0 | PASS | 0 errors, 0 warnings, No issues found |
| ./gradlew assembleDebugAndroidTest | 0 | PASS | 계측 테스트 APK 생성, 실행을 뜻하지 않음 |
| ./gradlew connectedDebugAndroidTest | — | NOT RUN / BLOCKED | 에뮬레이터·KVM·연결 기기 없음 |

## 실제 실행된 테스트
NavigationDestinationsTest 6개는 홈/보관함/설정의 하단 메뉴 표시,
등록/상세/미확인 목적지의 숨김 정책을 검사했다.
NavigationContractTest 3개는 5개 Fragment·홈 시작 목적지,
하단 메뉴 목적지와 그래프 정합성, 등록/상세 action의 유효한 연결을 검사했다.
총 9개 모두 실행 완료. 결과 XML은 evidence/step01/TEST-*.xml.
원래 6개 단위 테스트 이후 XML 정합성 3개를 추가했다.

NavigationSmokeTest.fiveDestinationsAndBackNavigation 계측 테스트는 1개 작성 및 컴파일했다.
앱 시작, 5개 목적지 이동, 하단 메뉴 표시, 뒤로 가기, Activity 재생성을 확인하도록 구현했으나
실제 실행 수는 0개다. 계측 테스트는 NOT RUN이며 PASS로 집계하지 않는다.
DB·CRUD·체크리스트 테스트는 아직 작성·실행하지 않았다.

## APK
- 경로 app/build/outputs/apk/debug/app-debug.apk
- 용량 7,089,196 bytes (6.76 MiB)
- SHA-256 aa92e0210c11ff901362a6a11dd94f84b23d6dc8f40a588bc6dfdc3495fb9db2
- applicationId com.jimin.creatorflow / versionCode 1 / versionName 0.1.0
- minSdk 26 / targetSdk 35 / compileSdk 35
- launchable activity com.jimin.creatorflow.MainActivity
- apksigner verify 성공, APK Signature Scheme v2로 검증됨
- 앱/계측 APK 생성 확인. 실제 설치·실행은 NOT RUN.
- INTERNET·민감 권한 없음. AndroidX가 병합한 자체 signature 권한
  com.jimin.creatorflow.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION만 존재한다.

## 증빙
evidence/step01의 assembleDebug.log, testDebugUnitTest.log, lintDebug.log,
assembleDebugAndroidTest.log가 최종 성공 명령의 원본 출력이다.
clean-assembleDebug.log는 아이콘 폴더 이동 이후 완전 재빌드 성공 증거다.
lint-results-debug.xml 및 .txt, 두 JUnit XML을 함께 보존했다.
apk-final-metadata.log는 aapt badging·권한·서명·용량·SHA 결과다.
apk-metadata.log는 최초 APK 결과이므로 최종 산출물과 구분한다.
Wrapper JAR SHA-256은 공식 값과 일치한다.
2db75c40782f5e8ba1fc278a5574bab070adccb2d21ca5a6e5ed840888448046.
Wrapper 배포 ZIP의 SHA-256도 wrapper properties에 고정했다.
environment.log에는 도구 설치·장치 연결 상태·빈 원격 확인을 기록했다.
실패 로그도 보존하며 원인과 수정은 ERROR_LOG를 참조한다.

## UI 검증의 한계
XML·Vector·Adaptive Icon은 AAPT 컴파일 및 Lint로 검증했다.
Navigation XML 계약은 로컬 테스트로 검증했다. 실제 UI 렌더링·실행 검증을 뜻하지 않는다.
정적 Android Studio Layout Preview, 기기 UI 실행, TalkBack, 큰 글씨·회전·IME·
WindowInsets, 런처 마스크 검증은 모두 NOT RUN.
가상 스크린샷과 시연 영상은 만들지 않았다.
Windows Android Studio 직접 빌드는 NOT RUN. Wrapper BAT, 상대 경로 설정과 README는 제공했다.

## 보안·Git
git check-ignore로 local.properties, .gradle, build, .idea, 환경변수 파일, 키스토어,
submission ZIP, 개인정보 포함 프롬프트 원문의 제외를 확인했다.
Wrapper JAR와 docs/evidence 로그는 ignore 대상이 아니다.
공개 프롬프트 사본은 제출자 학번·이름을 비식별 처리했다.
로컬 원문과 첨부 원본의 SHA-256은 동일하다.
초기 커밋·main 생성·Push·PR·Merge는 실행하지 않았다.

# CreatorFlow

콘텐츠를 준비하는 순간부터, 발행하는 순간까지.
크리에이터를 위한 오프라인 콘텐츠 발행 워크스페이스. 콘텐츠 제작/미디어·일정·발행 지원과 캡처 기반 성과 확인 저장을 연결한다.

## 현재 검토본 — STEP05 OCR

[STEP05 구현 보고](docs/STEP05_REPORT.md) · [원격 반영·APK 검증 기록](docs/STEP05_PUBLICATION_REPORT.md) · [OCR 계층/안전성](docs/OCR_IMPLEMENTATION.md) · [Migration](docs/ROOM_MIGRATION_STEP05.md).
성장 화면은 **캡처 이미지로 성과 자동 등록**을 주 동선으로 사용한다. bundled ko/Latin ML Kit16.0.1,
복수 선택/이미지 공유·미리보기/회전/크롭·카드 확인·실제 Room v2 저장을 연결했다. 수동 입력은 보조다.
누적/보유 수/기간 합계/순증감/시간/추정·백분율을 구분하며 기존 기록·출처·중복/수정 revision을 보호한다.

JVM **189개(기존129 그대로+신규60) 통과**, 호스트 DDL10+Migration10 통과, Lint0/0, 앱/계측APK 빌드 성공.
Android **61개는 컴파일만**, 실제 엔진·SNS 통계 캡처 정확도·기기 UI·업데이트 설치·Room Migration 실행은 **NOT RUN**.
실제 기기 검증은 [STEP06 QA 계획](docs/DEVICE_QA_STEP05.md)에 남겼고 STEP06을 시작하지 않았다.

- com.jimin.creatorflow.review / CreatorFlow 검토 / 0.5.0-review(code4).
- APK 56,356,918 bytes / SHA-256 `63cec316fa22b5103df9ad522088b1ef13a11916e25f7ab1552e4b759b223e97`.
- STEP04 review와 동일 인증서, code3→4 업데이트 조건 충족. 실제 업데이트/사용자 데이터 이관 검증 NOT RUN.
- 원래 com.jimin.creatorflow 앱과 별도 패키지이며 해당 원래 앱 업데이트는 미지원. 기존 앱/데이터를 삭제하지 않는다.
- 앱 내부 ocr_work는 발행 media와 분리. 이미지/전체 OCR 텍스트 외부 전송 코드와 INTERNET/광범위 파일 권한 없음.
- [STEP05 검토 APK 직접 다운로드](https://raw.githubusercontent.com/jimnnieo-svg/creatorflow-android/d0260b97465654b778125686ad84562d3342de39/CreatorFlow-step05-review-debug.apk). 공개 다운로드본과 로컬 빌드본의 전체 바이트·SHA·서명 인증서를 대조했다.
- STEP05 소스와 로컬 Codex 인계 안내는 이 저장소에 보존한다. STEP06 기기 검증은 별도 승인 전 시작하지 않는다.
- 클라우드 검토 APK는 저장소 외부 산출물 폴더에 보존, 재빌드 출력은 app/build/outputs/apk/debug/app-debug.apk.

Windows 빌드 시 같은 review 키가 없으면 PC 기본 Debug 키를 사용하므로 클라우드 앱 업데이트를 보장하지 않는다.
동일 키의 안전한 이전/장기 백업은 STEP06에서 확정한다. 키/암호/개인 SDK 경로는 Git에 포함하지 않는다.
아래 STEP04/03 다운로드·검증은 해당 버전의 보존 이력이다.

## 이전 검토본 — STEP04 (보존 이력)

사용자 보고 UI8개 및 정적 감사 잠재 결함9개를 수정했다. [상세 보고](docs/STEP04_REPORT.md),
[UI/코드 감사](docs/STEP04_CODE_AUDIT.md), [검토 APK 서명](docs/STEP04_SIGNING_POLICY.md)을 참고한다.
JVM129개(기존114+신규15)·호스트 SQLite10개 통과, Lint0/0, 앱/계측 APK 빌드 성공.
Android 계측43개는 컴파일만 했으며 실기기 실행·UI 최종 검수는 NOT RUN(STEP06).

Debug는 `com.jimin.creatorflow.review`, `CreatorFlow 검토`, `0.4.0-review`(code3)다.
새 키/별도 패키지로 기존 앱과 동시 설치 가능한 구성이고 **기존 앱 업데이트는 지원하지 않는다**.
기존 앱과 데이터를 삭제하지 않는다. 실제 동시 설치 NOT RUN. 키/비밀번호는 외부 환경에서만 읽는다.
Windows에서 외부 서명 환경이 없으면 PC 기본 Debug 키를 사용하므로 클라우드 검토본과 서명이 다를 수 있다.

STEP04 APK 12,151,146 bytes / SHA-256 `d60c45267720fcfdb4947ea6136849921b68bd4b5979281864a203ac99255305`.
추가 승인 후 [STEP04 검토 APK](https://raw.githubusercontent.com/jimnnieo-svg/creatorflow-android/0e4a867a7abe29043782fbe7ac1eecfb23ec56c1/CreatorFlow-step04-review-debug.apk)를 별도 공개 배포했다.
다운로드본/승인본/빌드본 전체 바이트·SHA-256·인증서 일치. [배포/검증 기록](docs/STEP04_PUBLICATION_REPORT.md).
[STEP04 PR #3](https://github.com/jimnnieo-svg/creatorflow-android/pull/3)의 실제 병합 상태와 최종 결과를 참고한다.
OCR_STEP05_PRIORITY.md/3800207은 보존했으며 OCR 구현·STEP05 착수는 하지 않았다. STEP04 원격 반영·main 병합은 추가 사용자 승인 범위에서 진행한다.
아래 STEP03 검증/다운로드 기록은 당시의 원본 APK에 대한 이력이다.

## 현재 동작

홈의 제작 상태/지연·주간 캘린더·채널별 수량, 보관함의 복합 검색, 등록/수정/삭제,
플랫폼별 체크리스트와 제작 상태를 Room으로 저장한다. 캡션과 설명란은 별도 필드다.
SAF로 선택한 영상/사진/썸네일을 앱 내부에 복사하며 교체·순서·제거를 지원한다.
상세에서 Media3 재생/확대 보기·사진 갤러리·복사·SNS 공유·수동 발행 완료/URL/조회수를 관리한다.
발행 시각과 복수 알림을 저장하고 권한에 따라 정확/일반 예약 및 복구를 수행한다.
성장 화면에서 날짜별 수동 성과를 등록/수정/삭제하며 홈과 차트는 같은 실제 기록을 사용한다.

첫 실행은 기본 채널3개만 생성한다. 콘텐츠·성과는 비어 있고 가상 성과를 자동 생성하지 않는다.
설정에서 명시적으로 생성한 샘플만 isSample로 구분하며 직접 수정하면 사용자 콘텐츠로 보존한다.
OCR 구현/검증 경계는 위 STEP05 보고를 따른다. 다시 알림·알림 썸네일·백업/복원·템플릿·태그 프리셋·공간 분석은 미구현이다.
SNS 실제 게시와 네트워크 연결은 사용자가 선택한 SNS 앱에서 담당한다. 공유 실행은 게시 성공이 아니다.

## Windows Android Studio

JDK17, Android SDK Platform35 / Build Tools35.0.0, Gradle Wrapper8.11.1을 사용한다.
Android Studio에서 프로젝트 폴더를 열고 Gradle JDK17을 선택해 Sync한다.
local.properties의 sdk.dir는 각 PC의 SDK 위치이며 Git에서 제외한다.
초기 의존성 다운로드 후 핵심 앱 기능은 오프라인으로 동작한다.

```powershell
.\gradlew.bat assembleDebug
.\gradlew.bat testDebugUnitTest
.\gradlew.bat lintDebug
.\gradlew.bat assembleDebugAndroidTest
# STEP06에서 기기가 연결된 경우
.\gradlew.bat connectedDebugAndroidTest
```

Linux는 환경의 시작 지침으로 JDK/SDK를 활성화하고 같은 Wrapper를 실행한다.
SDK 경로·개인 환경·키스토어·빌드 캐시를 저장소에 포함하지 않는다.

## 검증과 산출물

| 검증 | 실제 결과 | 근거 |
|---|---|---|
| ./gradlew assembleDebug | PASS | 앱 APK 생성 |
| ./gradlew testDebugUnitTest | PASS | 114개 실행·실패0·오류0·skipped0 |
| ./gradlew lintDebug | PASS | 0 errors / 0 warnings |
| ./gradlew assembleDebugAndroidTest | PASS | 34개 계측 테스트 컴파일/테스트 APK 생성 |
| ./gradlew connectedDebugAndroidTest | NOT RUN | 실제 계측 실행0개, 사용자 결정으로 STEP06 연기 |
| python3 scripts/verify_room_schema.py | PASS | 호스트 SQLite에서 export DDL 10개 검사, Android 검증 아님 |

각 명령을 개별 실행한 로그와 후속 최종 소스의 네 태스크 결합 실행 로그를 모두 보존한다.
최종 소스 검증 명령은 `./gradlew assembleDebug testDebugUnitTest lintDebug assembleDebugAndroidTest`,
종료0이며 evidence/step03/final-reviewed.log에 있다. JUnit XML·최종 Lint XML/txt·명령/메타데이터 JSON도 보존했다.
UP-TO-DATE/NO-SOURCE/계측 APK 생성은 실제 기기 테스트 실행으로 집계하지 않았다.

- applicationId com.jimin.creatorflow / versionCode2 / versionName0.3.0
- minSdk26 / compileSdk35 / targetSdk35 / JDK17
- 용량 12,129,196 bytes (11.57 MiB)
- SHA-256 `2d567e2dbdd022d2815eee91eda4f0542bc95116ee21773820a5326c8dae725e`
- 앱 빌드 `app/build/outputs/apk/debug/app-debug.apk`
- 별도 보존 `/workspace/creatorflow-artifacts/step03/CreatorFlow-step03-debug.apk`
- apksigner verify PASS, v2 서명, 기존STEP02/02R 인증서와 동일
- 인증서 SHA-256 `ee14ca9e1fd5a36c65a5b9de5cd65209e89a01d9d81f95ff55b549775bc8056d`
- 실제 권한 POST_NOTIFICATIONS / RECEIVE_BOOT_COMPLETED / SCHEDULE_EXACT_ALARM / AndroidX 자체 signature 권한
- INTERNET·ACCESS_NETWORK_STATE·전체 갤러리/파일 접근 권한 없음
- 동일 서명·동일 패키지·versionCode1→2로 업데이트 조건 충족, 실제 업데이트 설치 NOT RUN
- STEP03 원격 APK 배포는 하지 않았다. 기존STEP02/02R 공개 APK는 보존한다.

실기기 UI·Android Room/SQLite·설치/재실행·재생·외부 공유·실제 알림 수신·재부팅/Doze·접근성·Windows 빌드는 NOT RUN이다. 사용자 결정으로 기기 QA는 STEP06으로 연기했으며 디자인 최종 승인/실기기 검증 완료를 의미하지 않는다.
실제 기기 캡처·실행 영상은 만들지 않았다. [실기기 QA 계획](docs/DEVICE_QA_STEP03.md)을 참고한다.

## 구조와 기록

Kotlin2.1.21 / AGP8.9.2 / KSP2.1.21-2.0.1 / Room2.7.2 / Navigation2.8.9 / Material1.12.0.
XML/ViewBinding·MVVM/Repository·Coroutines/Flow를 유지했다. 재생은 Media3 1.6.1,
사진 방향은 ExifInterface1.3.7을 추가했다. 버전은 Version Catalog로 고정한다.
[전체 STEP03 보고](docs/STEP03_REPORT.md), [구조](docs/ARCHITECTURE.md),
[Room](docs/ROOM_IMPLEMENTATION.md), [미디어](docs/MEDIA_IMPLEMENTATION.md),
[알림](docs/REMINDER_IMPLEMENTATION.md), [테스트](docs/TEST_REPORT.md)를 참고한다.

PR #1 병합 커밋은 `10adb36d1891211d7b9e9791074edf046b9c979c`. feature/step03-core Push와 [PR #2](https://github.com/jimnnieo-svg/creatorflow-android/pull/2) 생성은 추가 승인 후 완료했다. main Merge는 별도 승인 대상이다.
원문 프롬프트와 개인정보 자료는 docs/private 및 별도 비공개 백업에서 보존한다.

## STEP03 공개 다운로드

[스마트폰용 STEP03 Debug APK](https://raw.githubusercontent.com/jimnnieo-svg/creatorflow-android/886b488be7edf2ca85766884064c157a7ce91888/CreatorFlow-step03-debug.apk)

공개 다운로드본과 로컬 빌드의 SHA 및 전체 바이트 일치를 확인했다.
기존STEP02/02R APK를 보존하며 상세 증거는 [배포 보고](docs/STEP03_PUBLICATION_REPORT.md)에 있다.
실제 설치/Android 실행은 NOT RUN이며 STEP06 검수 대상이다.

사용자 재확인에 따라 개발은 클라우드에서 계속하고, 실제 ADB 종합 QA·디버깅은 STEP06에서 로컬 Codex를 활용한다. 실행하지 않은 검증은 NOT RUN이다.
## STEP 06 로컬 검증 인계

Windows Android Studio와 실제 스마트폰에서 이어서 검증할 때는 [로컬 Codex 인계 안내](docs/STEP06_LOCAL_CODEX_HANDOFF.md)를 먼저 읽으세요. STEP05의 실제 OCR 엔진 실행, Room Migration, 앱 설치/업데이트 및 기기 UI 검증은 아직 수행하지 않았으며, 사용자 승인 후에만 STEP06을 시작합니다.

## STEP06-F 최종 검증 및 산출물

PostCabinet V3 Studio Edition의 화면 보정 결과, 로컬 테스트, 미실행 기능 목록과 설치 가능한 검토 APK를 [STEP06F_STUDIO_REDESIGN_REPORT.md](docs/STEP06F_STUDIO_REDESIGN_REPORT.md)에 기록했습니다. 실기기 캡처와 비교 보드는 [STEP06F 화면 자료](docs/SCREENSHOTS/STEP06/STEP06F/README.md)에서 확인하실 수 있습니다. 최종 검토용 APK와 증빙 ZIP은 `app/build/PostCabinet_STEP06F_FinalReview.zip`입니다.

최종 상태는 JVM 202개 PASS, Galaxy S25+ 계측 64개 PASS, 빌드 태스크 PASS입니다. lintDebug는 AGP/라이브러리 업데이트 권고 34 errors로 FAIL입니다. 실제 미디어 파일·SNS 통계가 필요한 기능은 완료로 표시하지 않았으며 보고서에서 NOT RUN으로 분리했습니다. 원격 Push/PR/Merge는 수행하지 않았습니다.

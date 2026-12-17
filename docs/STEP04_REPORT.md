# STEP04 완료 보고

2026-12-17 Asia/Seoul. 소스 커밋 `992fd117b4f81604127696f34f45d7fb9d9b24fa` / feature/step04-fixes.

## 1. 작업 목표

STEP04 오류 해결·코드 감사·사용자 보고 UI8개 수정·안정성 강화·클라우드 회귀 검증·문서·검토 APK 생성.
인디고/바이올렛 및 콘텐츠 발행 방향, XML/ViewBinding,6화면/4탭, Room6테이블/v1을 유지했다.

## 2. 구현 완료 항목

- UI U01~U08: 모든 주간 날짜 노출, 등록 버튼 우측 여백, 단일 시스템/IME inset,
  홈 공간 정리, 채널 미니 카드, 하단 라벨 간격, 성장 카드 정렬, 성과 입력 창 재구성.
- 정적 감사 A01~A09: 성과 수정/삭제 revision, 발행 상태 전환, 권한 거부 claim rollback,
  Activity ticker lifecycle, 파일 복사 결과 취소 정리, 가져오기 중 draft 방어, 중복 상세,
  성과 Dialog/날짜 피커 회전 복원.
- 세부 원인/변경/검증은 [코드 감사](STEP04_CODE_AUDIT.md). U는 사용자 보고, A는 정적 감사 잠재 결함이다.
  작업자가 새 실제 폰 캡처를 보거나 기기에서 재현한 것으로 기록하지 않는다.

## 3. 생성 및 수정 파일

실제 전체 목록: [STEP04_CHANGED_FILES.txt](STEP04_CHANGED_FILES.txt), [프로젝트 파일](PROJECT_TREE.md).
주요 소스:

- MainActivity.kt, activity_main.xml, view_toolbar_add.xml: 단일 inset/toolbar/중복 상세 진입.
- HomeFragment.kt, WeekCalendarLayout.kt, CalendarLayoutPolicy.kt, item_home_header.xml,
  item_channel_mini.xml, StateAdapter.kt: 캘린더/홈/채널 카드.
- StatPairLayout.kt, item_growth_header.xml, MetricEditor.kt, dialog_metric.xml:
  성장 카드와 관리형 입력 Dialog.
- WorkspaceRepository.kt, MetricWriteResult.kt, CoreRules.kt, WorkspaceDao.kt:
  성과 revision/발행 전환/알림 claim.
- MediaStore.kt, EditorViewModel.kt, WorkspaceViewModel.kt, ReminderCoordinator.kt:
  파일 취소/편집/분당 갱신/알림 권한 race.
- Step04RegressionTest.kt, Step04UiRegressionTest.kt, RoomRepositoryTest.kt,
  CoreUiWorkflowTest.kt: 회귀·Android 컴파일 대상.
- app/build.gradle.kts: review 패키지/외부 서명 환경/0.4.0-review.
- AGENTS/README와 개발·오류·검증·설계·추적 문서 및 실제 로그/JUnit XML 갱신.

## 4. 기술적 의사결정

기존 고정 버전과 의존성을 유지했다. 새 라이브러리/Compose/서버/권한을 추가하지 않았다.
가로로 숨기는 캘린더 대신 가용폭/글꼴에 맞춘7/4/3/2열로48dp 터치 영역을 보존한다.
Material1.12의 activeIndicatorLabelPadding을 명시하고 root가 insets를 단독 소유한다.
성장 카드가 같은 높이를 사용하고 좁은 화면/큰 글자에서는 세로로 배치한다.
성과 확인은 boolean overwrite 대신 PK/updatedAt/value snapshot을 transaction 안에서 비교한다.
기존 Room v1 JSON은 기준 커밋과 전체 바이트 동일, Migration/파괴적 초기화 없음.
서명은 추가 승인에 따라 별도 review 키/패키지로 분리했다. [서명 정책](STEP04_SIGNING_POLICY.md).

## 5. 실제 오류 발생 및 해결

- 첫 Lint5 errors/0 warnings: UI 교체 후 미사용3리소스 및 중복 XML namespace2진단.
  제거 후 최종0/0. 실패/성공 로그 모두 보존. 테스트 삭제/룰 무시/baseline 추가 없음.
- 초기 Kotlin soft-input API deprecated 경고를 dialog theme의 adjustResize로 정리했다.
- 새 환경의 JDK 다운로드403/SDK TLS·proxy 설정은 공식 다운로드/외부 설정으로 해결했다.
- 읽기 전용 홈 때문에 AGP analytics 경고와 ADB server 시작 실패가 남는다.
  앱 Lint와 구분하며 기기 QA를 실행했다고 주장하지 않는다.
- 실제 오류 로그는 ERROR_LOG.md, evidence/step04/validation-first-failed.log 및 lint-first-failed.txt.

## 6. 실제 빌드 결과

`./gradlew assembleDebug` PASS. 최종 소스의 결합4태스크도 종료0.
앱 APK와 Android test APK를 생성했다. 전체 빌드 로그/개별 명령 로그를 보존했다.

## 7. 테스트 결과 및 실행 명령

| 명령 | 실제 결과 | 범위 |
|---|---|---|
| ./gradlew assembleDebug | PASS | 최종 앱 APK 생성 |
| ./gradlew testDebugUnitTest | PASS | 129실행, 실패0/오류0/skip0 |
| ./gradlew lintDebug | PASS | 오류0/경고0 |
| ./gradlew assembleDebugAndroidTest | PASS | Android 계측43개 컴파일, test APK 생성 |
| python3 scripts/verify_room_schema.py | PASS | 호스트 SQLite DDL10개, Android 아님 |
| ./gradlew connectedDebugAndroidTest | NOT RUN | 실제 Android 실행0 |

기존 JVM114개 검증 유지 + 신규15개(캘린더4/성과 확인6/상태 전환5).
기존 Android34개 유지·새 피커/typed overwrite API로 이전 + 신규9개(Room5/UI측정3/Dialog회전1)=43개.
계측 컴파일은 Room/SQLite/Fragment/OS 실제 동작 통과를 뜻하지 않는다.
실제 실행 JUnit XML과 Lint XML/txt, test-summary.json 및 명령 로그: evidence/step04/.
후속 UP-TO-DATE 개별 실행을 추가129개 실행으로 중복 집계하지 않았다.

## 8. UI 검증 결과

리소스/XML/바인딩·Kotlin 컴파일·JVM 정책 PASS. Android 측정/회전/Insets 테스트는 컴파일만 했다.
새 스마트폰 캡처/로그/스크린샷 비교/디자인 최종 승인/설치·실행은 NOT RUN.
사용자 보고 UI 항목 수정과 실제 기기 개선 확인을 구분한다. [기기 QA](DEVICE_QA_STEP04.md).

## 9. 미구현 및 제한 사항 / APK

- ML Kit OCR·STEP05 기능은 미착수. OCR_STEP05_PRIORITY.md와3800207을 보존했다.
- STEP06 실제 Room/미디어/공유/알림·절전·접근성·가로·큰 글자·Windows 빌드는 NOT RUN.
- KVM/에뮬레이터/사용자 PC USB 전달 없음. ADB server는 read-only 홈으로 시작 실패.
- 알림 claim 이후 프로세스 종료 등 OS 전달 제약은 문서화했고 exactly-once/정확 수신을 보장하지 않는다.
- 검토 APK: `/workspace/creatorflow-artifacts/step04/CreatorFlow-step04-review-debug.apk`
- 빌드본: `app/build/outputs/apk/debug/app-debug.apk`와 전체 바이트 동일.
- applicationId `com.jimin.creatorflow.review`, versionCode3, versionName0.4.0-review.
- minSdk26/compileSdk35/targetSdk35. 실제 용량 **12,151,146 bytes (11.59 MiB)**.
- SHA-256 `d60c45267720fcfdb4947ea6136849921b68bd4b5979281864a203ac99255305`.
- apksigner verify PASS, 인증서 SHA-256 `0b3104b7ad80fda56fc22c993d68e43cb98a8c6c534a986246249a9a38fca1be`.
- 기존 인증서와 다름. 기존 com.jimin.creatorflow **업데이트 설치 미지원**.
  review suffix로 기존 앱과 별도 설치 가능한 구성. 실제 설치/동시 설치 NOT RUN.
  기존 앱 삭제/데이터 이전/초기화를 하지 않았다. 새 검토 앱은 별도 DB를 사용한다.
- 실제 권한: POST_NOTIFICATIONS, RECEIVE_BOOT_COMPLETED, SCHEDULE_EXACT_ALARM,
  review 앱 자체 signature receiver 권한. INTERNET/전체 갤러리/파일 접근 권한 없음.
- STEP03 원본 APK SHA `2d567e2dbdd022d2815eee91eda4f0542bc95116ee21773820a5326c8dae725e` 그대로 보존.
  기존 STEP02/02R 원격 산출물은 변경하지 않았다.
- 비공개 키/암호는 저장소 외부에 보존/복사 백업. STEP05 같은 정책, STEP06 장기 키 확정.

## 10. Git 상태 및 변경사항

feature/step04-fixes, 기준3800207을 유지하는 로컬 소스 커밋 `992fd117b4f81604127696f34f45d7fb9d9b24fa`.
문서/증거와 최종 문서 대조 수정은 별도 로컬 docs 커밋으로 보존한다. 커밋 목록은 git log를 따른다.
원격 Push/PR 생성·갱신/main Merge 명령을 실행하지 않았다. main과 기존 origin refs를 변경하지 않았다.
읽기 전용 ls-remote 확인: main10adb36d1891211d7b9e9791074edf046b9c979c,
feature/step03-core2a2ea518b49e7c9ed55bb5d5c24ae03cbf22b5c9. STEP04 원격 브랜치 없음.
개인정보/키/토큰/비공개 원문/개인 미디어/keystore/local.properties/빌드 캐시 제외 검사 결과 발견0.
검사는 알려진 형식/비공개 원문 해시/파일 경계 기반이며 완전한 개인정보 탐지를 보장하는 주장은 하지 않는다.

## 11. 다음 단계 작업 계획

승인 후 필요한 원격 반영부터 진행한다. STEP05 승인 전 OCR 구현은 시작하지 않는다.
승인된 STEP05에서는 OCR_STEP05_PRIORITY.md를 최우선으로 따르고 같은 검토 서명 정책을 유지한다.
STEP06 로컬 Codex에서 장기 키/안전 백업과 실제 스마트폰 종합 검증을 수행한다.

## 12. 사용자 승인 대기 범위

원격 Push, PR 생성/갱신, main Merge, STEP05 착수는 별도 승인 대기다.
현재 단계 안의 코드·검증·문서·로컬 APK 생성은 완료했다. 추가 시스템/서비스 변경이나 원격 배포는 하지 않았다.

## 추가 승인 및 공개 배포 기록

위10~12절은 구현 완료 당시 승인 대기 이력이다. 이후 사용자가 STEP04 최종 확인·Push·PR·main Merge·검토 APK 별도 배포를 승인했다.
현재 공개 다운로드/최종 재검증/PR 검토 기록은 [STEP04_PUBLICATION_REPORT.md](STEP04_PUBLICATION_REPORT.md)를 따른다.
실기기 NOT RUN과 STEP05 미착수는 유지한다. main에는 선행 STEP03 커밋도 포함되며 merge commit으로 이력을 보존한다.

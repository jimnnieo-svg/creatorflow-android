# 실제 오류 및 해결 기록

1단계에서 발생한 오류를 기록한다. 실패한 원본 로그도 evidence/step01에 보존한다.

## E01 — API 호환성 및 Lint 오류
환경 JDK 17, Gradle 8.11.1, AGP 8.9.2, minSdk 26.
명령 ./gradlew lintDebug. 첫 결과 FAIL, 30 errors, 0 warnings.
warningsAsErrors=true 상태로 경고도 오류로 취급했다.

실제 메시지 일부
- android:windowLightNavigationBar requires API level 27 (current min is 26) [NewApi]
- Attribute accessibilityHeading is only used in API level 28 and higher [UnusedAttribute]
- Consider adding the attribute android:dataExtractionRules [DataExtractionRules]
- This folder configuration (v26) is unnecessary; minSdkVersion is 26 [ObsoleteSdkInt]
- Possible overdraw [Overdraw]
- The resource R.color.cf_instagram appears to be unused [UnusedResources]
- The application adaptive icon is missing a monochrome tag [MonochromeLauncherIcon]
- Use the KTX extension property View.isVisible instead? [UseKtx]

원인은 최소 SDK보다 최신 속성을 기본 리소스에 넣은 점, 백업 정책 미명시,
초기 미사용 디자인 토큰과 중복 런처 리소스, 루트 배경 중복이었다.
해결은 XML의 API 27 속성 제거 및 SystemBarStyle.light, 접근성 제목은
ViewCompat.setAccessibilityHeading으로 처리, 모든 데이터의 백업/기기 전송 제외 규칙 명시,
색상 토큰을 theme attribute에 연결하고 타이포그래피를 Material theme에 연결,
간격 별칭과 실제 레이아웃에 필요한 토큰 사용, 미사용 back/check 아이콘 제거,
아이콘 리소스를 API26+ 기본 폴더로 통합하고 monochrome 제공,
중복 루트 배경 제거 및 isVisible 사용이다.
일반 브랜드 아이콘은 docs/branding/creatorflow-icon.svg로 보존했다.
수정 파일 MainActivity.kt, DevelopmentFragment.kt, Manifest, layout,
values/attrs.xml·themes.xml·styles.xml·dimens.xml, mipmap 및 xml 백업 규칙.
경고 숨김·검사 비활성화·baseline 없이 수정했으며 warningsAsErrors=true를 유지한다.
재검증 lintDebug PASS, No issues found, 0 errors / 0 warnings.
증거 lintDebug-initial-failed.log, lint-initial-failed.txt, lintDebug.log, lint-results-debug.xml.

## E02 — 아이콘 리소스 이동 뒤 증분 링크 실패
E01 수정 후 assembleDebug, testDebugUnitTest, lintDebug, assembleDebugAndroidTest가
공통 선행 작업 processDebugResources에서 FAIL.
실제 메시지 Android resource linking failed / resource mipmap/ic_launcher not found
및 resource mipmap/ic_launcher_round not found.
소스 아이콘 파일은 존재했고 이름도 Manifest와 일치했다.
리소스 qualifier 폴더 이동 뒤 발생한 증분 산출물 불일치로 판단했다.
소스의 추가 변경 없이 ./gradlew clean assembleDebug를 실행해 PASS로 복구했다.
이후 네 개 명령 모두 PASS. 원인 판단은 같은 소스의 clean 성공과 후속 증분 성공에 근거하며
빌드 도구 내부의 세부 원인까지 단정하지 않는다.
수정된 소스 없음. 이번 작업의 생성된 build 산출물만 clean으로 다시 만들었다.
매번 clean하는 설정은 추가하지 않았다.
증거 *-resource-link-failed.log 및 clean-assembleDebug.log.

## W01 — 클라우드 도구 통계 설정 경고
초기 로그 Unable to initialize metrics, ensure /home/agent/.android is writable.
클라우드 기본 홈 디렉터리의 도구 통계 설정 경로 쓰기 제한에 관한 경고다.
컴파일·Lint·서명·테스트 결과에 영향을 주지 않았으며 첫 빌드도 성공했다.
개인 PC·시스템 홈을 변경하지 않았다. 이 경고의 근본 경로 설정은 변경하지 않았고,
새 도구 프로세스에서 재발할 수 있다. 앱 런타임 오류로 기록하지 않는다.
증거 assembleDebug-initial-success.log, lintDebug-initial-failed.log.

현재 해결되지 않은 빌드·테스트·Lint 실패는 없다.
실제 기기·Windows 실행 및 Room 기능 검증은 아직 수행하지 않았다.

# 2단계 실제 오류와 수정

## E03 — UI 생성 보조 스크립트 문법 오류
실제 메시지 layouts.py line 60: SyntaxError: invalid syntax.
원인은 작업용 Python 스크립트에서 줄 끝 덧셈 표현식을 괄호 없이 끊은 것이다.
프로젝트 XML 생성 실행 전에 발생했다. 사용하지 않는 중복 표현식을 제거하고 재실행했다.
모든 생성 XML을 ElementTree로 파싱한 뒤 AAPT 리소스 컴파일과 Lint를 통과했다.
보조 스크립트는 /tmp 작업 도구이며 프로젝트 런타임 파일로 포함하지 않았다.

## E04 — 긴 원고 미리보기 문자열의 개행 이스케이프 누락
실제 assembleDebug FAIL, compileDebugKotlin.
메시지 PreviewFixtures.kt:43:65 Syntax error: Expecting '"', Incorrect template entry.
원인은 긴 원고 fixture의 Kotlin 문자열 안에 실제 개행이 들어간 것이다.
문자열 내부 개행을 명시적 \n\n로 수정했다.
수정 파일 ui/preview/PreviewFixtures.kt. 재검증 assembleDebug PASS.
증거 evidence/step02/assembleDebug-initial-failed.log.

## E05 — 2단계 첫 Lint 오류
실제 lintDebug FAIL, 16 errors/0 warnings (warningsAsErrors=true).
UseCompoundDrawables, DisableBaselineAlignment, UnusedResources, UselessParent,
SetTextI18n을 확인했다.
단일 채널 아이콘/제목을 compound drawable로 바꾸고 중복 LinearLayout을 제거했다.
통합 통계의 baseline 계산을 끄고 이전 개발 안내 화면 전용 미사용 토큰을 제거했다.
숫자 입력 값은 Locale.ROOT String.format으로 일관된 정수 문자열을 만들었다.
수정 파일 레이아웃, styles/dimens, ChannelAdapter, ContentDetailFragment.
경고 숨김이나 baseline 없이 최종 Lint 0 errors/0 warnings.
증거 evidence/step02/lintDebug-initial-failed.log 및 lint-initial-failed.xml, 최종 lintDebug.log.

## W02 — WindowInsets API deprecation 경고
빌드는 성공했으나 ViewCompat.getWindowInsetsController 사용 위치 두 곳에서 deprecated 경고를 확인했다.
MainActivity와 ContentListFragment를 WindowCompat.getInsetsController로 교체했다.
최종 컴파일 로그에는 해당 경고가 없다.
증거 evidence/step02/assembleDebug-with-deprecation-warnings.log 및 assembleDebug.log.

## 코드 검토에서 예방한 문제
문자열 Navigation 인자 기본값에 리소스 참조를 사용하는 구성을 피하고,
등록/수정 툴바 제목은 contentId에 따라 설정했다. 실제 기기 예외가 발생했다고 기록하지 않는다.
원격 저장소 변경이나 사용자 데이터 손실은 없으며 실제 DB 기능은 구현하지 않았다.

# STEP 02-R 실제 오류 및 재검증 — 2026-12-15T01:57:58+09:00

## E06 — 첫 Lint35건
실제 lintDebug FAIL,35 errors/0 warnings. warningsAsErrors=true는 유지했다.
DrawAllocation 2건, 미사용 이전 화면 문자열/간격/배경, UseKtx, SetTextI18n을 확인했다.
AreaChartView의 shader를 onSizeChanged로 옮겨 그리기 중 할당을 제거하고 Paint/Path를 재사용했다.
이전 대형 헤더/배너 리소스는 삭제했으며 사용 중인 색·간격·검사 기준을 숨기지 않았다.
문자열 결합은 리소스 placeholder로 바꾸고 ViewGroup.isEmpty를 사용했다.
증거 evidence/step02r/lintDebug-initial-failed.log, lint-initial-failed.xml.
최종 lintDebug PASS,0 errors/0 warnings.

## E07 — 계측 소스의 괄호 오류
assembleDebugAndroidTest FAIL, compileDebugAndroidTestKotlin.
실제 메시지 NavigationSmokeTest.kt Unexpected tokens (use ';' to separate expressions on the same line).
헤더 검증을 Toolbar 하위 텍스트 검증으로 옮기는 과정에서 괄호가 하나씩 남았다.
중복 괄호를 제거했으며 테스트/검증 시나리오는 삭제하지 않았다.
최종 계측 APK 컴파일 PASS. 실제 기기 실행은 여전히0개/NOT RUN이다.
증거 assembleDebugAndroidTest-initial-failed.log 및 최종 assembleDebugAndroidTest.log.

## E08 — 레이아웃 검토 뒤 추가 Lint
리뷰 중 추가한 clipToOutline XML 속성은 min26에서 API31 이상 속성이라는 UnusedAttribute 2건이 발생했다.
실제 View.clipToOutline 프로퍼티(API21+)로 설정하고 XML 속성은 제거했다.
카드 보조 액션을 한 줄에 정리한 뒤 UselessParent와 NestedWeights 경고도 발생했다.
중복 래퍼를 제거하고 카드 루트를 기존 의존성 ConstraintLayout으로 구성해 중첩 weight를 제거했다.
원문 lint-review-failed.xml, lintDebug-review-failed.log,
lint-nested-weights-failed.xml, lintDebug-nested-weights-failed.log를 보존한다.
최종 Lint 오류/경고0건. 검사 비활성화나 baseline은 사용하지 않았다.

## E09 — 증빙 수집 보조 스크립트
set -e 환경에서 장치 존재를 확인하는 test -e /dev/kvm의 정상적인 부재 결과가
수집 스크립트의 exit1로 이어졌다. 앱/단위 테스트 오류가 아니다.
명시적 if 분기로 KVM unavailable을 기록하도록 수정하고 메타데이터·환경·서명 수집을 완료했다.
증거 최종 environment.log, apk-metadata.log, signature-comparison.json.
실제 장치 없음은 connected 테스트 NOT RUN의 원인으로 유지한다.

## 코드 검토 개선과 실제 오류의 구분
미지정 시각을 예정 캘린더로 세는 표시, 계획 시각과 확인 발행 시각의 혼동,
날짜 버튼의 긴 수량 라벨과 그룹 레이아웃을 정적 검토에서 보완했다.
이 내용을 실제 기기에서 관측한 결함이라고 기록하지 않는다.
UI 실제 렌더링 및 미디어/알림/Room 실행은 아직 검증하지 않았다.

## E10 — 문서 트리 생성 보조 스크립트
실제 도구 응답 TypeError: unhashable type: 'set'.
작업용 Python에서 set을 이중 중괄호로 작성한 오타로 트리 생성이 중단됐다.
중괄호를 바로잡고 문서 생성·실제 파일 목록·Git 변경 목록을 다시 확인했다.
앱 소스/테스트의 오류가 아니며 기존 빌드 결과는 변경하지 않았다.

## STEP03 E11 — 등록 Fragment 비동기 초기화 편집 오류
실제 assembleDebug FAIL. ContentAddFragment의 renderDraft unresolved 및 private/override local function,
Expecting '}'가 발생했다. 초기화 블록 편집 중 중괄호 경계를 잘못 제거한 것이 원인이다.
초기화/리스너/collector 범위를 명확히 다시 구성하고 loaded/busy/importing 상태로 입력/저장을 제어했다.
원문 evidence/step03/assembleDebug-initial.log. 이후 앱/114개 JVM/계측 컴파일·Lint PASS.

## STEP03 E12 — 계측 pressBack import 충돌
실제 compileDebugAndroidTestKotlin FAIL. Espresso.pressBack():Unit과 ViewActions.pressBack():ViewAction의
별표 import가 충돌해 Overload resolution ambiguity가 발생했다. Espresso.pressBack을 명시해 해결했다.
테스트를 삭제하지 않았고 Navigation3개를 실제 DB/누락 ID 시나리오로 이전했다.
원문 lint-instrumentation-initial.log. 후속 계측34개 컴파일/테스트 APK 생성 PASS, 실행은 NOT RUN.

## STEP03 E13 — 첫 Lint 40건
실제 lintDebug FAIL,40 errors/0 warnings, warningsAsErrors=true 유지.
NewApi2: MediaMetadataRetriever.use의 AutoCloseable API29 요구를 try/finally release로 교체했다.
UnsafeProtectedBroadcastReceiver1: 허용 action 검사와 앱 전용 명시적 DELIVER action을 추가했다.
UnusedResources27: 삭제된 가상 기능 리소스를 실제 제거했다. 사용 중인 기준/검사를 지우지 않았다.
UseKtx6/ApplySharedPref1: URI와 명시적인 IO durable KTX preferences edit를 적용했다.
UsableSpace1: JVM 파일 경계의 주입 가능한 용량 검사와 Android StorageManager/StatFs를 분리했다.
SetTextI18n2: 숫자 입력 문자열을 Locale.ROOT 포맷으로 통일했다.
원문 lint-initial-failed.xml, lint-instrumentation-review.log. 최종 Lint 0/0.
검사 비활성화·baseline은 사용하지 않았다.

## STEP03 정적 코드/산출물 검토 보완
실기기 관측 결함이 아니다. StateFlow 동일 값 억제로 분 단위 ticker가 UI를 갱신하지 않는 경로를
clockTick 상태 필드로 보완했다. 첫 bind의 image가 attach 전 lifecycle owner를 못 찾는 경로는 doOnAttach로 처리했다.
저장 실패 시 체크박스가 미저장 상태로 남지 않도록 확정 Room 상태를 다시 표시한다.
기본 알림의 빠른 연속 선택은 즉시 상태 변경+직렬 IO 저장으로 처리했다.
배경 복귀 전체 화면 player 재생성·다른 파일 재생 위치 초기화·player 위 label 겹침도 검토했다.
Media3가 병합한 ACCESS_NETWORK_STATE를 실제 APK에서 발견해 불필요한 권한을 제거했다.
최종 APK는 INTERNET/네트워크 상태/전체 갤러리 권한이 없다.

## STEP03 도구/환경 기록
origin의 fetch refspec이 HEAD만 추적해 git fetch origin main 후 origin/main이 갱신되지 않았다.
명시적인 refs/heads/main:refs/remotes/origin/main fetch와 ff-only로 main/feature를 정확한 merge commit에 맞췄다.
초기 SDK analytics.settings의 쓰기 경고는 환경 도구 경고였고 앱/Lint 오류와 구분했다. PC 환경을 삭제/변경하지 않았다.
공개 전 원문 hash 비교는 기존 main에 이미 공개 승인된3개 프롬프트 사본도 중복으로 검출했다.
main과 바이트가 동일한 기존 공개 사본만 별도로 확인하고 새STEP03/개인정보 원문은 비공개로 유지했다.
실제 보안정보 노출 발견으로 기록하지 않는다. 실패를 의도적으로 만든 제출용 사례/가짜 로그는 없다.

## STEP04 실제 검증 오류 — 2026-12-17

1. 통합 검증 validation-first-failed.log: Lint5 errors/0 warnings로 종료1.
   channel_tile_format, metric_overwrite_body, Widget.CreatorFlow.ChannelTile이 UI 교체 후 미사용.
   dialog_metric.xml에 루트와 자식 android namespace가 중복(RedundantNamespace/UnusedNamespace).
   미사용3리소스/중복 선언 제거 후 재검증, Lint0. 규칙 비활성화/새 baseline 없음.
   원본 Lint 진단은 evidence/step04/lint-first-failed.txt에 보존했다.
2. 최초 compile의 SOFT_INPUT_ADJUST_RESIZE deprecated 경고: Dialog Kotlin setter를
   전용 theme overlay의 windowSoftInputMode=adjustResize로 이동. API26 지원 정책 유지, 경고 숨김 없음.
3. 환경 복원: JDK 다운로드 첫 두 endpoint HTTP403, 공식 Temurin GitHub 배포로 해결.
   SDK manager 최초 TLS/proxy 설정 누락으로 platform35 조회 실패. 외부 개발 도구 설정에
   시스템 CA/proxy를 적용해 Platform35/Build Tools35.0.0/Platform Tools를 설치·빌드 성공.
   환경 설정/원본 로그는 비공개 개발 영역에 보존하며 앱 오류 사례와 구분한다.
4. AGP analytics가 읽기 전용 홈에 설정을 만들 수 없다는 부가 경고가 환경 로그에 존재한다.
   앱 Lint 진단과 별개이며 빌드 성공/앱 기능 검증 완료로 혼동하지 않는다.
5. adb devices -l: Cannot mkdir '/home/agent/.android': Read-only file system으로 server 시작 실패.
   연결된 폰을 확인하거나 테스트했다고 보고하지 않는다. device-capability.log, STEP06 로컬 QA 예정.

사용자 보고 U01~U08 및 정적 감사 잠재 결함 A01~A09는 STEP04_CODE_AUDIT.md에 별도 분류했다.
이들을 실제 Logcat/기기 재현 오류로 꾸미지 않았다. 수정 후 Android 실행 검증은 NOT RUN이다.

STEP04 최종 문서 대조에서 `AssertionError: docs/PROJECT_TREE.md` 발생.
원인: 변경 목록을 만든 뒤 프로젝트 트리 문서를 갱신하여 목록에서 트리 문서가 누락됐다.
전체 변경 경로를 다시 생성해 자기 자신/트리 문서를 포함하고 최종 대조를 재실행한다.
앱 소스/테스트/APK에는 변경 없음.

## STEP05 실제 오류/재검증

1. dependencies.log: root 프로젝트에 debugRuntimeClasspath가 없어 Gradle 조회 실패.
   :app:dependencies --configuration debugRuntimeClasspath로 대상을 수정해 성공. 앱 동작 오류와 구분.
2. second-validation.log: 신규 unknownSemanticsCannotBePersisted 테스트가 IllegalArgumentException을
   기대했으나 UNKNOWN key가 IllegalStateException을 던져175개 중1개 실패. 입력 검증 오류로
   일관되게 IllegalArgumentException을 던지도록 수정. 기존 테스트를 완화/삭제하지 않았다.
3. third-validation.log / lint-third-failed.txt: Lint6 errors/0 warnings.
   repeatOnLifecycle을 onStart에서 등록(중복 등록 위험), onDraw RectF 할당, root/window 배경 중복,
   교체 후 미사용 growth_recent_format, usableSpace 단독 사용, TextView 메시지 연결 진단.
   수집을 onCreate로 이동·단일 lifecycle observer, RectF/모서리 재사용, root 배경 제거,
   미사용 리소스 제거, StorageManager/StatFs 공간 확인, 동적 notes 조합을 정리했다.
   규칙 비활성화/새 Lint baseline 없음. 이후 오류·경고0.
4. fifth-validation.log: lifetimeViewsAreCumulative 실패. 상충 기간 보강 중 ‘전체 기간’의 ‘기간’을
   rolling 기간으로도 판정한 것이 원인. 전체 기간/lifetime/all time 문구를 기간 문맥에서 분리하고
   실제 최근 기간과 상충하는 경우만 UNKNOWN 유지. 회귀/신규 경계 테스트 후 통과.
5. 환경: 기존 read-only 홈 AGP analytics 경고/ADB server 시작 실패 유지. 앱 Lint와 구분.
   실제 기기/Room/ML Kit 런타임 실패 로그를 만들어내지 않았다. 해당 실행은 NOT RUN.

실패 JUnit 요약이 포함된 원본 Gradle 로그와 최종 JUnit XML/Lint XML은 evidence/step05에 보존.
취소 추론 Mutex/중복 metadata 보호/공통 확인 필드·추정 표시 보강은 정적 검토에서 수행했으며
폰에서 실제 재현한 오류로 분류하지 않는다.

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

## STEP06 Windows 로컬 — 2026-12-17 (진행 중)

### STEP06-ENV-01: 기존 사용자 Gradle 캐시 읽기 실패
- 재현: `gradlew.bat assembleDebug testDebugUnitTest lintDebug assembleDebugAndroidTest`
- 최초 오류: Gradle 8.11.1 Kotlin DSL `metadata.bin` workspace metadata를 읽지 못함. 캐시를 삭제하지 않았다.
- 조치: 임시 `%TEMP%\creatorflow-step06-gradle-home` Gradle 사용자 캐시로 전환하고, 실행에만 JDK17 및 ANDROID_HOME/ANDROID_SDK_ROOT 전달.
- 재검증: Gradle 실행/의존성 구성 정상화. `local.properties`나 전역 환경 설정은 변경하지 않음.

### STEP06-ICON-01: API 31 스플래시 속성 minSdk 오류
- 재현: 첫 Android 빌드 후 lintDebug.
- 최초 오류: `windowSplashScreenBackground` / `windowSplashScreenAnimatedIcon` NewApi(minSdk26).
- 조치: 속성을 values-v31 splash theme로 이동하고 앱 테마 참조를 분리.
- 재검증: 이후 assembleDebug 및 assembleDebugAndroidTest 리소스 링크/패키징 PASS.

### STEP06-ICON-02: adaptive icon resource link 오류
- 재현: 수정한 adaptive/splash XML 빌드.
- 최초 오류: `mipmap/ic_launcher` 누락 및 점 표기 style 이름 해석 오류.
- 조치: splash 전용 style 이름으로 변경하고 Android adaptive icon은 mipmap-anydpi-v26로 배치.
- 재검증: assembleDebug PASS, code4 review APK 생성.

### STEP06-LINT-01: 최신 환경 Lint 버전 권고 및 아이콘 항목
- 재현: lintDebug.
- 최초 66 errors/0 warnings. API31 splash 리소스, adaptive icon 링크 경로, 미사용/SDK 항목을 수정 후 현재 35 errors/0 warnings.
- 남은 진단은 Android Gradle Plugin/AndroidX 최신 버전 권고와 MonochromeLauncherIcon 1건. AGP 8.9.3 호환 패치(Wrapper8.11.1/API35)를 빌드 검증했지만 권고 총수는 35로 남았다.
- 사용자 원본 색상/디자인 보존과 compileSdk35 제약에 맞지 않는 monochrome·compileSdk36.1 이상 의존성은 임의 도입하지 않았다. `lintDebug` 비활성화나 baseline/Suppress는 적용하지 않았다. 원본/현재 리포트는 app/build/reports/lint-results-debug.txt.

### STEP06-ANDROIDTEST-01: Android17 Espresso InputManager 호환
- 첫 61개 실행에서 Espresso3.6.1의 `NoSuchMethodException android.hardware.input.InputManager.getInstance`로 테스트 10개 실패.
- AndroidX JUnit1.3.0 / Runner1.7.0 / Core1.7.0 / Espresso3.7.0으로 갱신. 재실행에서 위 런타임 오류는 사라지고 61개 중 55 PASS/6 FAIL.
- 실제 실패 6건 중 OCR 다이얼로그 직접 `performClick` 2건은 UI 입력을 통하지 않아 화면 전환 동기화가 안 됨. 테스트를 Espresso `click()`으로 바꾸고 단일 OCR 진입 테스트 Galaxy S25+ PASS.
- 수동 metric 테스트에서 DateFormat.SHORT가 2016년을 `16. 12. 17.`로 만들어 날짜 피커가 16년으로 파싱. 4자리 연도 입력으로 수정.
- 빈 제목 저장 테스트에서 오류 안내가 화면 밖에 남음. 검증 실패 시 첫 필드로 포커스/스크롤 추가.
- 저장 완료 스낵바 동안 하단 탭 클릭이 가려질 수 있어 계측에서 실제 종료까지 기다리도록 보강. ACTION_SEND 테스트의 불필요한 NEW_TASK 플래그를 제거.
- 후속 등록 흐름은 저장까지 수행됐고, 수동 UI 세션에서 남아 있던 같은 앱 이전 Activity와 현재 Activity의 중복 search ID 때문에 Espresso가 모호하다고 보고. 포커스가 있는 DecorView로 범위를 제한하는 사용자 정의 RootMatcher 추가, 컴파일 PASS/실기기 재검증 대기.
- 10개 묶음 재실행은 Samsung Pass 전체 화면 credential save overlay가 포커스를 가로채 9개가 RootViewWithoutFocus로 실패. QA 패키지에도 앱별 저장 제안을 차단한 후 USB가 연결 종료되어 전체 재검증하지 못함. 해당 실패는 제품 기능 실패로 집계하지 않는다.

### STEP06-ANDROIDTEST-02: 실제 목록 헤더 변경 중 중복 View와 선택자 모호성
- Galaxy S25+에서 콘텐츠 등록·검색까지 진행된 뒤 Espresso가 동일 `search` ID를 두 개 발견했다. RecyclerView 계층에서 StateFlow가 목록 헤더를 갱신할 때 change animation이 구 헤더를 잠시 남기는 것이 원인이었다.
- `ContentListFragment`에서 해당 목록의 SimpleItemAnimator change animation을 끄고, 계측은 검색 입력의 window-focus 및 카드 `content_title` ID를 특정하도록 수정했다.
- 같은 기기의 등록→검색→상세→체크리스트→편집→삭제 시나리오 1개 재실행 PASS.

### STEP06-ANDROIDTEST-03: 회전 테스트 DialogFragment 관리자 오지정
- Activity 재생성 후 검증 코드가 `metric-editor`를 Activity supportFragmentManager에서 찾지 못했다. 제품 다이얼로그는 GrowthInsightsFragment의 `parentFragmentManager`, 즉 NavHost childFragmentManager에 등록된다.
- 앱 동작 결함이 아니라 테스트가 잘못된 FragmentManager를 조회한 문제였다. 테스트를 NavHost childFragmentManager에서 찾고 DialogFragment 창의 metric_value를 읽도록 수정했다.
- Galaxy S25+ 단일 `metricDraftSurvivesActivityRecreationWithoutWriting` 재검증 PASS; 데이터 저장은 하지 않았다.

### STEP06-ANDROIDTEST-04: 파일 URI Intent 검사 시나리오 종료 문제
- ActivityScenario에서 ACTION_SEND/`file://` intent의 OCR UI 비표시 확인은 통과했으나 Android17 Activity 종료 단계에서 scenario close가 실패했다. 새 Task/수동 종료도 계측 runner의 RESUMED 상태 관리와 충돌했다.
- 수신 URI 추출·허용 정책을 `incomingImageUris` 함수로 분리하고 실제 MainActivity와 instrumentation이 같은 함수를 쓰도록 했다. Activity lifecycle을 우회하지 않고 `file://`가 결과 목록에서 제외되는지 확인한다.
- 새 검증 단일 계측 PASS. 기존 UI 공유 메뉴/사진 Picker의 실기기 end-to-end 검증은 별도 NOT RUN이다.

### STEP06-ADB-02: Samsung USB transport 간헐 종료
- Galaxy S25+가 `R3CY10R9D7V`로 잠시 연결된 뒤 Gradle 설치/UTP 시작 시 `device not found`로 사라지는 현상이 반복됐다. `adb devices -l`은 연결 때만 PASS한다.
- 사용자는 USB 우선 재시도를 선택했다. 케이블 재연결/화면 잠금 해제/RSA 허용 후 단일 테스트는 실행됐으나, 최신 61개 전체 실행은 APK 설치 직전 0 tests로 끝났다.
- 기기 설치·실행, 사용자 데이터 삭제/앱 제거는 하지 않았다. 실제 캡처 OCR, 아이콘 One UI 확인 및 최종 전체 계측은 USB 안정 연결 후 재실행한다.

### STEP06-OCR-01: 본문 조회수가 댓글 후보에 잘못 연결됨
- 재현: Galaxy S25+의 실제 YouTube Studio 화면 캡처를 공유 Intent로 반입해 bundled ML Kit 및 StatisticsParser 실행.
- 관측: 파서의 세로 근접 범위가 `max(120, 이미지 높이/8)`여서 본문 콘텐츠의 조회수가 댓글 레이블과 연결될 수 있었다. 결과 확인 화면에서 지표/원문 불일치를 발견했고 저장은 하지 않았다.
- 수정: 다른 줄에서 값을 찾을 때 허용 세로 거리를 `max(100, 이미지 높이/24)`로 축소. 화면 근거가 없는 먼 수치는 자동 연결하지 않고 확인 필요로 남긴다. 기존 인접 좌표 연결 테스트는 유지하고 원거리 오연결 회귀 테스트를 추가했다.
- 재검증: `testDebugUnitTest --tests com.jimin.creatorflow.OcrStatisticsParserTest` PASS; 전체 JVM190 PASS; 동일 캡처를 실기기에서 재처리해 해당 지표 오연결이 제거된 것을 확인; Android 계측61 PASS. 대조하지 못한 누락 값은 성공/정확도로 집계하지 않았다.
- 한계: 댓글·구독자 수치와 날짜 확인/수정·실제 Room 저장은 수행하지 않았다. 더 다양한 한국어/영어 계정 캡처가 필요하다.

### STEP06B-UI-01: 성장 차트/필터 계측 선택자와 스크롤
- 새 그래프가 긴 스크롤 헤더 아래 있어 Espresso의 즉시 표시 검사에서 off-screen으로 실패했다. 동적 chip label은 범례/상세 항목과 중복되어 텍스트만으로 선택하면 ambiguous view가 발생했다.
- 검증 코드를 실제 ViewBinding 헤더와 ChipGroup tag 기준으로 바꾸어 중복 선택을 피했다. 제품 동작 수정이나 사용자 데이터 변경은 없었다.
- Galaxy S25+의 단독 V2 UI 테스트 PASS 후 전체 계측 64개 PASS.

### STEP06B-LINT-01: 대비 토큰 및 draw allocation
- 최초 V2 palette에서 밝은 오렌지 글자와 연한 surface 조합의 작은 텍스트 대비가 WCAG 4.5:1에 못 미쳤다. 브랜드 오렌지는 유지하고 작은 텍스트 전용 cf_primary_text를 분리했으며 대조 테스트 PASS.
- 채널 dash path는 매 draw 때 만들지 않고 View 생성 시 재사용했다. 새 문자열을 resource placeholder로 옮기고 미사용 리소스를 정리했다.
- adaptive icon에 monochrome layer를 추가해 해당 진단을 해결했다.
- 최종 lintDebug 34 errors/0 warnings는 AndroidGradlePluginVersion2 및 GradleDependency32 최신화 권고만 남는다. Lint 비활성화/baseline/Suppress는 사용하지 않았다.

### STEP06B-DEVICE-01: 계측 후 전용 QA 패키지 미검출
- 최종 64개 connected 계측 완료 직후 package 목록에서 기본 앱과 .review는 보였으나 .review.step06은 보이지 않았다. 실행자가 adb uninstall 또는 pm clear를 수행하지 않았다.
- 데이터 보존 여부를 확인할 수 없어 해당 QA 패키지의 이전 앱 데이터를 보존했다고 주장하지 않는다. 승인된 최종 app-step06.apk를 별도 패키지로 다시 설치하고 런처 실행했다. 기본 앱 및 원래 .review 패키지는 그대로 남아 있다.
- 설치 이후 version/실행은 재확인한다. 원래 QA 패키지 데이터 복원은 NOT RUN.

### STEP06C-BUILD-01: 로컬 Gradle Kotlin DSL 캐시 메타데이터 누락
- 재현: JDK 17(`17.0.12`), Gradle Wrapper `8.11.1`에서 `assembleDebug testDebugUnitTest` 실행.
- 관측: 프로젝트 컴파일 전 `C:\Users\USER\.gradle\caches\8.11.1\kotlin-dsl\accessors\6e47efd2d05473a7a0e153180c3d67e9\metadata.bin`을 찾지 못해 설정 단계에서 종료된다. 접근자 캐시 이름 변경 및 복구 후 재생성을 시도했으나 동일 오류가 재현됐다. 캐시 파일은 삭제하지 않았다. 코드 컴파일/테스트 실패가 아니다.
- 확인: Android Build Tools 35.0.0 `aapt2 compile --dir app/src/main/res`는 PASS. 현재 ADB는 `could not read ok from ADB Server`로 서버 시작에 실패한다.
- 영향: APK 빌드 및 JVM 테스트 실행 0개, 새 아이콘의 S25+ One UI 설치/육안 확인 NOT RUN.
- 다음 조치: Gradle 캐시 접근자/Wrapper 실행 환경 복구 후 APK·JVM 테스트 및 연결 기기 검증을 재실행한다.

### STEP06C-UI-01: 보관함 실제 발행일 필터 컴파일 오류
- 재현: 격리된 Gradle 홈/SDK 환경에서 `assembleDebug testDebugUnitTest` 수행.
- 관측: `ContentListFragment.kt`에서 publication filter 칩 값의 nullable generic과 `MaterialDatePicker`의 Pair 타입이 Kotlin 컴파일 오류로 보고됐다.
- 수정: 선택 값은 null일 때 무시하도록 처리하고 사용자 지정 기간 선택을 `androidx.core.util.Pair`로 전달했다. 실제 날짜 비교는 `publishedAt.toLocalDate()`만 사용한다.
- 재검증: 수정 뒤 전체 APK/JVM 회귀를 다시 실행 중이며 완료 결과를 아래 갱신한다.

### STEP06C-UI-02: 디자인 토큰 XML 속성 값 오류
- 재현: 시안의 중간 굵기를 navigation text style에 추가한 뒤 `processDebugResources` 실행.
- 관측: Android resource linker에서 `android:textStyle=medium`은 유효한 flag가 아니라고 실패했다.
- 수정: 플랫폼이 허용하는 `textStyle` flag만 사용하고 500 weight 문자열을 제거했다.
- 재검증: 수정 후 assemble/JVM 회귀를 다시 실행한다.

### STEP06C-UI-03: 대비 단위 테스트가 제거된 palette alias 참조
- 재현: 팔레트의 미사용 `cf_violet` alias 제거 뒤 `testDebugUnitTest` 실행.
- 관측: `DesignContrastTest`에서 alias를 찾지 못해 `NoSuchElementException`이 발생했다.
- 수정: 테스트를 현재 실제로 쓰는 charcoal/olive 토큰 `cf_primary_dark` 및 `cf_secondary`에 맞추었다. 대비 계산과 임계치는 그대로 유지했다.
- 재검증: 최신 JVM 전체 테스트를 재실행한다.

### STEP06C-DEVICE-01: 계측 이후 STEP06 QA 패키지 미검출
- 실행: `connectedStep06AndroidTest` Galaxy S25+ 실행 결과 PASS 64/64, skip0.
- 관측: 테스트 명령 직후 `pm list packages com.jimin.creatorflow`에서 기본 패키지와 `.review`만 보이고 `.review.step06`은 보이지 않았다. 실행자가 uninstall/pm clear를 호출하지 않았고, 기본 앱과 `.review`는 계속 설치 상태다.
- 영향: QA 앱의 비교용 샘플 데이터는 현재 읽을 수 없다. BEFORE PNG는 유지되어 있다. 실제 사용자 앱 패키지/데이터 삭제는 관측되지 않았으나 QA 앱 사용자 데이터 보존 여부는 주장하지 않는다.
- 조치: 최종 회귀 뒤 QA APK만 별도 설치하고 샘플 생성 액션으로 같은 내용/상태의 비교 데이터를 복원한다. 이후 추가 계측을 수행하지 않고 AFTER 캡처를 마무리한다.

### STEP06C-UI-04: 성장 기간 선택 필터가 화면 밖으로 잘림
- 재현: Galaxy S25+ / Android17, 앱 글자 확대 상태에서 성장 인사이트 상단 필터 확인.
- 관측: 7/30/90일 chip과 사용자 지정 기간 버튼을 같은 행에 두어 사용자 지정 버튼 라벨이 화면 경계에서 잘렸다.
- 수정: 기간 chip은 가로 스크롤에 두고 사용자 지정 기간 액션은 아래 전체 너비 행으로 분리했다.
- 재검증: 실제 화면에서 가로 스크롤 chip을 확인했다. 최종 화면은 `AFTER/05_growth_final.png`에 저장할 예정이며 전체 계측 64/64 PASS.

### STEP06C-UI-05: 동적 성장 채널 요약 텍스트 너비 초과
- 재현: 같은 기기 확대 글자 설정, 저장 기록이 없을 때 각 채널 설명 문구 표시.
- 관측: 코드에서 생성한 TextView에 부모 폭이 지정되지 않아 intrinsic width가 화면 밖으로 넘었다.
- 수정: 동적으로 추가하는 요약/기준/빈 상태 TextView에 match-parent 폭과 wrap-content 높이를 지정해 줄바꿈한다.
- 재검증: 최신 전체 JVM201 PASS, Galaxy 계측64 PASS. 최종 growth 캡처는 수정 화면으로 교체하지 않고 새 파일로 추가한다.

### STEP06C-UI-06: 하단 메뉴 배경이 시안보다 착색됨
- 재현: Galaxy S25+에서 신규 하단 메뉴 확인.
- 관측: Material3 기본 surface tint가 메뉴 전체를 연한 오렌지로 보여 시안의 흰 바/선택 항목만 활성 색 표시와 달랐다.
- 수정: BottomNavigationView 배경을 흰색으로 고정하고 활성 indicator 색은 선택 항목에만 남겼다. 가운데 추가 아이콘은 전체 icon tint를 제거해 주황색 더하기 심벌을 보존했다.
- 재검증: 실제 캡처 `AFTER/workflows/latest_home_nav_white_final.png`, 최신 전체 계측64 PASS.

### STEP06C-TEST-01: OCR 대화상자 Activity 재생성 UI 테스트의 일시 실패
- 재현: Galaxy 전체 계측에서 `emptyOcrDialogSurvivesActivityRecreation` 1회가 `ocr_status` view를 찾지 못했다. 해당 실행 전체64 중63 PASS/1 FAIL.
- 확인: 이 테스트 클래스 3개만 다시 실행했을 때 3/3 PASS. 최종 UI 변경 후 전체 계측64/64 PASS, 실패0/오류0/skip0.
- 조치: 제품 오류가 반복 확인되지 않아 테스트를 삭제/비활성화하거나 동작을 임의 변경하지 않았다. 첫 실패와 재검증을 함께 기록한다.

### STEP06C-LINT-01: 기존 의존성 advisory 잔존
- 재현: 최종 `lintDebug` 실행.
- 결과: 34 errors / 0 warnings. `AndroidGradlePluginVersion` 2건, `GradleDependency` 32건; 신규 Kotlin/XML/리소스 진단 없음.
- 원인/결정: AGP9.5.3은 고정 Gradle Wrapper8.11.1과 맞지 않고 Core1.20.0은 compileSdk36.1을 요구한다. 호환성 확인 없는 업그레이드는 보류한다.
- 정책: Lint 비활성화, baseline, 무분별한 Suppress 미사용.


## STEP06-D 실제 발생 오류

샌드박스에서 Gradle 데몬 연결 실패 후 승인된 로컬 빌드 실행으로 해결. 달력 버튼 구조 변경 후 기존 계측 코드의 dayButton.text 참조가 컴파일 실패해 dayWeekday/dayNumber 검증으로 수정했고 계측 APK 컴파일 성공. 첫 캡처는 잠금 화면이므로 정상 홈 증빙 아님.


### STEP06-D 홈 진입 충돌 — 원인 확인 및 수정

16:19 이후 QA 패키지 main 충돌 로그에서 IllegalArgumentException: All sub adapters must have stable ids를 확인했다. 신규 HomeTimelineAdapter가 ISOLATED_STABLE_IDS ConcatAdapter에 연결되는데 stable ID를 선언하지 않은 구현 결함이다. 사용자 캐시 삭제가 원인이라고 판단할 근거는 없다. adapter에 setHasStableIds(true), 실제 콘텐츠 id 기반 getItemId, 빈 목록 복원 정책을 구현했다. 재빌드·실기기 재검증 진행 중이다.

첫 D Lint 실행 52 errors/0 warnings: 기존 버전 권고 34 + UI 교체 후 미사용 리소스 16 + root ripple Overdraw 1 + 숫자 지역화 1. 새 미사용 리소스는 실제 정리·토큰 재사용, ripple은 foreground, 날짜 숫자는 형식 리소스로 수정했다. 버전 업데이트·Lint Suppress·비활성화는 하지 않았다. 후속 결과 확인 대기.


### STEP06-D 최종 재검증 — 2026-12-18

최종 STEP06-D: assembleDebug/assembleStep06/assembleStep06AndroidTest PASS, JVM 201 PASS, Galaxy S25+ 계측 64 PASS (failure/error/skip 0). Lint FAIL 34 errors/0 warnings는 기존 버전 권고 32+2이며 신규 UI Lint 18건은 수정했다. QA APK SHA-256 31F62CB72D8410B7931B3D0A0C17F719C5F5C03482767EDB1A58A21A8C2AA68F. 실기기 정상 실행과 기존 QA 3개 유지, 오늘 일정 저장 후 홈 갱신·7열을 확인했다. 기본 앱/기존 검토 앱/QA 패키지 모두 존재. 수정 상세·캡처·제한은 STEP06D_DESIGN_CORRECTION_REPORT.md 참조. 원격 Push/Merge 없음.

## STEP06-F 최종 검증 이슈 — 2026-12-19

- 최종 캡처 검수에서 성장/설정 이름의 PNG 두 장에 등록 폼이 들어간 것을 발견했습니다. 실기기 앱을 다시 시작해 성장 및 설정 탭을 각각 열고 캡처를 교체했습니다. 잘못된 이미지 버전은 제출 자료에 포함하지 않았습니다.
- 접근성 큰 글자 상태에서 성장 기간 필터 마지막 항목이 처음에는 화면 밖으로 보였습니다. 실제 가로 스와이프로 `기간 선택`에 접근 가능함을 확인하고 중간 캡처에 남겼습니다. 채널별 안내 문구는 글자가 큰 경우 한 줄이 화면 끝에서 길게 보일 수 있으므로 보조적으로 확인할 필요가 있습니다.
- 알림 수신 검증에서 Android 앱 정보에 PostCabinet QA 알림이 차단 상태임을 확인했습니다. 시스템 권한을 변경하지 않고 실제 알림 수신은 NOT RUN 처리했습니다.
- `lintDebug` 34 errors / 0 warnings. 2건의 AGP 권고와 32건의 GradleDependency 권고가 동일한 버전 선언에 대해 중복 보고되었습니다. 프로젝트는 Gradle Wrapper 8.11.1, compile/target SDK 35와 결합되어 있으므로 검증하지 않은 AGP/라이브러리 버전 변경이나 lint 억제를 하지 않았습니다. 자세한 진단은 빌드 리포트에 보존했습니다.
- 실계정 OCR, 미디어 및 외부 공유는 해당 파일 또는 권한/조건이 없어서 미실행입니다. 임의의 데이터로 대체하지 않았습니다.


## 2026-12-19 — STEP06-H 재개 환경 제한 및 최종 재검증

- 에뮬레이터: Android Emulator 36.4.9.0 / API 35 / WHPX는 사용 가능했지만, 전용 AVD가 userdata 7,372.80MB를 요구했습니다. 경로 여유 약 4,008.71MB로 부팅에 실패했습니다. 기존 AVD나 사용자 파일은 삭제하지 않았습니다.
- Gradle 캐시: Kotlin DSL accessors metadata.bin 누락. 폴더를 삭제하지 않고 .bak-step06h-20261219로 격리했습니다.
- JDK 17.0.12, Gradle 8.11.1, Android SDK 경로를 확인했습니다. 첫 태스크는 cache metadata 문제, 오프라인 재실행은 SDK 환경변수 누락, 이후 온라인 재실행에서 assembleDebug 및 testDebugUnitTest는 UP-TO-DATE, JVM XML 기준 202 PASS, lintDebug는 34 errors / 0 warnings로 종료했습니다.
- Lint 34건은 AGP 버전 권고 1건, GradleDependency 업데이트 권고 33건입니다. 버전 호환성 검증 없이 올리거나 lint를 억제하지 않았습니다.
- 마지막 격리 ADB 5038 조회는 기기 없음. 사용자 지침대로 USB 환경 복구를 반복하지 않았습니다.
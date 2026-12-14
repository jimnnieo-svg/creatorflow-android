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

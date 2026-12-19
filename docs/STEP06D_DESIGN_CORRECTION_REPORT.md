# STEP06-D 디자인 정합성 수정 보고서

작성일: 2026-12-18. 상태: 디자인 교정 구현 및 주요 화면 검수 완료, Lint FAIL 및 아래 미완료 항목 유지. 기존 STEP06-C ZIP 작업은 사용자 요청으로 종료했다.

## 1. STEP06-C와 V2 원본 시안의 차이

전달 ZIP의 HTML 소스, 홈 PNG 및 최종 수정 프롬프트를 직접 확인했다. 기존 홈은 글자 배율에 따라 주간 달력을 4+3으로 나누고 각 날짜에 예정/완료 숫자를 표시했다. 큰 달력 표면과 중복 브랜드 문구로 실제 콘텐츠가 화면 아래로 밀렸다. 등록 화면은 플랫폼 선택보다 대형 빈 미디어가 먼저 표시됐고, 상세 화면은 미디어가 없어도 비활성 재생 영역을 차지했다.

## 2. 실제 수정한 파일

- HomeFragment.kt, item_home_header.xml: 날짜/오늘의 작업/동일 너비 요약 카드/주간 날짜/발행 일정 순서. 중복 브랜드·날짜 범위·0/0 제거.
- item_week_day.xml, WeekCalendarLayout.kt, bg_calendar_*.xml: 요일·날짜·일정 점 분리. 336dp 이상 가용 너비에서 보통 및 2배 이하 글자 배율에 7열. 극단적인 글자 확대·좁은 너비는 접근 가능한 여러 줄 대안. 시스템 글자 배율은 변경하지 않았다.
- HomeTimelineAdapter.kt, item_home_timeline.xml: 실제 Repository 콘텐츠를 시간순으로 표시. 68dp 썸네일, 제목·플랫폼·진행률, 지연 경고·상태 점. 공유 ContentAdapter와 분리.
- MainActivity.kt: 홈 툴바에 단일 PostCabinet 워드마크.
- fragment_content_add.xml, ContentAddFragment.kt: 플랫폼/유형을 미디어 앞에 배치. 빈 미디어 110dp, 첨부 시 기존 192dp 미리보기 유지.
- item_detail_header.xml, ContentDetailFragment.kt: 빈 미디어 스테이지와 사용할 수 없는 재생·갤러리 버튼 숨김. 실제 사진·영상 기능 유지.
- item_content.xml, item_library_header.xml: 중복 브랜드 제거, 72dp 썸네일, 제목 2줄. 필터 및 publishedAt 조회 로직 유지.
- item_growth_header.xml, GrowthInsightsFragment.kt: 채널·기간 필터 우선 배치, OCR 행동은 성과 요약 인접 유지. 사용자 지정 기간 버튼은 해당 기간에서만 상세 날짜 표시. 계산·Room·OCR 엔진은 변경하지 않았다.
- item_settings_header.xml, item_channel.xml, dimens.xml, strings.xml: 대형 브랜드 배너/채널 카드 대신 간결한 표면·구분선, 줄 간격 축소.
- Step04UiRegressionTest.kt: 새로운 날짜 구성에 맞게 기존 검사를 보강. 412dp에서 동일 줄 및 48dp 터치 영역 검증.

## 3. 화면별 수정 전후 비교

기존 BEFORE 및 STEP06-C 캡처는 수정하지 않았다. STEP06-D 6개 주요 화면을 직접 열어 검수했다. 홈은 7열·오늘 테두리·빈 일정 및 저장 후 타임라인을 확인했다. 등록은 채널/유형 우선 배치, 상세는 빈 미디어 영역 숨김, 설정은 구분선 표시를 확인했다. 성장은 선택지가 하나인 지표 필터 숨김·안내를 그래프 아래로 이동·OCR/수동 액션을 한 줄 배치해 보정했고 05_growth_final.png에서 확인했다. HTML에 포함된 예시 통계·일정은 실제 데이터로 사용하지 않았다.

## 4. 실제 캡처 파일과 검수 결과

검수 보드: [STEP06D_DESIGN_COMPARISON.html](STEP06D_DESIGN_COMPARISON.html). 원본 디자인 PNG는 시안이며 실기기 화면과 명확하게 구분했다.

| 실제 파일 (docs/SCREENSHOTS/STEP06/STEP06D/) | 검수 내용 |
|---|---|
| 01_home_final.png | 최종 홈. 한 줄 7열·일정 점·동일 크기 카드·18:00 QA 타임라인 |
| 01_home_fixed.png | 일정이 없는 중간 홈 |
| 02_library.png | QA 샘플 3개, 기존 검색·탭·필터 유지 |
| 02_filter_sheet.png | 복합 필터 정상 표시 |
| 02_publication_history_empty.png | 실제 발행 기록 0개. 예정 샘플을 발행 이력으로 처리하지 않음 |
| 03_editor.png | 플랫폼/유형이 먼저인 등록 폼 |
| 04_detail.png | 빈 미디어의 비활성 재생 영역 제거 |
| 05_growth_final.png | 압축된 필터·OCR 행동·실제 미기록 안내 |
| 05_growth_chart_empty.png | 기록이 없을 때 그래프를 생성하지 않음 |
| 06_settings.png | 반복 카드 대신 구분선, 로컬 관리 안내 |

등록·상세·설정은 후속 홈/성장 보정에 영향이 없는 이전 D 실행 캡처다. 전체 상세 촬영 이력과 실패 촬영은 CAPTURE_INDEX.md에 기록했다.


설치 후 최초 촬영은 기기의 충전/잠금 화면이었다. 이후 사용자 실행 실패 제보에서 새 타임라인 stable ID 누락에 의한 시작 충돌을 확인해 수정했다. 캐시 삭제가 원인이라는 근거는 없다. 정상 앱 캡처가 아니며 홈 검증 성공으로 처리하지 않는다. 시작 충돌 수정 후 01_home_fixed.png, 02_library.png, 03_editor.png, 04_detail.png, 05_growth.png, 06_settings.png를 실제 확인했다. QA 샘플의 일정을 오늘 18:00으로 지정해 01_home_timeline.png에서 요약·일정 점·타임라인 자동 갱신을 확인했다. 실패 촬영은 CAPTURE_INDEX.md에 구분했다.

## 5. 빌드 및 테스트 결과

- assembleDebug / assembleStep06: PASS.
- testDebugUnitTest: 초기 201 PASS → 미사용 색 토큰 정리 후 대비 검사 1 FAIL → 실제 사용 중인 선택 날짜 배경 토큰을 검사하도록 갱신 → 201 PASS / failures 0 / errors 0 / skipped 0.
- assembleStep06AndroidTest: 초기에는 이전 날짜 버튼 text 참조로 컴파일 실패. 새 날짜 구조를 검증하도록 수정 후 컴파일 PASS.
- lintDebug: 1차 FAIL 52 errors / 0 warnings → 신규 미사용 리소스/Overdraw/숫자 지역화 18건 수정 → 재검증 FAIL 34 errors / 0 warnings. 남은 34건은 기존 GradleDependency 32건 및 AndroidGradlePluginVersion 2건이다. 검사 비활성화·Suppress·의존성 일괄 변경 없음.
- Galaxy S25+ connectedStep06AndroidTest: 최종 수정본 PASS 64 / failures 0 / errors 0 / skipped 0. APK 유지 옵션 적용. connected/step06 결과만 집계했으며 과거 debug/flavors/step06 결과는 합산하지 않았다.

## 6. 미검증 기능과 제한 사항

주요 화면 시각 검수와 QA 샘플 일정 저장·홈 갱신은 실제 실행했다. OCR/미디어/알림의 수동 전체 흐름은 NOT RUN. 보관함의 갤러리/리스트 전환은 현재 미구현이며 버튼을 만들어 완성으로 표시하지 않았다. 기존 필터·실제 발행일 조회는 보존했다. 실제 발행 데이터가 있는 날짜별 이력·OCR/미디어 전체 수동 흐름과 실제 데이터 Migration의 수동 검수는 NOT RUN이며, 계측 테스트 성공과 구별한다. 추가 Room 스키마 변경이나 destructive migration은 없다. 앱 정상 실행 및 기존 QA 콘텐츠 3개 표시를 확인했다.

## 7. 최종 QA APK 및 SHA-256

현재 설치된 수정 APK: app/build/outputs/apk/step06/app-step06.apk

SHA-256: 31F62CB72D8410B7931B3D0A0C17F719C5F5C03482767EDB1A58A21A8C2AA68F

크기: 56418283 bytes. 초기 1491E3F1 빌드는 시작 충돌이 있어 최종본이 아니다.

QA 패키지 com.jimin.creatorflow.review.step06에 adb install -r 성공. 원래 앱·검토 앱 삭제나 데이터 초기화 명령은 실행하지 않았다. 이전 APK는 app/build/step06d-private-captures/step06c-reference-app.apk에 보존했다. 마지막 수정본을 계측 러너가 설치한 뒤 MainActivity COLD 실행 성공, 실제 홈 전면 표시와 현재 프로세스 crash 버퍼에 신규 충돌이 없음을 확인했다. 최종 디자인 승인은 사용자 검토 후 결정한다.

## 8. Git 상태

feature/step06-final-qa에서 기존 변경 위에 이어서 수정했다. 원격 Push·Merge는 실행하지 않았다. 기존 사용자 변경을 reset하지 않았다.

# STEP06-B — 성장 인사이트 V2

작성일: 2026-12-18 (Asia/Seoul)  
브랜치: `feature/step06-final-qa`  
범위: XML/ViewBinding 기반 성장 인사이트 비교 대시보드. 외부 API와 DB schema 변경 없음.

## 구현

- 기존 Home 집계와 성장 기록 테이블을 유지하고, 대시보드에 별도 순수 계산 모델을 추가했다.
- YouTube `#D83232`, Instagram `#C13879`, Naver Blog `#16834D`를 그래프·범례·채널별 값에 사용했다. 공통 오렌지 `#FF612E`와 딥 올리브 `#4D5925`는 유지했다.
- 실제 수치/성장률, 전체·채널별 조회수, 7/30/90일·사용자 기간, 저장된 측정 기준/기간을 선택한다.
- 다중 선 그래프에 채널별 선 패턴과 포인트 모양, 날짜 축, 범례 토글, 날짜 선택을 추가했다.
- 성장률은 선택 기간 첫 저장값을 기준으로 `(값−기준)/기준×100` 계산한다. 기준값이 0이거나 기록이 없으면 값이 없다고 안내한다.
- 미기록 날짜를 0으로 보충하지 않는다. 같은 날짜 중복 기록은 합산하지 않고 최신 수정본 하나를 쓴다. 세 채널 조회수 합계는 같은 날짜에 동일한 조회수 기준이 모두 있을 때만 표시한다.
- 채널별 구독자/팔로워/이웃/도달/방문자/시청시간은 독립 지표로 보인다. 서로 다른 지표 및 기간을 합산하지 않는다.
- OCR 캡처 등록을 주요 버튼으로 유지하고 수동 입력을 보조 액션으로 둔다. 기록 이력에서 수정을 지원하며 출처/측정 기준/기간을 보존하는 Room revision transaction과 오래된 편집 충돌을 보호한다.
- 브랜드 오렌지는 유지하고 작은 텍스트 대비를 전용 진한 오렌지 텍스트 토큰으로 분리했다. Adaptive Icon에 기존 컬러 foreground와 Android monochrome layer를 제공한다.

## 검증 결과

| 검증 | 결과 |
|---|---|
| `assembleDebug` | PASS |
| JVM 단위 테스트 | PASS 199 / 실패 0 / 오류 0 / skip 0 |
| Galaxy S25+ (SM-S936N, Android 17) Android 계측 | PASS 64 / 실패 0 / 오류 0 / skip 0 |
| V2 계산 | 날짜 누락, 중복 레코드, 전체 합계 조건, 성장률 기준, 사용자 기간, 기간 길이, 채널 지표 분리 테스트 |
| V2 UI | 채널·기간·비교 모드 변경, metric 선택, 범례 표시/숨김을 실기기 테스트 |
| Room revision | OCR 기간 데이터 수정 시 출처/구간 보존 및 stale revision 차단 계측 |
| DB schema | 변경 없음. Migration 추가 불필요 |
| `lintDebug` | FAIL 34 errors / 0 warnings. AGP 최신화 권고 2건과 GradleDependency 최신화 권고 32건. V2 소스/리소스 진단 및 monochrome 진단은 남지 않음 |

Lint의 34개는 프로젝트가 고정한 AGP 8.9.3 및 Version Catalog 라이브러리 버전보다 최신 버전이 있다는 도구 권고다. V2에서 새 라이브러리 버전을 올리지 않았다. Lint 비활성화, baseline, 개별 Suppress는 적용하지 않았다.

## 설치와 데이터 보호

테스트 APK는 별도 `com.jimin.creatorflow.review.step06` 패키지다. 계측 전 기존 QA APK와 새 APK의 인증서 SHA-256 일치를 확인했다. 전체 계측 종료 후 패키지 목록에 QA 패키지가 보이지 않아 최종 APK를 다시 설치하고 실행했다. 계측 도구가 제거했는지 또는 이전 QA 데이터가 유지되는지는 확인할 수 없다. 별도 삭제/초기화 명령은 실행하지 않았다. 기본 패키지와 `.review`는 계측 전후 설치 상태가 유지됐다.

- APK: `app/build/outputs/apk/step06/app-step06.apk`
- versionCode 4, `0.5.0-step06-qa`
- 크기: 56,429,887 bytes
- SHA-256: `F55EAFFC6655BA90676080BE9E050861C2D12989076C2F8FD7BE533C9C352401`

## NOT RUN

- 실제 YouTube/Instagram/Naver OCR 캡처 인식 및 OCR 결과 수정·저장 후 홈/그래프 실데이터 갱신은 이번 V2 실행에서 수행하지 않았다.
- One UI에서 새 monochrome 테마 아이콘 육안 검사, 전체 성능/ANR 스트레스는 NOT RUN.
- YouTube/Instagram 외부 API, 자동 수집/게시 등은 구현하지 않았다.

이 작업은 로컬 브랜치에만 있다. 원격 Push, PR, main 병합은 수행하지 않았다.

# STEP05 OCR 실제 구현과 검증 경계

2026-12-17 Asia/Seoul. 최신 main9e1676c → feature/step05-ocr. 원격 작업/STEP06 미실행.
구현·빌드·JVM/호스트 검증과 실제 Android 엔진 실행을 구분한다. 실제 엔진/캡처 정확도는 NOT RUN.

## 수집·인식·해석·저장 분리

- `PerformanceCollector<Input,Output>`: 출처를 가진 수집 계층. 쓰기 권한 없음. 향후 API는 다른 입력/출력 타입으로 구현할 수 있어 이미지 hash/좌표를 가짜로 만들 필요가 없다.
- `ScreenshotCollector`: 실제 Bitmap/hash → OcrEngine 호출 → StatisticsParser. Product 경로에 fixture/가상 OCR 없음.
- `MlKitOcrEngine`: bundled 한국어/Latin recognizer16.0.1의 실제 process(Task) 호출. 한글이 있는 Korean 결과, 그 외 Latin 결과를 사용한다. 이미지/출력/계정 정보를 로깅하지 않는다.
- `StatisticsParser`/`NumberParser`/`Measurement`/`OcrConflictPolicy`: Android 런타임과 분리한 해석·정규화·검증·중복 의미 규칙.
- `OcrSessionViewModel`: 가져오기/순차 인식/편집/확인 상태. `OcrRepository`: 명시적 확인 이후 한 transaction에서 import+metric+evidence 저장.
- MANUAL은 기존 Repository/수동 창으로 유지. `MetricSource.API`/collectionRef/공통 canonical key는 향후 충돌 방지 경계이며 실제 API 수집·로그인·서버·API 행 생성은 미구현이다.

두 bundled 의존성은 버전 catalog에16.0.1로 고정했다. unbundled Play 모델 다운로드를 요청하지 않는다.
Korean/Latn 모델 asset과 native 라이브러리 포함은 실제 APK에서 검사했다. Gradle/compile35/min26/JDK17 호환 빌드 PASS.
앱 Manifest INTERNET/ACCESS_NETWORK_STATE를 제거했고 합쳐진 APK 권한에도 없다. HTTP/upload/analytics 클라이언트 코드를 추가하지 않았다.
ML Kit가 입력 이미지를 on-device 처리하는 경로이며 실제 네트워크 패킷 관찰·오프라인 엔진 실행은 NOT RUN이다.

## 입력·메모리·개인정보

SAF GetMultipleContents(image/*), ACTION_SEND/ACTION_SEND_MULTIPLE의 content URI만 처리한다.
file/http URI 및 자체 발행 미디어 provider URI는 공유 반입에서 거절하며 전체 갤러리/파일 권한을 요구하지 않는다.
최대8장/각25MB, 스트리밍 SHA-256 복사, bounds/sample decode2048px 최대 변, EXIF8방향 정규화.
앱 내부 `ocr_work`를 사용하고 발행용 media/FileProvider 경로와 분리했다.
원본 갤러리/공유 파일을 수정·삭제하지 않는다. 디스크/접근/형식 오류와 선택 취소를 처리한다.
미리보기/드래그 모서리·중앙 영역/90도 회전/크롭/원본 복원/다시 분석을 제공한다.
원본 bytes hash, 원본/정규화 크기·EXIF·회전/정규화 크롭 trace와 인식 이미지 좌표를 유지한다.
임시 원본/작업 이미지는 성공·명시 취소·Activity ViewModel 해제 때 정리한다.
프로세스가 강제 종료된 고아 파일은 다음 앱 시작 때24시간 이상 지난 항목을 정리한다. 백그라운드24시간 자동 삭제 서비스가 아니다.
이미지는 DB에 저장하지 않고 hash/최소 지표 근거/정정 이력만 저장한다. 전체 인식 텍스트·계정명·개인 이미지·임시 파일은 공개 증빙에 넣지 않는다.

프로세스 전체 recognizer Mutex로 취소/재시도 간 중첩 추론을 방지한다.
ML Kit Task는 즉시 중단되지 않을 수 있다. 현재 이미지 Task 완료까지 bitmap/client를 보존한 뒤 정리하고 다음 이미지는 진행하지 않는다.
회전은 Activity ViewModel/관리형 Dialog/편집 Bundle로 상태 유지. 프로세스 강제 종료 후 미저장 OCR draft 복원은 지원하지 않는다.

## 판별·수치·날짜·불확실성

플랫폼 단서(YouTube/Studio/구독자, Instagram/팔로워, Naver/블로그/이웃)를 조합한다.
공통 조회수만 있거나 상충 플랫폼이면 확인 필요. 채널명은 표시만 하며 계정 인증/기존 채널 자동 변경을 하지 않는다.
영어 label 경계를 검사해 Overview를 Views로 읽지 않는다. 라벨/수치 근접 좌표의 후보가 비슷하면 자동 선택하지 않는다.
COUNT는 쉼표/천·만·억/K/M/B를 BigDecimal로 변환하고 축약은 estimated/raw를 유지한다. 음수는 명시적 audience PERIOD_DELTA만 허용.
COUNT 범위는 기존±9,999,999,999 계약이며 절대 값은0이상. 시청 시간은 정확한 Long milliseconds, 오버플로/모호한2칸 시간은 거절한다.
백분율은 annotation으로 보관/표시하고 절대 COUNT에 넣지 않는다. 단위 없는 소수 COUNT/O↔0/잘린 단위/잘못된 묶음을 조용히 보정하지 않는다.
확인되지 않은 날짜/기간/수치/플랫폼/기준은 빈 값 또는 UNKNOWN이다. 오늘/파일명/mtime/EXIF 시각으로 통계 날짜를 채우지 않는다.
명시 연도 날짜, 영어 month range,7/28/30일·실제 날짜 범위와 포함 일수를 해석한다.
전체 기간과 최근 기간이 상충하거나 audience 보유/순증감이 불명확하면 해당 기준만 확인받는다.
사용자가 종료일을 확인한 상대 기간은 인식된 일수로 시작일을 계산하고 카드에서 최종 확인한다.
원문에 없는 지표를 추가하지 않는다. 실제 엔진이 confidence 수치를 제공하지 않는 경로에서 가짜 정확도/신뢰도 %를 만들지 않는다.

## 확인 UX와 저장

성장 최상위 버튼: 캡처 이미지로 성과 자동 등록. 수동 기록은 보조 액션/실패 대안이다.
선택 후 자동 분석하며 선택한 이미지별 조정/재분석을 제공한다. 초기 선택에 추가 분석 버튼 조작은 필요 없다.
통계 카드는 플랫폼/채널명/지표/실제 원문/정규화 값·단위/추정·백분율/기준/날짜·기간/확인 필요를 표시한다.
편집 창은 미확인 필드만 기본 표시하고 전체 수정은 별도 액션이다. 이미 확인한 값은 재입력하지 않는다.
하나의 이미지에서 명시적으로 확인한 채널/빠진 날짜·기간을 미확인 관련 후보에 반영하고 지표별 의미는 자동 덮어쓰지 않는다.
후보 선택/제외, Loading/가져오기/인식 실패/부분 성공/중복/수정 충돌/저장 실패/성공을 구분한다.
저장 버튼/진행 중 편집/중복 호출을 방어하고 실제 DB transaction 성공 후에만 성공 상태를 표시한다.

원본 SHA UNIQUE로 재등록을 확인한다. 재처리는 기존 import를 재사용한다.
다른 bytes/재압축도 channel+metric+measurementKey UNIQUE와 기존 revision으로 보호한다.
한 batch에 같은 key의 서로 다른 수치가 있으면 마지막 값으로 덮어쓰지 않고 선택/제외를 요구한다.
기존 값/출처/기준·기간/새 값을 보여 주고 PK+updatedAt+value snapshot을 transaction 안에서 재확인한다.
완전히 같은 OCR observation 재처리만 idempotent하며 기존 updatedAt도 바꾸지 않는다.
MANUAL/API/추정 정밀도/날짜/원문 변경은 같은 숫자라도 확인 없이 바꾸지 않는다.
확인한 row가 삭제됐으면 자동 재생성하지 않는다. 이미지 journal/metric/evidence 저장은 전체 성공 또는 rollback이다.

## 홈/성장 의미 분리

CUMULATIVE_SNAPSHOT / POINT_IN_TIME / PERIOD_TOTAL / PERIOD_DELTA, COUNT / DURATION_MS를 분리한다.
null에 의존하지 않는 key SNAPSHOT:date / POINT:date / PERIOD:start:end / DELTA:start:end 사용.
기존 manual4지표 picker 회귀 계약 유지, OCR 지원11지표는 확장 growth picker에 표시한다.
성장 기준·측정 기간 길이 선택은 화면7/30일 관측 필터와 별개다. 기간 통계는 단일 채널/같은 지표/같은 일수로 제한한다.
rolling 기간을 합산하지 않으며 겹치는 기간은 성장률 비교를 하지 않는다. 인접·비중첩 비교 가능한 기간만 변화량/비율 계산.
기간 chart는 관측 종료일의 독립 점으로 표시하며 누락 일별 값·연결 면적을 만들지 않는다.
누적 차트의 실제 날짜/누락 segment, 음수 축, 시간 형식/큰 값/0/빈 데이터·추정 표시를 처리한다.
Room Flow가 홈/성장에 연결되며 홈 hero는 최근 기록의 채널/지표/기준/날짜를 명시한다. 예시 성과는 생성하지 않는다.

실제 UI·TalkBack·작은 화면/큰 글자·메모리·추론 성능·플랫폼별 실캡처 정확도는 STEP06 검증 대상이다.

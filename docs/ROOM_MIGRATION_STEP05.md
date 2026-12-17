# Room v1 → v2 데이터 보존

실제 schema1.json을 보존하고 Migrations.FROM_1_TO_2를 AppDatabase Singleton에 등록했다.
기존5개 비성과 테이블은 변경하지 않는다. channel_metrics 기존 필드/PK/FK/값/source/createdAt/updatedAt 유지.

추가 필드: measurementKind/unit/periodStart/periodEnd/measurementKey/isEstimated/rawNumberText/collectionRef.
기존 VIEWS는 CUMULATIVE_SNAPSHOT, SUBSCRIBERS/FOLLOWERS/NEIGHBORS는 POINT_IN_TIME.
기존 recordedDate만 key에 사용한다. COUNT/추정false/기간null/원문빈 값이며 알 수 없는 캡처·측정 기간을 생성하지 않는다.
source MANUAL/OCR 문자열은 변경하지 않는다.

기존 UNIQUE(channelId,recordedDate,metricType)를 UNIQUE(channelId,metricType,measurementKey)로 바꿨다.
의미/단위/키의 호환은 Measurement.validate로 검사하고 UNKNOWN/잘못된 날짜·단위는 저장하지 않는다.
COUNT와 시간은 metric에 따른 단위가 고정되어 같은 key에 다른 단위를 넣을 수 없다.

보조 테이블2개:

- ocr_imports: PK, screenshotSha256 UNIQUE, channel FK RESTRICT/index, confirmedAt, engineVersion.
- ocr_import_metrics: PK, import/metric FK CASCADE, UNIQUE(importId,metricId), metricId index,
  rawLabel/rawNumberText/bounds+이미지변환 근거/editedFields/annotations.

원본 통계 이미지·전체 텍스트·계정명을 저장하지 않는다. import는 저장한 실제 후보가 있을 때만 생성.
Metric 삭제 시 관련 evidence만 cascade, 다른 metric과 import hash는 보존하여 중복 재처리 확인에 활용한다.
명시적 snapshot 동의 후 transaction에서 기존 row 재조회, UNIQUE 충돌·DB 실패 시 전부 rollback.
AppDatabase exportSchema=true, 실제 KSP v2 JSON을 보존하며 destructive fallback 없음.

## 검증 범위

- scripts/verify_ocr_migration.py: **호스트 SQLite10개 PASS**. 실제 Kotlin SQL을 추출해 v1 export DDL+합성6테이블 데이터를 이관.
  기존5테이블/metric원래 필드·ID·출처·타임스탬프, 새 semantic key, 빈 OCR journal, v2 columns/index 일치,
  FK/중복 기간/원본 hash 유일성/evidence cascade를 검사했다.
- scripts/verify_room_schema.py: 기존 v1 호스트 DDL10개도 유지·PASS.
- OcrMigrationTest2개: MigrationTestHelper/실제 SQLite/Room schema validation 테스트 **컴파일 성공, 실행 NOT RUN**.
- OcrRepositoryTest10개: journal/metric/evidence transaction, 중복, 충돌, stale consent/삭제, 강제 SQL 실패 rollback,
  같은 날 snapshot/period 공존 테스트 **컴파일 성공, 실행 NOT RUN**.
- 호스트 결과를 Android Room migration PASS로 보고하지 않는다. 실제 사용자 DB/업데이트 설치는 NOT RUN.

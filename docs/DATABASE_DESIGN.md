# STEP05 우선순위 변경 — 성과 지표/기간/출처 확장

[OCR_STEP05_PRIORITY.md](OCR_STEP05_PRIORITY.md)를 현재 사용자 요구로 우선한다.
캡처 자동 등록을 주 동선으로 하고 수동 입력은 보조로 전환한다.
단위·누적/시점/기간·추정값·중복/실제 출처 및 기존 데이터 보존 Migration을 별도로 설계했다.
현재는 요구/사전 설계이며 OCR 코드/DB v2/엔진 실행은 미구현·미실행이다. STEP04 범위를 확대하지 않는다.
아래 내용의 STEP03 수동 입력/STEP02-R OCR 검토 문구는 당시 구현과 이력이며 이 신규 요구를 대체하지 않는다.

---

# STEP03 현재 구현 상태

Room6개 테이블/스키마v1·제약·Repository가 구현됐다. caption/description을 분리하고 미디어width/height/sha256을 추가했다.
현재 근거는 [ROOM_IMPLEMENTATION.md](ROOM_IMPLEMENTATION.md) 및 TEST_REPORT.md를 따른다.
실기기 UI·Android Room/SQLite·설치/재실행·재생·외부 공유·실제 알림 수신·재부팅/Doze·접근성·Windows 빌드는 NOT RUN이다. 사용자 결정으로 기기 QA는 STEP06으로 연기했으며 디자인 최종 승인/실기기 검증 완료를 의미하지 않는다.

---

아래는 STEP02-R 당시 설계 기록이다. DESIGN ONLY/후속 구현 문구는 당시 상태다.

# Room DB 확장 설계 — STEP 02-R

상태 DESIGN ONLY. DB 이름 creatorflow_database. 실제 Entity/DAO/AppDatabase/Repository/DB 파일은 아직 없다.
기존3개 테이블 설계를 유지·확장하고 content_media, content_reminders, channel_metrics를 추가해6개로 설계한다.
아래 명세는 실행된 schema가 아니며 Room schema export는 실제 구현 뒤 검증한다.
Boolean은 SQLite INTEGER0/1, enum은 TEXT Converter, 시각은 UTC epoch milliseconds로 매핑한다.

## channels

| 컬럼 | 형식 | 제약·기본값 |
|---|---|---|
| id | INTEGER / Long | PK AUTOGENERATE, NOT NULL |
| name | TEXT / String | NOT NULL |
| type | TEXT / enum | NOT NULL, UNIQUE, INSTAGRAM/YOUTUBE/BLOG |
| colorHex | TEXT / String | NOT NULL, #RRGGBB |
| accountName | TEXT / String? | NULL 허용, 기본NULL, 사용자 입력만 |
| profileUrl | TEXT / String? | NULL 허용, 기본NULL |

## contents

| 컬럼 | 형식 | 제약·기본값 |
|---|---|---|
| id | INTEGER / Long | PK AUTOGENERATE, NOT NULL |
| channelId | INTEGER / Long | NOT NULL, FK channels.id |
| contentType | TEXT / enum | NOT NULL, 채널과 유효 조합 |
| title | TEXT / String | NOT NULL, 공백만 금지 |
| caption | TEXT / String | NOT NULL, 기본 빈 문자열 |
| description | TEXT / String | NOT NULL, 기본 빈 문자열, 본문 보존을 위한 설계 추가 |
| hashtags | TEXT / String | NOT NULL, 기본 빈 문자열 |
| targetDate | TEXT / ISO date | NOT NULL, YYYY-MM-DD |
| scheduledAt | INTEGER / Long? | NULL 허용, UTC epoch millis |
| timeZoneId | TEXT / String? | NULL 허용, IANA ZoneId, 예약 시 필수 |
| publishedAt | INTEGER / Long? | NULL 허용, 사용자 확인 시 UTC epoch millis |
| publishedUrl | TEXT / String? | NULL 허용, http/https만 |
| status | TEXT / enum | NOT NULL, 기본 PLANNING |
| views | INTEGER / Long | NOT NULL, 기본0, 음수 금지 |
| createdAt | INTEGER / Long | NOT NULL, UTC epoch millis |
| updatedAt | INTEGER / Long | NOT NULL, UTC epoch millis |
| isSample | INTEGER / Boolean | NOT NULL, 기본0 |

## checklists

| 컬럼 | 형식 | 제약·기본값 |
|---|---|---|
| id | INTEGER / Long | PK AUTOGENERATE, NOT NULL |
| contentId | INTEGER / Long | NOT NULL, FK contents.id |
| taskName | TEXT / String | NOT NULL |
| isCompleted | INTEGER / Boolean | NOT NULL, 기본0 |
| sortOrder | INTEGER / Int | NOT NULL, 기본0, 0이상 |

## content_media

| 컬럼 | 형식 | 제약·기본값 |
|---|---|---|
| id | INTEGER / Long | PK AUTOGENERATE, NOT NULL |
| contentId | INTEGER / Long | NOT NULL, FK contents.id |
| mediaType | TEXT / enum | NOT NULL, VIDEO/PHOTO |
| localPath | TEXT / String | NOT NULL, 앱 전용 상대 경로, UNIQUE |
| mimeType | TEXT / String | NOT NULL, 허용 형식 검증 |
| fileName | TEXT / String | NOT NULL, 표시용, 경로와 분리 |
| fileSize | INTEGER / Long | NOT NULL, 0이상 |
| durationMs | INTEGER / Long? | NULL 허용, 사진은NULL |
| sortOrder | INTEGER / Int | NOT NULL, 기본0, 0이상 |
| isThumbnail | INTEGER / Boolean | NOT NULL, 기본0 |
| createdAt | INTEGER / Long | NOT NULL, UTC epoch millis |

## content_reminders

| 컬럼 | 형식 | 제약·기본값 |
|---|---|---|
| id | INTEGER / Long | PK AUTOGENERATE, NOT NULL |
| contentId | INTEGER / Long | NOT NULL, FK contents.id |
| offsetMinutes | INTEGER / Int | NOT NULL, 허용1440/180/60/30/10/0 |
| scheduledAt | INTEGER / Long | NOT NULL, UTC epoch millis, 파생 알림시각 |
| isEnabled | INTEGER / Boolean | NOT NULL, 기본1 |
| deliveredAt | INTEGER / Long? | NULL 허용, 미전달NULL |

## channel_metrics

| 컬럼 | 형식 | 제약·기본값 |
|---|---|---|
| id | INTEGER / Long | PK AUTOGENERATE, NOT NULL |
| channelId | INTEGER / Long | NOT NULL, FK channels.id |
| recordedDate | TEXT / ISO date | NOT NULL, YYYY-MM-DD |
| metricType | TEXT / enum | NOT NULL, VIEWS/SUBSCRIBERS/FOLLOWERS/NEIGHBORS |
| metricValue | INTEGER / Long | NOT NULL, 0이상, 누적/시점 수치 |
| source | TEXT / enum | NOT NULL, MANUAL/OCR |
| createdAt | INTEGER / Long | NOT NULL, UTC epoch millis |
| updatedAt | INTEGER / Long | NOT NULL, UTC epoch millis |


## 본문 필드 매핑 결정
현재 UI는 caption과description을 별도 편집한다. 요청의 기본 contents 필드 목록에는 description이 없어 아래 추가 설계로 보완했다.
STEP03 최초 스키마에 description TEXT NOT NULL DEFAULT ''를 추가하도록 설계했다.
별도 두 필드의 의미를 합치거나 잃지 않기 위한 설계 결정이며 실제 Entity와 schema export에서 검증해야 한다.
현재 테이블 수는6개를 유지한다. 이 추가 컬럼은 설계이며 구현된 schema가 아니다.

## FK·인덱스·UNIQUE·삭제
- channels.type UNIQUE.
- contents.channelId → channels.id, ON DELETE RESTRICT, ON UPDATE NO ACTION, FK 인덱스.
- checklists.contentId → contents.id, ON DELETE CASCADE, FK 인덱스, UNIQUE(contentId,sortOrder).
- content_media.contentId → contents.id, ON DELETE CASCADE, FK 인덱스, UNIQUE(contentId,sortOrder), localPath UNIQUE.
- content_reminders.contentId → contents.id, ON DELETE CASCADE, FK 인덱스, UNIQUE(contentId,offsetMinutes).
- channel_metrics.channelId → channels.id, ON DELETE RESTRICT, FK 인덱스, UNIQUE(channelId,recordedDate,metricType).
- contents.status+scheduledAt 및 channelId+status, channel_metrics.recordedDate+metricType의 조회 인덱스를 실제 쿼리에서 검증한다.
- 기본 채널3개는 참조 중 삭제하지 않는다. 실제 채널 삭제는 콘텐츠/성과 보존과 사용자 확인 정책이 필요하다.
- 썸네일은 콘텐츠당 최대1개로 Repository 트랜잭션에서 검증한다. 단순 Boolean 복합 UNIQUE로 일반 파일까지 제한하지 않는다.
- NULL과 기본값은 위 표를 따르며 Room의 nullability/defaultValue와 실제 schema를 일치시킨다.

## ERD
```mermaid
erDiagram
    channels ||--o{ contents : groups
    channels ||--o{ channel_metrics : records
    contents ||--o{ checklists : has
    contents ||--o{ content_media : holds
    contents ||--o{ content_reminders : schedules
```

## 날짜·시간의 일관성
예약이 있으면 scheduledAt의 Instant와 timeZoneId가 기준이다.
targetDate는 이 Instant를 기록 시간대로 표시한 날짜이며 Repository가 세 값을 단일 트랜잭션으로 함께 갱신한다.
날짜만 기획한 콘텐츠는 targetDate를 유지하고 scheduledAt/timeZoneId는NULL로 둘 수 있다. 알림은 예약하지 않는다.
사용자 확인 후 일정은 절대 시각으로 고정하고 기기 시간대 변경만으로 DB 시각을 임의 변경하지 않는다.
다른 지역의 표시와 기록 기준 시간대는 구분해서 안내한다.
일정 수정 시 DST gap/overlap을 ZoneRules로 검증하고 없는 시각은 다시 선택, 중복 시각은 오프셋 확인을 받도록 설계한다.
publishedAt는 직접 게시 확인으로만 기록한다. 체크리스트 완료/공유 앱 복귀와 연결하지 않는다.
발행 지연은 미발행+scheduledAt<now의 파생 표시이며 status에 별도 OVERDUE 값을 넣지 않는다.

## 트랜잭션과 정리
콘텐츠와 기본 체크리스트 생성은 단일 DB 트랜잭션이다.
미디어/알림 설정까지 같은 저장 작업으로 조정하되 실제 파일 복사와 OS 예약은 별도 보상 정리 절차가 필요하다.
콘텐츠 삭제 시 자식 DB 행은 CASCADE하지만 실제 파일 삭제와 AlarmManager 취소는 자동으로 되지 않는다.
Repository가 삭제 전 식별자를 확보하고 DB 성공 후 파일 정리·예약 취소를 수행하며 실패 작업은 복구 대상으로 둔다.
순서 재정렬은 임시 비충돌 순번을 거쳐 트랜잭션으로 처리한다.

## 성과와 중복 기록
VIEWS는 날짜별 누적 스냅샷, 구독자·팔로워·이웃도 시점 수치다. 기간 조회수와 혼용하지 않는다.
같은 채널/날짜/지표는 수정(upsert)하고 updatedAt를 갱신하며 createdAt는 유지한다.
서로 다른 채널의 구독자·팔로워·이웃을 합산하지 않는다. OCR은 향후 사용자 확인 후 기록한다.
contents.views는 개별 게시물 수동 조회수이며 실제 채널 전체 성과와 별개다.
실제 데이터가 없으면 이력을 자동 생성하지 않는다. 현재 GrowthFixtures만 명시적 예시 이력을 만든다.

## 사용자·샘플 보호
사용자 입력은 isSample=0. 샘플 수정/미디어 교체/체크/알림 편집도 부모 콘텐츠를 사용자 데이터로 전환한다.
샘플 초기화는 isSample=1의 콘텐츠와 그 자식만 제거하며 사용자 입력 및 기본 채널을 덮어쓰지 않는다.
channel_metrics에는 isSample 컬럼이 없어 샘플 성과 삭제를 추정하지 않는다.
STEP03의 기본 정책은 샘플 channel_metrics를 영속 저장하지 않는 것이다. 실제 성과는 사용자 기록만 저장한다.
샘플 성과까지 영속화하려면 향후 명시적 식별 컬럼과 migration 정책을 추가 검토한다.
현재 예시 성과는 메모리에만 존재하므로 실제 성과 삭제 문제가 없다.
메인 스레드 쿼리와 무분별한 destructive migration은 금지한다.
현재 실제 앱 DB가 없으므로 최초6테이블 schema를 계획하며 기존 DB가 발견되면 명시적 migration부터 조사한다.

## STEP05 현재 스키마 v2

이전 v1 설계/실제 schema1.json은 이력으로 보존한다. 현재 구현은 기존6+OCR보조2의8테이블이다.
channel_metrics의 기존 필드를 보존하고 kind/unit/기간/measurementKey/추정·원문/collectionRef를 추가했다.
ocr_imports(hash UNIQUE/channel FK RESTRICT), ocr_import_metrics(import/metric FK CASCADE/복합 UNIQUE)를 추가.
상세 Entity·DDL·인덱스·실제1→2 SQL/검증 경계는 ROOM_MIGRATION_STEP05.md와 app/schemas/2.json.
호스트 migration10개 PASS, 실제 Android MigrationTestHelper 실행 NOT RUN.

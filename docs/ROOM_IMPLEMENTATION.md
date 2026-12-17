# STEP03 Room 구현

DB 이름 creatorflow_database, AppDatabase Singleton, version1, exportSchema=true.
스키마 app/schemas/com.jimin.creatorflow.data.AppDatabase/1.json은 KSP가 실제 생성했다.
이전 앱 소스는 PreviewSource만 사용했으므로 최초 Room 스키마로 작성했다.
사용자 기기의 DB 파일은 조사하지 않았고 실측 migration 완료를 주장하지 않는다.
allowMainThreadQueries·fallbackToDestructiveMigration은 사용하지 않는다.

| 테이블 | Entity | 핵심 제약 |
|---|---|---|
| channels | ChannelEntity | type UNIQUE, 기본3개 insert IGNORE |
| contents | ContentEntity | channelId FK RESTRICT, 상태/시각·채널/상태 인덱스 |
| checklists | ChecklistEntity | FK CASCADE, UNIQUE(contentId,sortOrder) |
| content_media | MediaEntity | FK CASCADE, UNIQUE(contentId,sortOrder), localPath UNIQUE |
| content_reminders | ReminderEntity | FK CASCADE, UNIQUE(contentId,offsetMinutes) |
| channel_metrics | MetricEntity | FK RESTRICT, UNIQUE(channelId,recordedDate,metricType) |

PK는 Long autogenerate, enum은 TEXT Converter다. 필수/nullable/default는 export JSON으로 확인한다.
caption/description은 별도 필드로 보존한다. 미디어에 nullable width/height/sha256을 추가해
실제 크기 표시와 재개방 후 중복 파일 판별을 지원한다. 바이너리는 DB에 저장하지 않는다.

WorkspaceDao는 관계 Flow·suspend CRUD·명시적 쿼리/claim을 제공한다.
Repository는 입력/채널/유형/파일/알림을 검사하고 writer Mutex + withTransaction을 사용한다.
콘텐츠와 기본 체크리스트4개·미디어·알림을 같은 트랜잭션으로 저장한다.
채널 변경 시 기존 체크/사용자 작업을 지우지 않는다. UI에서 유형 변경과 보존 정책을 확인받는다.
미디어 재정렬은 트랜잭션 안에서 기존 ordered set을 제거하고 동일 PK/새 순서로 재삽입한다.
다른 트랜잭션에 중간 빈 상태가 노출되지 않으며 순서 UNIQUE의 swap 충돌을 피한다.
썸네일은 Repository에서 최대1개를 검사한다.

updatedAt은 단조 증가 revision으로 사용하고 수정 초안의 revision이 다르면 저장을 거절한다.
오래된 초안/다른 화면의 체크 변경을 조용히 덮어쓰지 않는다. 다시 열라는 안내를 제공한다.
검색 UI는 실제 Room Flow 목록에 trim/Locale.ROOT 부분 검색·채널/상태 조건을 함께 적용한다.
DAO의 별도 검색 쿼리도 파라미터 바인딩과 instr를 사용하며 사용자 문자열을 SQL에 연결하지 않는다.

scheduledAt은 UTC epoch millis, timeZoneId는 IANA, targetDate는 해당 시각의 기준 시간대 날짜다.
DST gap/overlap은 자동 보정하지 않고 다른 유효한 시각을 다시 선택하도록 거절한다.
미지정 일정에는 UTC가 없고 알림 선택은 Long.MAX_VALUE의 dormant 시각으로 저장한다.
이 sentinel은 실제 알람 후보에서 제외한다. offset이 없으면 알림 없음으로 정규화된다.

샘플은 명시적 생성 시에만 isSample=true다. 생성 중복을 막고 샘플 수정/체크/발행/미디어·알림 변경은
isSample=false로 전환한다. 초기화는 writer lock에서 다시 isSample을 확인한 부모와 자식만 삭제한다.
기본 채널·사용자 콘텐츠·수동 성과는 삭제하지 않는다. 샘플 성과는 자동 생성하지 않는다.

성과는 MANUAL만 기록하고 중복 키가 있으면 UI 확인 후 동일 PK를 갱신한다.
createdAt을 보존하고 updatedAt을 갱신하며 OCR 행을 생성하지 않는다.

검증: KSP/스키마 컴파일 PASS. export DDL 호스트 SQLite10개 PASS.
RoomRepositoryTest26개를 작성/컴파일했으며 Android Room/SQLite·재개방·실제 transaction 실행은 NOT RUN이다.
호스트 DDL 테스트는 Android Room 실행 증거가 아니다.

## STEP04

Entity/v1 export JSON은3800207과 바이트 동일, Migration/초기화 없음.
MetricRecord PK/updatedAt과 MetricRevision으로 성과 overwrite/deletion 경합을 DB transaction 안에서 재검사한다.
알림 releaseReminderClaim은 id/예약시각/claim시각이 모두 같은 경우만 deliveredAt을 null로 돌린다.
RoomRepositoryTest26→31개(신규5). 컴파일만 성공했고 실제 Android Room 실행은 NOT RUN.

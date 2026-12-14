# Room DB 사전 설계

상태는 DESIGN ONLY. 실제 Entity·DAO·AppDatabase·Repository 및 DB 파일 생성은 3단계에서 진행한다.
DB 이름은 creatorflow_database. Room schema export를 설정해 두었으며 실제 Entity가 생기면 JSON을 관리한다.
SQLite INTEGER Boolean은 0/1, 날짜는 ISO-8601 YYYY-MM-DD TEXT, createdAt은 epoch milliseconds로 저장한다.

| 테이블 | 컬럼 | SQLite 형식 | 제약·기본값 |
|---|---|---|---|
| channels | id | INTEGER | PK AUTOINCREMENT, NOT NULL |
| channels | name | TEXT | NOT NULL |
| channels | type | TEXT | NOT NULL, UNIQUE |
| channels | colorHex | TEXT | NOT NULL, #RRGGBB |
| contents | id | INTEGER | PK AUTOINCREMENT, NOT NULL |
| contents | channelId | INTEGER | NOT NULL, FK channels.id |
| contents | contentType | TEXT | NOT NULL |
| contents | title | TEXT | NOT NULL, trim 후 공백 금지 |
| contents | targetDate | TEXT | NOT NULL, YYYY-MM-DD |
| contents | status | TEXT | NOT NULL, 기본 PLANNING |
| contents | caption | TEXT | NOT NULL, 기본 빈 문자열 |
| contents | hashtags | TEXT | NOT NULL, 기본 빈 문자열 |
| contents | views | INTEGER | NOT NULL, 기본 0, 음수 금지 |
| contents | createdAt | INTEGER | NOT NULL |
| contents | isSample | INTEGER | NOT NULL, 기본 0 |
| checklists | id | INTEGER | PK AUTOINCREMENT, NOT NULL |
| checklists | contentId | INTEGER | NOT NULL, FK contents.id |
| checklists | taskName | TEXT | NOT NULL |
| checklists | isCompleted | INTEGER | NOT NULL, 기본 0 |
| checklists | sortOrder | INTEGER | NOT NULL, 0 이상 |

## 관계·무결성
channels 1:N contents, contents 1:N checklists.
channels.type에는 UNIQUE index, contents.channelId와 checklists.contentId에는 FK 조회 인덱스.
contents의 status/targetDate 및 channelId+status 복합 조회는 실제 쿼리와 EXPLAIN을 보고 필요한 인덱스를 추가한다.
channels 삭제는 RESTRICT로 콘텐츠의 우발적 삭제를 막는다.
contents 삭제는 checklists에 ON DELETE CASCADE, 키 업데이트는 NO ACTION으로 설계한다.
Kotlin id/channelId/contentId/views/createdAt은 Long, sortOrder는 Int, Boolean은 Boolean으로 매핑한다.
type/contentType/status는 enum ↔ String TypeConverter를 사용한다.

## 열거값과 입력 규칙
채널 INSTAGRAM / YOUTUBE / BLOG.
유형 REELS / SHORTS / LONG_FORM / BLOG_POST.
상태 PLANNING / PRODUCING / PUBLISHED.
INSTAGRAM은 REELS, YOUTUBE는 SHORTS·LONG_FORM, BLOG는 BLOG_POST만 허용한다.
제목·날짜·enum·조회수의 형식과 범위를 저장 전에 검증한다.
Room nullable/UNIQUE/FK로 가능한 제약을 강제하며 DAO를 우회하는 저장 경로를 만들지 않는다.

## 트랜잭션과 데이터 보호
콘텐츠 INSERT와 채널별 기본 체크리스트 INSERT를 DB.withTransaction으로 묶는다.
샘플 생성·삭제도 트랜잭션으로 묶어 중간 상태가 보이지 않게 한다.
channels는 3개 기준 채널을 type UNIQUE로 일관되게 초기화하며 사용 중인 채널을 삭제하지 않는다.
샘플 콘텐츠만 isSample=1로 표시하고 샘플 삭제는 WHERE isSample=1에 한정한다.
사용자 생성 콘텐츠는 반드시 isSample=0. 샘플을 편집·저장하면 사용자 콘텐츠로 전환하는 정책을 적용한다.
샘플 체크리스트는 부모 콘텐츠의 FK로 식별한다. 체크리스트 수정도 편집으로 간주해 부모를 사용자 데이터로 전환한다.
샘플 재생성 시 사용자 콘텐츠와 채널을 덮어쓰지 않으며 중복 생성 여부를 트랜잭션 안에서 확인한다.
전체 초기화는 샘플 삭제와 구분하고 사용자에게 영향 범위와 재확인을 제공한다.
버튼 중복 입력은 ViewModel 저장 상태와 트랜잭션으로 차단한다.
Room Singleton은 applicationContext를 사용한다. 메인 스레드 DB 접근, destructive migration은 금지한다.
조회수는 직접 입력한 값이며 SNS API 자동 수집이 아니다.
제작 진행률은 완료 체크리스트 수 / 전체 수로 계산하고 분모 0 처리 정책을 테스트한다.

## 3단계 검증 계획
FK 실패, CASCADE, UNIQUE, 롤백, 재시작 영속성, 샘플 보호, 중복 저장 방지, 복합 필터를 테스트한다.
현 단계는 설계 문서이며 어떤 DB 동작도 PASS로 표시하지 않는다.

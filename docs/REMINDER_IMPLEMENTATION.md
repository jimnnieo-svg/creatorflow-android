# STEP03 스마트 리마인더

Room에 선택 offset1440/180/60/30/10/0·isEnabled·절대 시각·deliveredAt를 저장한다.
기본60/0은 SharedPreferences에 별도로 저장하고 IO 직렬 쓰기로 변경 순서를 유지한다.
콘텐츠별 설정은 기본값 변경으로 덮어쓰지 않는다. 빈 선택은 알림 없음이다.

ReminderCoordinator는 DB 저장 후/앱 시작·재개/부팅·시간·시간대·패키지 업데이트·정확 알람 권한 변경에서
DB와 OS를 reconcile한다. 기존/현재 reminder.id를 durable registry에 먼저 기록하고 기존 예약을 취소한 뒤
현재 콘텐츠가 미발행·일정 있음·enabled·미전달·미래 시각인 행만 다시 예약한다.
과거 미리 알림을 재시작 때 몰아서 보내지 않는다. 시스템 시간대만 바뀌면 저장 epoch를 옮기지 않는다.
발행/삭제/비활성화/일정 변경도 같은 복구 경계를 사용한다.

정확 알람이 가능하면 setExactAndAllowWhileIdle, 불가능하거나 SecurityException이면
setAndAllowWhileIdle을 사용한다. OS 예약 실패는 DB 저장 성공을 되돌리지 않으며 상태 안내와 다음 복구 대상으로 둔다.
기본 설정/예약 registry는 작은 로컬 SharedPreferences이며 개인정보/파일은 넣지 않는다.
Android13+ POST_NOTIFICATIONS는 콘텐츠에서 알림을 사용하는 시점에 요청한다.
설정 화면에 알림 허용·정확 예약 가능·일반 예약 지연 안내와 사용자 주도의 OS 설정 이동을 제공한다.
권한 거부로 콘텐츠 저장을 실패 처리하지 않는다.

PendingIntent는 명시적 receiver와 creatorflow://reminder/{Long id}, FLAG_IMMUTABLE로 식별한다.
extras만으로 식별하지 않으며 expectedAt도 전달한다. receiver는 허용된 action만 처리한다.
goAsync 작업은9초 제한이며 DB 현재 콘텐츠·enabled·expected epoch·미전달·미발행을 다시 검사한다.
너무 이른 전달과30분을 초과한 오래된 backlog는 거절한다. 원자적 claim으로 중복 전달을 막는다.
claim 뒤 notify 전 프로세스가 죽으면 그 알림은 누락될 수 있다. DB/OS의 완전한 exactly-once를 주장하지 않는다.

NotificationChannel/NotificationCompat는 제목·채널·예정 시각·남은 분과 콘텐츠 확인 액션을 표시한다.
잠금 화면은 PRIVATE다. 명시적 Activity intent의 contentId/고유 URI로 냉시작/기존 실행 시 상세로 이동한다.
삭제된 ID는 Loading/Error를 거쳐 실제 Missing과 Back을 제공한다. 알림은 SNS를 자동 게시하지 않는다.

제약: 앱 강제 중지·제조사 절전·Doze·권한/OS 제약으로 예약/전달이 제한될 수 있다.
정확 권한이 있어도 실기기 정시 전달을 보증하지 않는다. 다시 알림/알림 썸네일은 미구현 STEP05다.

시간대·후보/오래된 알림·Long 식별 규칙은 JVM에서 검증했다.
DB claim/시각 변경/비활성 보존의 Room 계측은 작성·컴파일만 했다.
실제 AlarmManager 호출·권한 거부/허용·전달/클릭·재부팅/절전은 NOT RUN/STEP06이다.

## STEP04

notify 직전 권한이 거부되는 SecurityException에서 같은 claim을 조건부 rollback한다.
새 claim/변경된 예약의 deliveredAt을 지우지 않는다. Room 회귀 테스트를 추가했으며 실행은 NOT RUN.
같은 콘텐츠 알림을 여러 번 탭해도 같은 상세를 쌓지 않도록 했다.
프로세스가 claim 후 종료되는 경우 전달을 보장하지 않으며 exactly-once/정확 수신을 주장하지 않는다.
실제 OS 알림/권한/부팅/Doze QA는 STEP06에서 진행한다.

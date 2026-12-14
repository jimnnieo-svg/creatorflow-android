# STEP03 현재 구현 상태

로컬 알림 예약/취소/복구·권한·상세 진입이 실제 코드로 구현됐다. OS 전달 실측은 NOT RUN이다.
현재 근거는 [REMINDER_IMPLEMENTATION.md](REMINDER_IMPLEMENTATION.md) 및 TEST_REPORT.md를 따른다.
실기기 UI·Android Room/SQLite·설치/재실행·재생·외부 공유·실제 알림 수신·재부팅/Doze·접근성·Windows 빌드는 NOT RUN이다. 사용자 결정으로 기기 QA는 STEP06으로 연기했으며 디자인 최종 승인/실기기 검증 완료를 의미하지 않는다.

---

아래는 STEP02-R 당시 설계 기록이다. DESIGN ONLY/후속 구현 문구는 당시 상태다.

# 스마트 리마인더 설계 — STEP 02-R

상태 DESIGN ONLY. 현재 Switch/복수 Chips/기본값/일정 요약은 메모리 미리보기다.
권한 요청, AlarmManager 호출, Receiver, Notification, 재부팅 복구는 구현하지 않았다.

## 일정과 시간
콘텐츠 발행 scheduledAt는 UTC epoch milliseconds, timeZoneId는 사용자가 확인한 IANA 시간대다.
offsetMinutes는 1440/180/60/30/10/0으로 복수 설정한다. 기본은 60/0이며 사용자가 변경한 값은 재바인딩 시 초기화하지 않는다.
알림 기준 시각은 발행 Instant에서 offsetMinutes를 뺀 값이다.
이미 지난 알림은 즉시 몰아서 발송하지 않는다. 미래 시점만 예약하고 생략 상태를 안내한다.
실제 발행 완료와 콘텐츠 삭제 시 예약을 취소한다. UI 미리보기 시간 계산도 발행 완료 항목을 예약 대상으로 삼지 않는다.
시간 미지정 콘텐츠는 예약하지 않는다.

## 구현 예정 흐름
사용자 설정 → Repository 저장 → 유효한 예약 계산 → AlarmManager → 명시적 BroadcastReceiver →
NotificationCompat/NotificationChannel → PendingIntent → MainActivity → 해당 콘텐츠 상세.
실제 구현은 STEP03이다. 알림에 제목·채널·발행 시각·남은 시간을 표시하며 미디어 썸네일은 후속 개선에서 검토한다.
냉시작은 NavDeepLinkBuilder 또는 동등한 명시적 인텐트로 홈+상세 백 스택과 contentId를 복구하도록 한다.
삭제되었거나 접근할 수 없는 ID는 누락 상태와 안전한 홈 이동을 제공한다.

## 예약 식별과 보안
UNIQUE(contentId,offsetMinutes)로 중복 설정을 막고 reminder.id를 안정적인 예약 식별자로 사용한다.
PendingIntent는 명시적 컴포넌트, FLAG_IMMUTABLE, 고유 data URI/requestCode 조합으로 식별한다.
extras만 변경하면 다른 예약과 충돌할 수 있으므로 URI identity를 포함한다.
알림 액션이 사용자 의도 없이 SNS를 게시하거나 데이터를 삭제하지 않게 한다.
UI 입력 수정으로 scheduledAt/offset이 바뀌면 이전 식별자 예약을 취소하고 새 시각으로 재예약한다.
Receiver에서는 DB의 현재 상태/일정/활성 여부를 재확인해 오래된 인텐트가 도착해도 중복 전달하지 않는다.

## 권한과 OS 제한
Android13+ POST_NOTIFICATIONS는 실제 기능을 켜는 시점에 설명 후 요청한다.
정확한 예약이 필요한 경우 Android12+ canScheduleExactAlarms와 OS/스토어 정책을 검토한다.
정확한 알람 권한이 없으면 무조건 성공으로 표시하지 않고 inexact 예약과 지연 가능성, 설정 이동을 안내한다.
Doze·절전·제조사 정책·강제 중지 상태에서는 정확한 수신을 보장하지 않는다.
부팅·시간 변경·시간대 변경 시 저장된 유효 미래 예약을 재계산한다.
권한 거부/해제, 시스템 시간 변경, 알림 중복, 변경 직전 수신, 삭제와 수신 경쟁도 테스트한다.
필요한 Manifest 권한·Receiver는 실제 구현 단계에서 최소 범위로 추가한다.

## 다시 알림과 표시 확장
알림 액션은 콘텐츠 확인·발행 준비·10/30/60분 후 다시 알림을 설계한다.
다시 알림·썸네일 고도화는 STEP05 범위로 분리한다. 현재 offset 예약과 별도 종류/발생 ID 정책이 필요하다.
content_reminders는 현재 기본 발행 알림의 식별만 정의하며 미래 확장 시 명시적 schema migration을 설계한다.

## 후속 검증
실제 기기에서 알림 허용/거부, 정확 알람 제한, 앱 냉시작, 일정 변경·발행·삭제,
부팅, 시간/시간대 변경, Doze, 중복 방지와 오래된 인텐트를 검증한다.
현재 실제 예약/수신 검증은 NOT RUN이다.

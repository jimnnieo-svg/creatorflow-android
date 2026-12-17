# STEP04 코드 감사와 UI 수정

작업일 2026-12-17 (Asia/Seoul). 기준 커밋3800207, feature/step04-fixes.
사용자 보고를 받은 수정이며 이번 클라우드 작업자가 실제 스마트폰 캡처를 열어 확인하거나
기기에서 재현한 것은 아니다. 새 실제 캡처/영상/Logcat은 없다. 아래 U와 A를 구분한다.

## U — 사용자가 스마트폰에서 보고한 UI 문제

| ID | 보고 항목 | 소스에서 확인한 구조 / 수정 | 검증 경계 |
|---|---|---|---|
| U01 | 일요일 잘림 | 48dp×7 고정폭의 숨은 가로 스크롤을 제거. WeekCalendarLayout이 가용폭·글자 배율에 따라 7/4/3/2열로 배치. 모든 날짜를 세로 스크롤 안에 노출 | JVM 정책/경계 검사 실행. Android 실제 측정 테스트 작성·컴파일, 실행 NOT RUN |
| U02 | 등록 버튼 우측 여백 | Toolbar action 컨테이너 끝에 screen_margin20dp, 시작4dp. 버튼48dp 터치 영역 유지 | XML/리소스 컴파일. 실기기 NOT RUN |
| U03 | 하단 콘텐츠 가림 | root가 systemBars/cutout/IME padding을 단독 소유하고 소비. BottomNavigationView의 자동 inset 처리를 대체. NavHost 이중 bottom padding 제거. 목록 끝20dp | Android Insets 테스트 컴파일, 키보드/제스처/3버튼/회전 NOT RUN |
| U04 | 홈 빈 공간 | 주간 제목 위20dp 제거. 타임라인과 보관함 버튼을 같은 행에 배치. 홈 Empty/추가 일정 제목의 compact StateAdapter. 다른 콘텐츠가 있는 날짜에는 중복 등록 CTA 생략 | XML/컴파일. 실제 시각 밀도 NOT RUN |
| U05 | 투박한 채널 미니 카드 | 3줄 버튼을 채널명·콘텐츠 수·이번 주 수량의 얇은 테두리 카드로 교체. 카드 간8dp, 색상은 기존 채널 토큰, 클릭 동선 유지 | 컴파일. 폰트 확대/터치/색 대비 실제 UI NOT RUN |
| U06 | 하단 아이콘/텍스트 간격 | Material1.12 지원 activeIndicatorLabelPadding을2dp 토큰으로 명시. 최소 높이60dp 및 동적 높이 유지 | Material 소스/API·리소스 컴파일. 기기 NOT RUN |
| U07 | 성장 통계 카드 높이/정렬 | StatPairLayout에서 동일 높이,8dp 간격과48dp 값 영역. 큰 수치 auto-size. 좁은 폭/1.3배 이상 글꼴에서는 세로 배치 | Android 카드 측정 테스트 컴파일. 기기 NOT RUN |
| U08 | 수동 성과 창 여백/기본 디자인 | 커스텀 Material DialogFragment. 타이포·설명·8dp 필드 간격·자체 저장 버튼. NestedScrollView와 adjustResize. MaterialDatePicker로 교체. 회전 시 draft Bundle 보존 | 계측 입력 테스트를 새 피커에 맞춰 이전, 회전 테스트 추가·컴파일. 실제 실행 NOT RUN |

인디고/바이올렛, 그라데이션 히어로, 미디어 중심 카드, 성장 차트,6화면/4탭은 유지한다.
시각 문제 수정 코드는 IMPLEMENTED이며 사용자 최종 디자인 승인 또는 실기기 개선 확인은 아니다.

## A — 정적 코드 감사에서 발견한 잠재 결함

폰에서 실제 발생한 오류나 Logcat 재현 사례로 취급하지 않는다.

| ID | 위험·기존 경로 | 수정 | 검증 |
|---|---|---|---|
| A01 | 성과 중복 확인 후 overwrite=true가 확인 이후의 다른 변경도 덮어씀 | MetricRevision(id,updatedAt,value)를 확인 스냅샷으로 전달. Mutex+Room transaction 안에서 최신 값과 비교. 새 충돌은 다시 현재 값/입력 값을 보여주며 확인 | JVM 정책6개, Room 충돌·삭제·재생성 회귀 테스트 컴파일 |
| A02 | 오래된 성과 목록의 삭제가 같은 key의 최신 기록까지 삭제할 수 있음 | PK/updatedAt 일치 검사와 삭제를 같은 transaction에서 수행 | Room stale delete 테스트 컴파일 |
| A03 | 발행 완료→준비 완료 검사 후 과거 일정을 지워 일정 없는 READY 생성 가능 | 직접 전환 거부. 기획/제작 중으로 돌아가 새 일정 입력. 상태 입력 UI는 DB의 확정 상태로 즉시 복원 | JVM 상태 전환5개 실행, Room 회귀 컴파일 |
| A04 | 알림 권한이 검사와 notify 사이 거부되면 deliveredAt만 남음 | SecurityException 시 id+예약시각+claim시각이 일치하는 claim만 조건부 해제 | Room 조건부 claim 회귀 컴파일. 실제 권한 race NOT RUN |
| A05 | Activity가 보이지 않아도 분당 ticker 계속 동작 | onResume에서 중복 없이 시작, onPause에서 취소. 다시 열 때 즉시 clock/file 상태 재확인 | 정적 lifecycle 검토·컴파일. 기기 절전/백그라운드 NOT RUN |
| A06 | 파일 복사 후 withContext의 결과 전달 직전 취소 시 파일 소유권 누락 | 외부 완료 경로를 추적하고 취소/실패 시 NonCancellable IO에서 새 내부 복사본만 정리 | 기존 SafeFiles11개 회귀, Android importer 실행 NOT RUN |
| A07 | 가져오는 중 첨부 삭제/정렬로 교체 대상 소실 및 staged 파일 누락 가능 | importing/busy 동안 외부 draft 수정 방어, importer의 성공 경로만 내부 draft 갱신. 저장/파일 원본 정책 유지 | 정적 경로 검토·컴파일. Android race NOT RUN |
| A08 | 동일 콘텐츠 알림 Intent 반복 수신 시 상세 스택 중복 | 현재 destination+contentId와 같으면 다시 navigate하지 않음 | 정적 검토·컴파일. 알림 탭 runtime NOT RUN |
| A09 | 관리되지 않는 수동 성과 Dialog/DatePicker의 회전 입력 손실 | 관리형 DialogFragment와 복원 가능한 MaterialDatePicker. 저장값 snapshot 캡처로 IO 중 입력 변경 영향 차단 | draft 회전 계측 테스트 컴파일. 실행 NOT RUN |

## 추가로 점검한 경계

- Room6테이블/v1 JSON 유지, PK/FK/UNIQUE/트랜잭션·샘플 보호 정책 변경 없음.
- caption/description은 독립 필드. 기존 media 재정렬은 트랜잭션 내 삭제/재삽입 유지.
- SAF 선택만 복사, 원본 삭제 없음, UUID 내부명/스트리밍/원자 rename·공간 제한 유지.
- FileProvider 범위는 media뿐이며 authority는 applicationId 기반. 외부 공유는 명시적 사용자 동작.
- 알림은 content 상태/예약시각/중복을 DB로 재확인. exact 불가 시 일반 알람 fallback 유지.
- 알림 claim 직후 프로세스가 종료되는 경우 exactly-once 전달을 보장하지 않는다.
  OS/제조사 절전·강제 중지·권한 제한을 포함해 정확한 실제 수신은 STEP06 검증 대상이다.
- Activity 종료/회전 중 저장이 이미 커밋되고 결과 전달만 취소된 경우 재시도는 UNIQUE/수정 충돌 확인을 거친다.
- Navigation/RecyclerView/Flow·ViewBinding 해제 및 기존114개 테스트의 검증 의미를 유지한다.
- OCR 엔진·가상 OCR 결과·새 DB 지표/Migration·STEP05 기능을 추가하지 않았다.
- STEP06: 작은 화면/큰 글자/가로/키보드/접근성/비디오/공유/알림/Room 재개방 실측 필요.

# STEP03 현재 구현 상태

기존9개 경로와6개 Fragment/4탭을 유지했다. 명시적 알림 Activity intent는 올바른 contentId로 상세를 연다.
현재 근거는 [STEP03_REPORT.md](STEP03_REPORT.md) 및 TEST_REPORT.md를 따른다.
실기기 UI·Android Room/SQLite·설치/재실행·재생·외부 공유·실제 알림 수신·재부팅/Doze·접근성·Windows 빌드는 NOT RUN이다. 사용자 결정으로 기기 QA는 STEP06으로 연기했으며 디자인 최종 승인/실기기 검증 완료를 의미하지 않는다.

---

아래는 STEP02-R 당시 설계 기록이다. DESIGN ONLY/후속 구현 문구는 당시 상태다.

# STEP 02-R Navigation

총6개 Fragment, 최상위4개 탭(홈·보관함·성장·설정), 보조 등록/수정·상세로 구성한다.
기존 PR #1과 feature/step02-ui 이력은 보존한다.

```mermaid
flowchart TD
    H[홈] --> A[등록 또는 수정]
    H --> D[상세]
    H --> L[보관함]
    H --> G[성장 인사이트]
    L --> A
    L --> D
    D --> A
    D --> G
    S[채널 및 설정] --> L
    H <-->|하단 탭| L
    L <-->|하단 탭| G
    G <-->|하단 탭| S
    A -->|적용 또는 확인된 취소| P[이전 화면]
```

그래프의9개 action을 source→destination 단위로 검사한다.
홈 채널 미니 카드와 설정의 채널 카드는 검색·상태를 초기화한 뒤 해당 채널의 보관함으로 이동한다.
상세→성장은 해당 콘텐츠 채널의 조회수 필터를 설정한다.
등록과 상세는 하단 메뉴를 숨기며 키보드가 표시된 최상위 화면에서도 메뉴를 숨긴다.
등록/수정 contentId 기본 -1, 상세 contentId 양수 규칙을 유지한다.
툴바와 시스템 Back은 같은 OnBackPressedDispatcher 흐름을 사용하고 미저장 입력은 확인한다.
상세 누락 ID는 오류 상태와 이전 화면으로 복구한다.
실제 알림 PendingIntent의 냉시작 상세 이동은 REMINDER_DESIGN의 후속 설계이며 현재 시스템 예약은 없다.

## STEP04

6개 Fragment/4탭/기존 graph는 유지했다. 같은 contentId의 알림 재진입은 현재 상세에 머문다.
성과 입력은 FragmentManager가 복원하는 DialogFragment/자식 MaterialDatePicker이며 별도 앱 화면을 추가하지 않았다.
키보드 표시 시 하단 탭을 숨기고 root에서 IME/system inset을 적용한다. 실제 이동/키보드 검증 NOT RUN.

## STEP05

기존 main_navigation 6개 목적지/4탭 유지. 성장→OcrDialog→후보 편집→명시적 저장.
외부 SEND/SEND_MULTIPLE image content URI→MainActivity→성장→같은 OCR Dialog.
같은 image Intent를 재실행하지 않도록 extra/clip/action을 소비하고 잘못된 공유는 안전 거절한다.
저장 성공 시 해당 채널/지표/측정 기준 series를 선택하고 Room Flow로 홈/차트를 갱신한다.
수동 fallback은 기존 MetricEditor. 실제 이동/공유 진입/회전은 계측 컴파일만, 실행 NOT RUN.

## STEP06-F 실기기 확인

하단 탭 흐름은 홈·보관함·등록·성장·설정으로 유지됩니다. 보관함 목록↔갤러리 보기 전환, 복합 필터 시트, 발행 기록(`publishedAt`) 그룹과 상세 화면을 Galaxy S25+에서 확인했습니다. 보기 방식은 탭 이동 후 돌아왔을 때 유지되는 것을 확인했습니다. 메뉴 및 미실행 경로는 [STEP06F_STUDIO_REDESIGN_REPORT.md](STEP06F_STUDIO_REDESIGN_REPORT.md)에 기록했습니다.

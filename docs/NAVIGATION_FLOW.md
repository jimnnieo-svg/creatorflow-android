# Navigation 흐름

실제 그래프 app/src/main/res/navigation/main_navigation.xml.
아래는 구현 구조이며 실제 기기 화면 이동을 실행한 증빙은 아니다.

```mermaid
flowchart TD
    H[홈] --> A[콘텐츠 등록]
    H --> D[콘텐츠 상세]
    H --> L[보관함]
    L --> D
    L --> A
    D --> E[같은 Fragment의 수정 모드]
    A -->|미리보기 적용 또는 취소| P[이전 화면]
    E -->|미리보기 적용 또는 취소| D
    H <-->|하단 메뉴| L
    L <-->|하단 메뉴| S[채널 및 설정]
    S <-->|하단 메뉴| H
```

ContentAddFragment는 contentId=-1이면 신규, 양수면 해당 미리보기 수정이다.
ContentDetailFragment도 Long contentId를 받으며 잘못된 ID는 누락 상태를 표시한다.
홈→등록/상세/보관함, 보관함→상세/등록, 상세→수정의 6개 action을 정의했다.
등록·상세는 하단 메뉴를 숨기고 Toolbar 뒤로 가기도 OnBackPressedDispatcher로 연결한다.
입력 변경이 있다면 취소 확인을 거친다. 적용 또는 확인된 취소 후 navigateUp으로 이전 화면으로 돌아간다.
NavigationUI가 최상위 메뉴 선택과 상태 복원을 담당한다.
수정 모드의 Toolbar 제목은 목적지 arguments를 기준으로 설정해 등록과 구분한다.

1단계 단위 검사 9개는 유지했고, action 목적지 집합 검사는 확장된 보관함 경로를 반영했다.
ScreenStructureTest에서 모든 source→destination 쌍을 검사한다.
NavigationSmokeTest는 5개 화면과 뒤로 가기·Activity 재생성 검증을 유지하고,
빈 제목 오류 및 오류 UI 재시도를 추가했다. 총 3개 계측 테스트는 컴파일만 검증했으며 실행 0개다.

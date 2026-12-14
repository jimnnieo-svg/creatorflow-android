# 2단계 화면 설계와 구현

이 문서는 실제 XML 구현 설계다. 실제 기기 스크린샷이나 렌더링 검증 결과가 아니다.
데이터·통계·수정은 모두 UI 미리보기이며 DB 저장·영속성을 제공하지 않는다.

| 화면 | Fragment / XML | 주요 구성 | 사용자 동작 |
|---|---|---|---|
| 홈 | HomeFragment / fragment_home, item_home_header, item_content | 워드마크·오늘 날짜·제작 안내, 통합 현황, 가장 가까운 예정 일정·D-Day, 제작 중 목록 | 등록, 예정 콘텐츠/행 선택, 보관함 이동 |
| 보관함 | ContentListFragment / fragment_content_list, item_library_header, item_content, view_state | 개수, 검색·삭제 아이콘, 가로 스크롤 채널/상태 Chips, 콘텐츠 행, 상태 패널 | 복합 검색, 필터, 초기화, 등록·상세 이동, 오류 재시도 |
| 등록/수정 | ContentAddFragment / fragment_content_add | 기본 정보·일정·원고 섹션, 종속 dropdown, 제목·날짜·다중행 캡션/해시태그, 저장·취소 | 유형 선택, DatePickerDialog, 입력 오류, 미리보기 적용, 미적용 입력 이탈 확인 |
| 상세 | ContentDetailFragment / fragment_content_detail, item_detail_header, item_checklist, item_detail_footer | 채널/유형·제목·일정, 상태 선택, 진행률, 체크리스트, 원고, 발행 완료 시 조회수, 관리 버튼 | 체크 변경, 작업 추가, 상태·조회수 변경, 수정 이동, 삭제 확인 |
| 설정 | ChannelSettingsFragment / fragment_channel_settings, item_settings_header, item_channel, item_settings_footer | 채널별 총수·발행수·조회수, 로컬 저장 계획, 안전한 샘플 초기화, 앱 정보 | 초기화 확인 후 샘플 예시 교체 |

## 시각 체계
배경 #F8FAFC, 표면 #FFFFFF, Primary #4F46E5, Primary Soft #EEF2FF,
텍스트 #0F172A/#64748B, 경계 #E2E8F0 및 기존 채널 색상을 유지했다.
작은 채널 배지는 어두운 본문색을 사용하고 시그니처 색은 아이콘과 옅은 배경에 사용한다.
상태는 텍스트와 별도 슬레이트·앰버·시안 토큰을 함께 사용한다.
통합 현황은 전체 32sp와 세 상태 20sp로 구성한다. 카드 4개를 반복하지 않는다.
기본 좌우 20dp·내부 16dp, sw600dp 이상은 좌우 48dp·내부 24dp로 읽기 여백을 늘린다.
본문 14sp, 보조 13sp, 화면 제목 28sp, 버튼 모서리 12dp. 그림자·그라데이션은 추가하지 않았다.
이미 사용이 끝난 개발 화면 전용 rule/eyebrow 토큰은 정리했다.

## 레이아웃과 접근성
홈·보관함·상세·설정은 화면당 RecyclerView 하나를 사용한다.
ConcatAdapter가 헤더·실제 목록·체크리스트·본문·상태 패널을 같은 스크롤 흐름으로 구성한다.
RecyclerView를 NestedScrollView에 넣거나 고정 목록 높이를 사용하지 않는다.
등록 화면은 NestedScrollView의 다중행 입력 UI이며 저장/취소까지 함께 스크롤한다.
고정 FAB 대신 스크롤 흐름 안의 Primary CTA를 제공해 하단 메뉴와의 겹침을 피했다.
콘텐츠 제목은 목록 최대 3줄·말줄임, 상세 제목·원고는 전체 줄바꿈 표시한다.
긴 글과 50개 콘텐츠 시나리오를 별도 미리보기 계층에서 제공한다.
텍스트는 sp, 컨테이너 높이는 wrap_content를 기본으로 한다.
버튼·날짜·Chips·체크박스는 48dp 이상 터치 영역을 확보하도록 설정했다.
시스템 바·cutout·IME Insets를 반영하고 키보드 표시 중 최상위 하단 메뉴를 숨긴다.
접근성 제목은 ViewCompat로 API26에서도 표시하고 체크박스 완료 상태는
텍스트·취소선·stateDescription을 함께 사용한다. 장식 아이콘은 별도 읽기 대상에서 제외했다.
작은 텍스트 색상 대비 4.5:1 및 채널 아이콘 3:1 토큰 검사를 통과했다.
실제 TalkBack·키보드·회전·큰 글씨·360dp/일반/태블릿 렌더링은 NOT RUN이다.

## 상태와 미리보기 정책
모든 화면 상단에 'UI 미리보기 · 실제 저장 없음'을 표시한다.
홈·보관함에만 상태 선택 버튼을 노출한다. EMPTY는 표시만 비우며 기존 미리보기를 삭제하지 않는다.
LOADING은 의도적으로 유지되는 로딩 UI이고 ERROR는 실제 네트워크 장애가 아닌 상태 예시다.
다시 불러오기는 READY로 돌아간다. 검색 결과 없음은 필터 초기화 동작을 제공한다.
기본/긴 글 데이터는 PreviewFixtures에서 공급한다. 화면에서 콘텐츠 데이터를 하드코딩하지 않는다.
설정의 초기화는 isFixture 예시만 교체하고 편집·입력 미리보기는 보존한다.
등록/수정/삭제/체크/조회수의 메모리 반영을 실제 CRUD 완료로 집계하지 않는다.
회전 시 Activity/Fragment ViewModel을 유지한다. 프로세스 종료 후 미리보기는 초기화된다.
잘못되거나 사라진 상세 ID는 누락 상태와 이전 화면 동작을 표시한다.

## 입력 정책
제목 1~120자, 원고 최대 10,000자, 해시태그 최대 2,000자, 작업명 1~80자를 UI 검증 기준으로 정했다.
날짜는 실제 ISO 날짜만 허용하며 과거 날짜도 기획 자료와 미리보기 편집을 위해 허용한다.
채널과 콘텐츠 유형의 조합을 강제하고 조회수는 0~9,999,999,999의 정수만 허용한다.
조회수 입력은 발행 완료에서만 노출하고 직접 입력하는 값임을 안내한다.
이 수치는 2단계 UI 입력 제한이며 3단계 DB·Repository에서도 검증을 일치시킬 예정이다.

## 아이콘 검토
기존 재생·흐름 심볼, 인디고 바탕, Adaptive/round/monochrome 리소스는 변경하지 않았다.
추가 디자인 제공은 없었으며 기존 시안을 유지했을 뿐 사용자 최종 디자인 승인으로 간주하지 않는다.
채널·검색·날짜는 일관된 24dp 선형 Vector Drawable로 추가했다.
런처 마스크 실제 표시 검증은 NOT RUN이다.

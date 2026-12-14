# 구조와 기술 결정

## 현재 구현과 다음 단계
1단계는 Single Activity + Navigation Component의 5개 Fragment 이동 구조만 구현한다.
DevelopmentFragment는 현재 동일한 개발 안내 레이아웃의 ViewBinding 생명주기를 공유한다.
사용자가 보는 문구에 개발 단계와 미구현 기능을 표시한다.
데이터를 소비하는 화면이 없어 ViewModel·Repository·Entity·DAO·AppDatabase를 만들지 않았다.
2단계에서 각 화면의 실제 XML UI로 대체하고 3단계에서 데이터 계층을 연결한다.

## 목표 데이터 흐름
Fragment/XML ↔ ViewBinding/UI 이벤트 ↔ ViewModel/StateFlow ↔ Repository ↔ Room DAO ↔ SQLite.
Fragment의 viewLifecycleOwner에서 repeatOnLifecycle(STARTED)로 수집한다.
DB Singleton은 applicationContext만 보유하고 Repository는 트랜잭션을 조정한다.
단순한 구조를 유지하며 DI 프레임워크나 불필요한 추상 계층을 추가하지 않는다.

## 패키지 계획
| 패키지 | 책임 | 현재 상태 |
|---|---|---|
| ui/home, list, add, detail, settings | 5개 Fragment | 개발용 이동 화면 구현 |
| ui/common | 현재 공통 개발 화면, 최상위 목적지 정책 | 구현 |
| ui/adapter | RecyclerView Adapter/DiffUtil | 2단계 예정 |
| data/entity, dao, db | Room 모델·쿼리·Singleton | 3단계 예정 |
| data/repository, model | 데이터 접근·모델 | 3단계 예정 |
| util | 날짜·입력 검증 등 필요한 도구 | 실제 필요 시 생성 |

예정 패키지에 빈 클래스나 .gitkeep를 만들어 구현된 것처럼 보이지 않게 한다.

## 버전 결정
| 구성 | 버전 | 이유 |
|---|---|---|
| JDK | 17 | 사용자 지정. Java/Kotlin JVM target도 17 |
| Gradle | 8.11.1 | 사용자 지정, Wrapper SHA-256 검증 고정 |
| AGP | 8.9.2 | Gradle 8.11.1/JDK 17/API 35 지원 안정 패치 |
| Kotlin | 2.1.21 | 안정 패치, AGP 8.9 및 Gradle 8.11.1과 사용 가능 |
| KSP | 2.1.21-2.0.1 | Kotlin 2.1.21 대응 버전 |
| Room | 2.7.2 | Kotlin 2.x/KSP 기반 안정 버전, 실제 DB 생성은 3단계 |
| Core / AppCompat / Activity | 1.16.0 / 1.7.1 / 1.10.1 | API 35 대응, XML/Insets/Activity 기반 |
| Material | 1.12.0 | XML Material 3 Light 지원, SDK 35 유지 |
| Navigation | 2.8.9 | XML 그래프·다중 최상위 목적지·상태 복원 |
| Lifecycle | 2.9.1 | StateFlow lifecycle 수집에 사용할 안정 버전 |
| RecyclerView / ConstraintLayout | 1.4.0 / 2.2.1 | 사용자 지정 화면 구성 기술 |
| Coroutines | 1.10.2 | Kotlin 2.1 계열 대응 |
| JUnit / AndroidX JUnit / Runner / Espresso | 4.13.2 / 1.2.1 / 1.6.2 / 3.6.1 | 로컬 단위·기기 계측 테스트 |

버전 선정의 프로젝트 빌드 검증 증거는 TEST_REPORT에 기록한다.
Room/KSP 의존성 해결은 확인 가능하지만 Entity 처리·DB CRUD는 3단계까지 미검증이다.
공식 근거 https://developer.android.com/build/releases/past-releases/agp-8-9-0-release-notes
및 https://developer.android.com/build/kotlin-support 와 각 라이브러리 릴리스 노트를 참조한다.
프로젝트에는 사용자별 SDK·프록시 경로를 하드코딩하지 않는다.

## Navigation
시작 목적지는 homeFragment.
최상위는 homeFragment, contentListFragment, channelSettingsFragment.
home → add, list → detail action으로 이동하고 시스템·툴바 뒤로 가기는 원래 화면으로 복귀한다.
BottomNavigationView는 NavigationUI로 복수 백 스택 및 재선택 상태를 관리한다.
add/detail에는 하단 메뉴가 없으며 뒤로 가기 흐름만 제공한다.
현 단계는 id 없는 개발용 상세 목적지이며 실제 contentId·수정 모드 인자는 3단계에서 도입한다.

## UI와 접근성
Material 3 Light. 기본 배경 #F8FAFC, Primary #4F46E5 및 지정 채널 토큰을 리소스로 관리한다.
상태는 슬레이트/앰버/시안 계열로 채널 색과 구분하고 이후 텍스트와 함께 표시한다.
카드 반복 대신 28sp 헤드라인, 20dp 여백, 얇은 구분선, 48dp 터치 영역을 사용한다.
본문 14sp, 보조 13sp, 통계 32sp 토큰을 준비했다.
기본 시스템 글꼴을 사용하며 고정 텍스트 컨테이너 높이를 피하고 ScrollView로 큰 글씨를 수용한다.
상단은 systemBars/displayCutout을 반영하고 하단은 NavigationBarView의 시스템 inset과
중복되지 않도록 host에 IME inset을 적용한다. 세컨더리 화면에서는 host가 하단 inset을 보유한다.
실제 기기에서 제스처·3버튼 모드, 회전, 큰 글씨, TalkBack, IME 검증은 아직 수행하지 않았다.
아이콘은 재생 삼각형과 좌우 흐름을 나타내는 단순한 실루엣으로 제작했다.
Adaptive Icon의 중심 안전 영역에 심볼을 배치하고 일반·원형 Adaptive Icon에 모노크롬 레이어를 제공한다.
minSdk 26이므로 별도 구형 런처 폴더를 중복 생성하지 않는다. 일반 브랜드 아이콘 SVG는 docs/branding에 보관한다.

## 오프라인·데이터 정책
네트워크 권한과 외부 API가 없다. DB는 로컬 저장이며 백업은 현재 비활성화했다.
자동 백업으로 DB가 외부에 복사되지 않도록 선택했으며 내보내기/백업 기능은 범위에 없다.
향후 DB 버전 변경은 명시적 migration과 데이터 보존 검증을 동반한다.

## 2단계 현재 구조 — 2026-12-15
앞부분의 '1단계 현재 구현'은 초기 기록이다. 현재는 개발 안내 공통 화면을 제거하고
5개의 실제 XML UI와 ViewBinding으로 교체했다. 각 화면 설명은 SCREEN_DESIGN.md를 참조한다.

Fragment ↔ PreviewViewModel/EditorViewModel StateFlow ↔ PreviewSource(메모리 전용) 흐름이다.
PreviewSource는 ViewModel 내부의 private 필드다. Fragment는 ViewModel의 상태와 명령만 사용한다.
이름에 Preview를 명시해 실제 Room Repository와 구분했다. 화면의 데이터 예시는 PreviewFixtures에서 공급한다.
3단계에서 ViewModel의 데이터 공급을 실제 Repository + Room 모델 매핑으로 교체한다.
이때 UI 미리보기 표시·도구·메모리 저장 코드를 제거하거나 개발 전용으로 분리할 예정이다.
실제 Entity/DAO/AppDatabase/Repository 및 DB 생성은 아직 없다. Kotlin·AGP·의존성 버전은 변경하지 않았다.

모든 Fragment는 BindingFragment에서 onDestroyView에 바인딩을 해제하며,
viewLifecycleOwner의 repeatOnLifecycle(STARTED) 안에서 StateFlow를 수집한다.
등록 입력은 Fragment 범위 EditorViewModel에 보관하고 화면 간 미리보기는 Activity 범위 ViewModel에 둔다.
프로세스가 종료되면 예시 데이터로 재시작한다. 실제 데이터 영속성으로 해석하면 안 된다.

ListAdapter/DiffUtil + 항목 ID, 체크박스 리스너 해제 후 바인딩,
PREVENT_WHEN_EMPTY 복원 정책과 ConcatAdapter의 분리된 안정 ID 공간을 사용한다.
뷰 파괴 시 RecyclerView adapter를 해제하고 다이얼로그를 닫는다.
테스트는 필터·입력·진행률·미리보기 보호·XML 구조·색 대비를 검사하며
기기 UI 실행은 아직 NOT RUN이다.

## STEP 02-R 현재 구조와 서비스 확장
서비스 정의를 올인원 콘텐츠 발행 워크스페이스로 확장했다. 앞선1/2단계 설명은 당시의 구현 기록이다.
현재는6개 Fragment·4개 탭, 미디어/발행/알림 예시, 성장 필터/Canvas와 확장 데이터 모델을 사용한다.
UI의 상태 공급은 기존 PreviewSource/PreviewViewModel/EditorViewModel을 유지하며 실제 Room은 없다.
Fragment ↔ ViewModel StateFlow ↔ PreviewSource 구조로 데이터 책임을 분리했다.
PublishingModels는4개 제작 상태와 독립적인 준비/지연/미디어/리마인더 표시 의미를 담는다.
GrowthModels는 날짜별 누적 스냅샷과 채널별 지표 정책을 담당한다.
GrowthFixtures는 같은 콘텐츠 예시 값에서만 예시 기록을 만들고 실제 성과로 저장하지 않는다.
AreaChartView는 외부 라이브러리 없는 Canvas 표현이며 조회/필터/계산은 뷰 밖에 둔다.
미디어 현재 인덱스는 Fragment saved state, 입력과 알림 선택은 EditorViewModel, 기본 알림은 Activity ViewModel에 둔다.
실제 프로세스 종료 후의 영속성은 보장하지 않는다.

실제 DB 설계는 기존 channels/contents/checklists를 유지하고
content_media/content_reminders/channel_metrics로6개로 확장했다.
내용·파일·예약의 원자성이 다른 점과 Repository 보상 정리를 기술 설계에 명시했다.
설계 완성과 Entity/DAO/AppDatabase 구현은 구분한다.
상세 문서는 DATABASE_DESIGN, MEDIA_STORAGE_DESIGN, PUBLISHING_FLOW, REMINDER_DESIGN, GROWTH_INSIGHTS_DESIGN을 참조한다.
JDK·Gradle·AGP·Kotlin·KSP·Room 버전과 의존성 선언은 변경하지 않았다.

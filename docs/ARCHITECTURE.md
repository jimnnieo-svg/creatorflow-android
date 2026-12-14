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

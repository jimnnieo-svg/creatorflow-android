# STEP05 우선순위 변경 — 온디바이스 OCR 흐름

[OCR_STEP05_PRIORITY.md](OCR_STEP05_PRIORITY.md)를 현재 사용자 요구로 우선한다.
캡처 자동 등록을 주 동선으로 하고 수동 입력은 보조로 전환한다.
단위·누적/시점/기간·추정값·중복/실제 출처 및 기존 데이터 보존 Migration을 별도로 설계했다.
현재는 요구/사전 설계이며 OCR 코드/DB v2/엔진 실행은 미구현·미실행이다. STEP04 범위를 확대하지 않는다.
아래 내용의 STEP03 수동 입력/STEP02-R OCR 검토 문구는 당시 구현과 이력이며 이 신규 요구를 대체하지 않는다.

---

# STEP03 실제 구조

```mermaid
flowchart LR
    UI[6 Fragment / XML / ViewBinding] --> VM[WorkspaceViewModel / EditorViewModel]
    VM --> Repo[WorkspaceRepository]
    Repo --> DAO[WorkspaceDao]
    DAO --> DB[(Room / SQLite 6 tables)]
    Repo --> Files[MediaStore / SafeFiles]
    Repo --> Alarm[ReminderCoordinator]
    Alarm --> Receiver[ReminderReceiver]
    Receiver --> UI
    VM --> Chart[GrowthCalculator / ChartRules]
```

CreatorFlowApp의 AppGraph가 applicationContext·Singleton DB·Repository·파일/알림 조정기를 보유한다.
DI 프레임워크나 서버를 추가하지 않았다. 초기화는 IO scope에서 기본 채널3개를 중복 없이 생성한다.
Room Flow를 Repository에서 표시 모델로 매핑하고 AndroidViewModel의 StateFlow로 수집한다.
Fragment는 DB를 직접 호출하지 않고 repeatOnLifecycle(STARTED)를 유지한다.
BindingFragment는 onDestroyView에서 ViewBinding을 해제하며 RecyclerView adapter·dialog·player도 정리한다.

## 책임

- data/Entities: 6 Entity와 관계 묶음/TypeConverter. data/WorkspaceDao: 바인딩 조회·suspend 쓰기.
- data/WorkspaceRepository: 검증·트랜잭션·샘플 보호·충돌 감지·파일/예약 후처리.
- data/CoreRules: UTC/시간대·DST·알림 후보/오래된 전달 거절·채널별 자료·입력 규칙.
- media/SafeFiles: 플랫폼 독립 스트리밍/부분 파일/안전한 경로/정리.
- media/MediaStore: Android URI·MIME·실제 메타데이터 및 영속 내부 파일.
- reminders/: OS 예약/권한 상태·알림 수신·복구. DB와 OS의 분리된 실패 경계.
- ui/add/EditorViewModel: 회전 시 초안·반입 job·진행/취소·중복 저장 방지·저장 완료 이벤트.
- ui/preview/WorkspaceViewModel: 실제 Repository를 사용하는 활동 범위 상태/필터/성과·기본 설정.
- ui/common/PublishingActions, MediaImages, MediaDialog: 명시적 복사/공유·비동기 제한 크기 이미지·재생/확대.
- ui/growth/: 실제 날짜 간격·누락 분리·Canvas·성과 편집.

ui/preview 패키지의 PreviewContent 등 이름은 기존 표시 모델 호환을 위해 유지했다.
이 이름이 미리보기 실행 경로를 의미하지 않는다. PreviewSource/Fixtures/GrowthFixtures/MediaExamples는
src/test로 이동했고 최종 APK dex에 해당 클래스가 없음을 확인했다.
일반 앱 경로에는 가상 수치·미디어·상태 전환 도구가 없다.

## 일관성과 수명주기

모든 DB 변경은 Repository의 writer Mutex로 직렬화한다. 수정은 updatedAt revision을 비교해 오래된 초안의 덮어쓰기를 거절한다.
콘텐츠/기본 체크/미디어 순서/알림 행은 withTransaction으로 조정한다.
파일과 AlarmManager는 SQLite 트랜잭션의 일부가 아니므로 저장 전 복사, 커밋 후 이전 파일/예약 정리,
앱 시작 시 고아/예약 복구의 보상 정책을 사용한다. 삭제 실패/중단 시 데이터를 복원했다고 주장하지 않는다.
체크박스는 Room 쓰기 전 확정 상태로 돌아가며 실제 DB 갱신을 받은 뒤 변경한다.
기본 알림 선택은 즉시 UI에 반영하고 IO 저장을 직렬화해 빠른 연속 변경의 순서를 보존한다.
DB/OS 예약 오류를 분리하며 OS 예약 실패가 커밋된 콘텐츠의 저장 실패로 표시되지 않게 한다.

분 단위 clockTick을 UI State에 포함해 StateFlow의 동일 값 억제로 D-Day/지연 갱신이 사라지지 않게 했다.
앱 재개 시 시각·파일 접근성과 OS 예약을 갱신한다. 저장된 절대 시각은 시스템 시간대 변경으로 옮기지 않는다.

## 버전 결정

기존 JDK17/Gradle8.11.1/AGP8.9.2/Kotlin2.1.21/KSP2.1.21-2.0.1/Room2.7.2와
Navigation2.8.9/Material1.12.0을 유지한다. KSP가6개 테이블의 v1 스키마와 DAO 구현을 실제 생성했다.
Media3 1.6.1은 compile35/min26과 호환되는 안정 버전의 ExoPlayer/PlayerView를 제공한다.
ExifInterface1.3.7은 카메라 사진의 EXIF 방향/반전을 바로잡기 위해 추가했다.
Room testing2.7.2는 DB와 같은 버전의 계측 테스트 지원이다. 차트 라이브러리·DI·네트워크 라이브러리는 추가하지 않았다.
AAR 메타데이터·KSP·JVM target17·최종 빌드/Lint로 호환을 확인했다. Android 실행은 NOT RUN이다.
버전2/0.3.0은 기존 Debug versionCode1 위 업데이트 조건을 유지하기 위한 앱 버전 변경이다.

## STEP04 안정성 변경

Room v1 Entity/스키마는 동일하다. MetricRecord에 PK/revision을 노출하고 Repository가
MetricWriteResult(Saved/Conflict)와 MetricRevision으로 확인 시점의 변경만 저장한다. 삭제도 revision transaction.
UI는 관리형 MetricEditorDialog→WorkspaceViewModel.write→Repository 순서, Fragment의 직접 DB 접근 없음.
날짜는 MaterialDatePicker UTC day→LocalDate, 회전 draft Bundle 보존.
MainActivity가 system/IME inset을 단독 소유하며 WeekCalendarLayout/StatPairLayout이 폭/글꼴에 대응한다.
미디어 결과 전달 취소의 보상 정리, 알림 권한 race의 조건부 claim 해제, resume/pause ticker를 추가했다.
Debug review suffix/서명 정책은 STEP04_SIGNING_POLICY.md. 새 라이브러리·버전 변경·OCR 구현 없음.

## STEP05 OCR 계층

```mermaid
flowchart LR
 A[SAF / image share] --> B[OcrImageStore: private temporary files]
 B --> C[ScreenshotCollector / OcrEngine]
 C --> D[ML Kit bundled ko + Latin]
 D --> E[StatisticsParser / NumberParser / Measurement]
 E --> F[Session StateFlow / result cards / explicit confirmation]
 F --> G[OcrRepository: canonical key + revision transaction]
 G --> H[Room v2: original 6 + OCR 2]
 H --> I[Flow: home / growth semantic series]
```

Collector<Input,Output>는 쓰기 권한/이미지 형태를 강요하지 않아 향후 API 수집과 분리 가능하다.
OcrEngine은 실제 Android ML Kit, parser/정책은 JVM 검증. MANUAL/OCR/API source와 collectionRef를
measurementKey 충돌 검사와 분리해 중복 집계/무단 overwrite를 막는다. 실제 API 구현은 없음.
기존 XML/ViewBinding/Material/6주요Fragment/4탭 유지. OCR은 관리형 보조 Dialog 흐름이다.
Room v2 Migration/개인 이미지/메모리·취소 경계는 OCR_IMPLEMENTATION.md/ROOM_MIGRATION_STEP05.md.

## STEP06-B Growth Dashboard V2
Growth dashboard screen is XML/ViewBinding and consumes Room metric Flow through the existing WorkspaceViewModel/Repository. GrowthDashboardCalculator is separate from Home's existing aggregation and keeps channel, metric kind, unit, period window, date range, and source semantics intact. It never fills missing dates with zero or sums duplicate observations. Cross-channel view totals require all three records on the same selected date and compatible view basis.
ComparisonLineChartView draws three channel series on a shared date/value scale, with distinct colors, dashes, and point shapes; legend visibility and selected-date values are stateful UI only. Rate comparison uses each channel's first positive recorded value inside the selected interval. OCR revisions update the original Room row under revision check and preserve source/basis; no migration was required.

## STEP06-C PostCabinet branding
The public app label and settings wordmark are PostCabinet (포스트캐비닛). Adaptive icon layers use the user-provided folder mark with charcoal `#262822`, orange `#FF612E`, and olive `#4D5925` as the retained design palette. Legacy package/class/resource identifiers, applicationId, Room schema/database and local data ownership remain unchanged. The source logo is retained under `docs/brand`; Android density variants and a monochrome mask are generated from its silhouette.

## STEP06-F 로컬 아키텍처 확인

STEP06-F는 기존 Kotlin + XML/ViewBinding + MVVM + Repository + Room + Navigation 구성을 유지합니다. 성장 대시보드 계산을 `GrowthDashboardCalculator`로 분리하고 `ComparisonLineChartView`가 계산된 시리즈를 표시합니다. 홈 타임라인은 `HomeTimelineAdapter`로 렌더링합니다. 로컬 비교/QA 변경에서 Room 스키마 또는 사용자 데이터 마이그레이션을 추가하지 않았습니다. 상세 테스트 및 제한은 [STEP06-F 보고서](STEP06F_STUDIO_REDESIGN_REPORT.md)를 참조해 주세요.

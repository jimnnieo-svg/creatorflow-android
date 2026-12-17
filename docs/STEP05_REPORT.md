# STEP05 완료 보고 — OCR 구현 및 클라우드 검증

2026-12-17 Asia/Seoul. feature/step05-ocr, 소스 커밋 `8d4844e988f0c24c1b2cf9b3cc3851857bcea167`.
**실제 기능 코드를 구현하고 클라우드 빌드/JVM/호스트 검증을 완료했다. Android 엔진·실제 통계 캡처 정확도·기기 실행은 NOT RUN이다.**

## 1. 작업 목표

최신 main9e1676c 기반에서 수동 입력 중심 성장 화면을 온디바이스 캡처 인식·카드 확인·실제 DB 저장 중심으로 전환한다.
기존 인디고/바이올렛, XML/ViewBinding/Material3,6개 주요 Fragment/4탭,129개 회귀 및 사용자 데이터를 보존한다.
원격 Push·PR·main Merge·STEP06은 별도 승인 전 진행하지 않는다.

## 2. 구현 완료 항목

- bundled ML Kit Korean/Latin16.0.1의 실제 recognizer.process 호출. 가상 결과/fixture는 제품 경로에 없다.
- 갤러리/SAF 복수8장·외부 앱 SEND/MULTIPLE, content URI/MIME 검사·원본 bytes SHA-256·앱 내부 임시 저장.
- 미리보기, EXIF 정규화,90도 회전, 드래그/중앙 영역 자르기, 원본 복원, 이미지별 재분석.
- YouTube/Instagram/Naver Blog 플랫폼·한국어/영어 label/좌표/수치/단위/날짜·7·28·30일/명시 구간 parser.
- 조회수/구독자/팔로워/이웃/시청 시간/좋아요/댓글/도달/저장/공유/방문자11지표와 채널별 허용 집합.
- 통계 카드 선택/제외·미확인 필드만 기본 편집·정정 이력·원문/추정/비율·기준/구간 표시.
- Loading/실패/부분 성공/중복/기존값 충돌·변경 확인/저장 실패/실제 transaction 성공 상태 구분.
- SHA 중복/같은 측정 key/상충 이미지/기존 MANUAL·향후 API/삭제·stale revision 보호.
- Room v1→2 명시적 Migration/기존6+보조2테이블/실제 schema2.json/Flow를 통한 홈·성장 갱신.
- 저장 후 실제 대상 채널·지표·기준 series 선택. 기간/누적/보유/순증감·시간 차트 분리, 음수·추정 표시.
- 수동 기본4지표 등록은 보조/fallback. OCR 외 복제/백업/템플릿 등 편의 기능을 추가하지 않았다.

## 3. 생성 및 수정 파일

실제 전체 변경 목록 [STEP05_CHANGED_FILES.txt](STEP05_CHANGED_FILES.txt), 현재 파일 [PROJECT_TREE.md](PROJECT_TREE.md).

- ocr/: OcrEngine/MlKitOcrEngine, PerformanceCollector/ScreenshotCollector, OcrImageStore,
  StatisticsParser/NumberParser/Measurement/OcrConflictPolicy/OcrRepository/OcrSessionViewModel,
  OcrDialogFragment/CandidateEditorDialog/CropPreviewView/OcrUiLabels.
- data/: Entity/DAO/AppDatabase/Migrations/기존 WorkspaceRepository mapping·안전 조회, 실제 schema2.json.
- MainActivity/Manifest: 이미지 공유 수신/검증·중복 소비, INTERNET 제거.
- GrowthModels/WorkspaceViewModel/GrowthInsights/Home/Settings/AreaChartView: 의미별 상태/시리즈·실제 기록 표시.
- XML3개, growth header, strings/dimens, Version Catalog/Gradle0.5.0 및 bundled2의존성.
- 신규 JVM4클래스60개/Android5클래스18개, scripts/verify_ocr_migration.py.
- AGENTS/README 및 설계·기록·추적 문서/실제 증빙을 갱신했다.

## 4. 기술적 의사결정 및 이유

[OCR 구현/설계](OCR_IMPLEMENTATION.md), [Migration](ROOM_MIGRATION_STEP05.md) 참고.
기존 AGP8.9.2/Kotlin2.1.21/KSP2.1.21-2.0.1/Room2.7.2/Gradle8.11.1/JDK17/API26·35·35 유지.
ML Kit16.0.1 Korean/Latin은 Maven 고정 bundled 모델이며 APK 내 Kore/Latn 모델 assets를 확인했다.
모델 다운로드/서버 없이 분석하도록 구현하고 실제 INTERNET/광범위 갤러리·파일 권한이 없는 APK를 확인했다.
모델 포함으로 APK 크기가 늘었으며 임의 크기/성능/정확도를 주장하지 않는다.

수집은 typed Collector<Input,Output>, 인식은 OcrEngine, 해석은 JVM parser, 최종 쓰기는 별도 Repository다.
향후 API가 이미지 hash/box를 가짜 생성하지 않도록 Output도 generic이며 실제 API 인증·수집·서버는 없다.
MetricSource MANUAL/OCR/API/collectionRef와 공통 measurementKey로 출처 간 중복 집계/자동 overwrite를 방어한다.
COUNT와 시간/백분율, 누적·시점·기간 합계·순증감을 분리한다. 비율은 annotation이며 COUNT로 저장하지 않는다.
기존 manual picker/129개 계약은 그대로, 확장11지표는 OCR/growth picker에서 사용한다.

## 5. 실제 오류와 해결

- root dependencies 조회 실패: :app 대상으로 변경해 해결.
- 신규 UNKNOWN key 예외 종류 불일치로175개 중1개 실패: 입력 검증 IllegalArgumentException으로 통일.
- Lint6오류: lifecycle observer 위치, Canvas 할당, 중복 배경, 미사용 리소스, 공간 API, 메시지 구성 수정.
- 전체 기간 문구를 rolling 기간으로 중복 판정해 lifetime 테스트 실패: lifetime 문구를 기간 문맥에서 제외하고
  실제 상충 문맥만 UNKNOWN. 추가 경계 테스트 후 통과.
- 기존 read-only 홈의 AGP analytics 경고/ADB 시작 실패는 환경 제약이며 앱 Lint 결과와 구분한다.
실제 실패/성공 로그와 수정 기록은 ERROR_LOG.md/evidence/step05. 테스트 삭제·완화/Lint suppression·baseline 없음.

## 6. 실제 빌드 결과

최종 실제 명령: `./gradlew assembleDebug testDebugUnitTest lintDebug assembleDebugAndroidTest` → BUILD SUCCESSFUL, 종료0.
최종 로그 `evidence/step05/delivery-validation.log`. 네 개 태스크를 같은 실행에서 수행했다.
Debug 앱 APK/test APK 생성. 실제 APK badging/signature/permissions·bundled 모델 파일 목록 보존.

## 7. 테스트 결과·실행 명령

| 명령/층 | 실제 결과 | 경계 |
|---|---|---|
| ./gradlew testDebugUnitTest | PASS **189실행** / fail0 error0 skip0 | 기존129 파일 바이트 그대로 + 신규60 |
| 신규 JVM | 숫자16/플랫폼·날짜·좌표25/측정·집계12/출처 충돌7 | 합성 text/box parser 테스트, 실제 OCR 아님 |
| ./gradlew lintDebug | PASS **0 errors / 0 warnings** | 규칙 완화 없음 |
| ./gradlew assembleDebug | PASS | APK 생성/서명 검증 |
| ./gradlew assembleDebugAndroidTest | PASS **61개 컴파일** | 기존43+Migration2/Repo10/Engine2/UI3/Image1=18 추가 |
| python3 scripts/verify_room_schema.py | PASS10개 | 기존 v1 호스트 DDL |
| python3 scripts/verify_ocr_migration.py | PASS10개 | 실제 Migration SQL+v1/v2 DDL 호스트 검사 |
| ./gradlew connectedDebugAndroidTest | **NOT RUN** | Android 실제 실행0개 |
| 실제 ML Kit/SNS 캡처 정확도 | **NOT RUN** | 엔진0회/실제 캡처0장, 임의 정확도 없음 |

JUnit XML/요약/기존 소스 byte 검사/실패·성공 로그/Lint XML과 txt/호스트 로그를 보존했다.
UP-TO-DATE 실행/계측 APK 생성/호스트 SQLite를 실제 Android 엔진/Room 실행 PASS로 세지 않았다.

## 8. UI 검증 결과

XML/ViewBinding·Kotlin·리소스·Lint 및 기존 STEP04 정책/구조 JVM 회귀 통과.
OCR 버튼/빈 상태·Dialog 회전/잘못된 공유 URI 테스트 작성·컴파일. 실제 UI/접근성/기기 캡처 비교는 NOT RUN.
원문에 있는 값은 유지하고 확인된 값 재입력을 요구하지 않는다. 같은 이미지의 미확인 공유 필드만 확인 결과 반영.
선택 후 자동 분석, 이미지 조정은 재분석으로 명시했다. 실패 시 수동 fallback은 기존 입력 기능이다.
실제 기기 스크린샷·시연 영상·가짜 인식 성공 자료를 생성하지 않았다.

## 9. APK·서명·제한 사항

- 검토 파일: `/workspace/creatorflow-artifacts/step05/CreatorFlow-step05-review-debug.apk`.
- [스마트폰 직접 다운로드](https://raw.githubusercontent.com/jimnnieo-svg/creatorflow-android/d0260b97465654b778125686ad84562d3342de39/CreatorFlow-step05-review-debug.apk), 별도 artifact branch `artifacts/step05-review`에 보존.
- 빌드 파일: `app/build/outputs/apk/debug/app-debug.apk`, 두 파일 전체 바이트 일치.
- `com.jimin.creatorflow.review` / `0.5.0-review` / versionCode4.
- minSdk26 / compileSdk35 / targetSdk35 / 실제 용량 **56,356,918 bytes (53.75 MiB)**.
- SHA-256 `63cec316fa22b5103df9ad522088b1ef13a11916e25f7ab1552e4b759b223e97`.
- apksigner verify PASS, 인증서 SHA-256 `0b3104b7ad80fda56fc22c993d68e43cb98a8c6c534a986246249a9a38fca1be`.
- 공개 URL 재다운로드본 56,356,918 bytes, 로컬 빌드와 SHA-256 동일 및 `cmp` 전체 바이트 일치. 공개/로컬 `apksigner` 인증서 동일. [`공개 다운로드 검증 증빙`](evidence/step05/public-apk-download-verification.json).
- STEP04 review와 동일 패키지/인증서, code3→4 및 Migration 구현으로 업데이트 조건 충족.
  **실제 업데이트 설치/사용자 DB Migration 성공은 NOT RUN**.
- 원래 com.jimin.creatorflow 앱과는 다른 패키지/인증서이므로 원래 앱 업데이트 미지원. 기존 앱/데이터 삭제 금지.
- 실제 Manifest 권한: POST_NOTIFICATIONS / RECEIVE_BOOT_COMPLETED / SCHEDULE_EXACT_ALARM /
  review 앱 자체 signature receiver 권한. INTERNET/READ_MEDIA/전체 갤러리/MANAGE_EXTERNAL_STORAGE 없음.
- 기존 STEP04 APK SHA d60c45267720fcfdb4947ea6136849921b68bd4b5979281864a203ac99255305 및 이전 APK/키 보존.
- 키/비밀번호/원문/개인 이미지·로그는 저장소 밖/비공개 경로에 보존. 공개 업로드 없음.

실제 캡처가 없어 SNS 앱 버전/레이아웃별 정확도·속도·메모리·완전한 오프라인 추론을 실측하지 못했다.
모호한 숫자/기준/연도·날짜/채널은 사용자 확인을 요구한다. 모든 통계 화면에 대한 자동 확정을 보장하지 않는다.
새 캡처는 최대8장/각25MB,2048px bounded decode. ML Kit 현재 Task가 끝난 뒤 취소·bitmap 정리되어 즉시 추론 중단은 아니다.
회전 draft 유지, process kill 이후 미저장 OCR draft 복원은 미지원. 고아는 다음 시작 시24시간 경과 항목 정리.
이미 처리한 원본의 대상 채널이 다르면 기존 journal을 조용히 옮기지 않고 저장 거부한다.
수동 보조는 기존 누적/보유 수4지표, 기간/시간 수정은 캡처 재분석/확인 경로다.
상세 실제 검증 계획은 DEVICE_QA_STEP05.md, STEP06은 착수하지 않았다.

## 10. Git 상태 및 변경사항

브랜치 feature/step05-ocr, 기준 main9e1676c, 소스 로컬 커밋 `8d4844e988f0c24c1b2cf9b3cc3851857bcea167`.
문서/검증 증빙은 별도 로컬 commit. 최종 commit은 git log/완료 응답을 따른다.
원격 Push/PR 생성/main Merge/기존 이력 삭제/강제 Push를 수행하지 않았다. 원격 main은 STEP04 상태다.
민감정보·인증·키·비공개 원문·개인 미디어·키스토어·local.properties·캐시 공개 제외를 검사한다.
검사는 경로/알려진 패턴/원문 hash/실제 비공개 signing 값 대조이며 모든 개인정보를 탐지한다는 주장은 하지 않는다.

## 11. 후속 계획

사용자 승인에 따라 feature 원격 Push, main PR, STEP05 APK 별도 배포 및 PR 검토 후 main Merge를 진행한다. STEP06은 아직 승인되지 않았고 시작하지 않는다. Windows 로컬 Codex 환경 설정과 QA 계획은 [STEP 06 인계 안내](STEP06_LOCAL_CODEX_HANDOFF.md)를 따른다.
STEP06에서 실제 Galaxy S25+ 설치/데이터 보존/Room/ko·en 실제 캡처/오프라인/공유·이미지 조정/전체 UI 회귀/정확도 증빙을 확보한다. 실제 SNS 통계 캡처는 허가된 자료를 비공개 보관하고 정답/실행 결과를 분리한다. 실제 source API/서버 구현은 범위 밖이다.

## 12. 완료 범위와 종료

STEP05 기능·클라우드 검증은 완료했다. 배포와 main 반영 결과는 완료 후 별도 기록한다.
실제 엔진/Android 런타임 검증을 완료로 표시하지 않으며 STEP06은 별도 사용자 승인 전까지 시작하지 않는다.

원격 PR과 APK 배포 이력은 [STEP05 원격 반영 및 배포 기록](STEP05_PUBLICATION_REPORT.md)을 참고한다.

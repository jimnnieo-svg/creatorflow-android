# PostCabinet STEP06-H 최종 집중 QA 보고서

작성일: 2026-12-19 (KST)  
기기: Samsung Galaxy S25+ (SM-S936N), Android 17  
대상: `com.jimin.creatorflow.review.step06` QA 앱  
범위: 신규 개발 없이 기존 미검증 항목의 실기기 확인

## 결과 요약

이번 실행에서는 생성한 QA 사진 1장이 등록 화면의 첨부 항목과 미리보기로 표시되는 것을 확인했습니다. 복수 사진 선택기에서는 두 장 선택 상태가 나타났지만, 앱으로 돌아온 화면에서 두 장 모두 등록됐다는 증거는 확보하지 못했습니다. 따라서 복수 선택은 성공으로 처리하지 않았습니다. 영상 파일은 기기 저장소의 QA 폴더에서 확인되고 파일 메타데이터가 읽혔지만 앱 첨부·재생까지 검증하지 못했습니다.

2026-12-19 09:02 KST 재확인에서도 Galaxy S25+는 ADB에 나타나지 않았습니다. 기본 ADB 서버의 `devices -l` 확인은 7초 timeout이었습니다. 다른 로컬 ADB 사용자를 끊지 않도록 격리 서버를 포트 5038에서 시작했고 서버 시작은 성공했지만, 해당 서버의 `devices -l` 목록은 비어 있었습니다. 따라서 이번 재개에서는 실기기 상호작용을 수행하지 못했습니다. 기존 앱, 사용자 데이터, 권한 설정을 변경하거나 앱을 제거하지 않았습니다.

2026-12-19 09:02 KST 이후 사용자에게 USB 재연결과 RSA 허용을 요청했습니다. 응답 대기 중이며, 새 기기 접속 전에는 추가 실기기 검증을 실행하지 않았습니다.

사용자가 재연결과 RSA 허용 완료를 알린 뒤 2026-12-19 09:10 KST에 다시 확인했으나, 격리 ADB 서버 5038의 기기 목록은 여전히 비어 있었습니다. 기본 ADB 조회는 8초 timeout이었고 Windows의 현재 연결된 장치 목록에서도 Samsung/Android/ADB 항목이 확인되지 않았습니다. USB의 파일 전송 모드와 디버깅 설정 확인 후 재연결을 요청했습니다. 기기 연결이 확인되기 전까지 테스트는 시작하지 않았습니다.

2026-12-19 09:26 KST에 Windows USB 드라이버를 추가 진단했습니다. 삼성 공식 배포본 v1.9.5.0 (37,216,544 bytes)을 다운로드하고 Authenticode 서명 `Valid`, 서명자 `Samsung Electronics`를 확인한 후 설치를 실행했습니다. 설치 프로그램 종료 코드는 1107296256으로 정상 종료 코드라고 단정할 수 없지만, DriverStore에 `ssudadb`, `ssudbus`, `ssudmdm` 패키지 디렉터리가 생겼고 세 카탈로그 서명은 모두 `Valid` (Microsoft Windows Hardware Compatibility Publisher)였습니다. 사용자가 재연결 및 파일 전송 모드를 확인한 뒤에도 ADB 5038 목록과 Windows 현재 장치 조회는 비어 있었습니다. `pnputil /scan-devices`는 표준 권한 및 상승 요청 후 모두 `Access is denied`로 실패했습니다. 따라서 USB 데이터 링크 자체가 아직 호스트에서 열거되지 않는 상태로 남았습니다.

통화 상태표시와 경과 시간만 보이는 첨부 화면은 사용자의 지침에 따라 제외하지 않았습니다. 캡처에는 전화번호나 연락처 이름이 없습니다.

## USB 연결 진단

삼성 공식 USB 드라이버 1.9.5.0을 설치하고 Authenticode 및 DriverStore의 세 카탈로그 서명을 검증했습니다. 사용자는 파일 전송 모드를 확인했다고 응답했지만, Windows PnP와 격리 ADB 서버 5038에서 휴대폰이 계속 보이지 않습니다. 장치 재검색 명령은 권한 거부로 실행되지 않았습니다. 진단 명령과 버전, 결과는 [`SCREENSHOTS/STEP06H/USB_DIAGNOSTIC_LOG.md`](SCREENSHOTS/STEP06H/USB_DIAGNOSTIC_LOG.md)에 남겼습니다. 다음 단계는 다른 데이터 케이블 또는 USB 포트를 통한 재연결 확인입니다.

## 검증 상세

| 항목 | 상태 | 실제 확인 및 제한 |
|---|---|---|
| QA 이미지 선택·첨부 | PASS (단일 1장) | 생성한 `qa_media_photo_1.jpg`가 등록 화면에 파일명·크기·종류·해상도와 함께 표시됨. 실제 화면 캡처를 보존함. |
| 복수 이미지 선택 | BLOCKED | Android 문서 선택기에서 2개 선택을 표시했으나, 앱 복귀 화면은 첫 번째 이미지 1개만 확인 가능했음. 두 번째 항목이 저장/표시되는지 확정할 추가 화면 검증을 못 함. |
| 이미지 미리보기 | PASS (단일 1장) | QA 라벨이 표시된 테스트 이미지가 등록 화면에 렌더링됨. 실사용 이미지가 아님. |
| 이미지 교체·삭제·저장 후 재실행 | NOT RUN | CRUD 저장 및 재실행 뒤 첨부 유지 흐름은 완료하지 못함. |
| QA 영상 기기 파일 확인 | PASS (파일만) | 테스트 영상은 생성한 `PostCabinetQA` 폴더에 복사됐고 MediaStore에서 `video/mp4`, 길이 6,852ms로 확인됨. 앱 첨부의 증거가 아님. |
| 영상 앱 첨부·재생·탐색 | NOT RUN | Android 미리보기에서 외부 앱 선택은 진행하지 않았고, 앱 내 재생/탐색을 확인하지 못함. |
| 콘텐츠 CRUD 및 Room 영속성 | NOT RUN (이번 집중 QA) | 이번 실행에서 새 QA 콘텐츠의 등록·수정·삭제와 재실행 유지까지 완료하지 못함. 앞서 STEP06-F 보고서의 QA 샘플 재실행 확인은 별도 기존 결과로 유지함. |
| 제목·캡션·설명·해시태그 복사 | NOT RUN | 이번 실행에서 복사 완료 피드백을 확인하지 못함. |
| Android SNS 공유 시트 | NOT RUN | 외부 전송 없이 시트 진입을 이번 실행에서 확인하지 못함. |
| 발행 완료 및 날짜별 기록 | NOT RUN | 이번 집중 실행에서는 새 발행 기록을 생성·조회하지 못함. |
| 발행 알림·상세 이동·일정 변경 취소 | BLOCKED | 이전 ADB 조회에서 QA 앱 `POST_NOTIFICATION` 권한이 `ignore`로 확인됨. 권한을 임의 변경하지 않았으며, 실제 수신/딥링크는 확인 불가. 사용자가 기기 연결이 어렵다고 알려옴. |
| 합성 OCR 이미지로 엔진부터 DB 저장까지 | NOT RUN | QA 전용으로 “실제 통계 아님” 표기 이미지 3개를 준비했으나 이번 실기기 세션에서 앱 OCR 처리·수정·저장을 실행하지 못함. OCR 정확도나 DB 저장 성공으로 간주하지 않음. |
| 실제 YouTube / Instagram / Naver 통계 OCR | NOT RUN | 실제 계정 통계 캡처를 이번 실행에서 처리하지 않음. 합성 자료는 실제 플랫폼 성능 증거가 아님. |
| 충돌·ANR 반복/장시간 검사 | NOT RUN | 짧은 QA 세션 외에 장시간 안정성 검사는 실행하지 않음. |
| 개인정보 검토 | PASS (확보 캡처 1장) | `01_photos_after_selection.png`를 직접 확인함. 통화 상태 아이콘/경과 시간 외 전화번호·연락처 이름 및 SNS 계정 정보 없음. |

## 기존 검증 결과와의 구분

소스 수정은 이번 QA에서 하지 않았으므로 이전 단계 검증을 재실행하지 않았습니다. STEP06-F에서 기록된 `testDebugUnitTest` 202개 PASS와 Galaxy S25+ `connectedStep06AndroidTest` 64개 PASS는 해당 시점의 결과로 유지됩니다. 이는 위 수동 미완료 흐름을 통과했다는 의미가 아닙니다. 기존 `lintDebug`는 34 errors / 0 warnings 실패 상태이며, 기존 기록상 의존성·AGP 버전 권고입니다. 이번 실행에서는 Lint를 재실행하지 않았습니다.

## APK 정보

- 파일: `PostCabinet-0.5.0-step06-qa.apk`
- 패키지: `com.jimin.creatorflow.review.step06`
- 버전: `0.5.0-step06-qa` / versionCode 4
- 크기: 56,424,183 bytes
- SHA-256: `5BAAB019BA20468A788A8C1B7D6E7A257398FC6519508E5453179DE76300A695`
- 서명 인증서 SHA-256: `a84bf80dff502b0c0ee303ebaff86ab3404e211b7da787336c26cd19a372b8fb` (기존 STEP06-F 기록)

이번에는 APK를 수정하거나 재빌드하지 않았습니다.

## 증빙 목록

| 파일 | 캡처 시각 (파일 메타데이터, KST) | 목적 |
|---|---|---|
| `docs/SCREENSHOTS/STEP06H/01_photos_after_selection.png` | 2026-12-19 08:40:35 | 두 장 선택 후 앱 복귀 화면. 첫 번째 QA 이미지 첨부는 보이나 두 번째 첨부는 확인 불가. |

기기 내 QA 미디어 파일은 `Pictures/PostCabinetQA` 및 `Download/PostCabinetQA`에 생성했습니다. 이 경로는 이번에 만든 전용 테스트 폴더입니다. 현재 ADB 명령이 응답하지 않아 해당 폴더의 최종 정리 여부를 확인하지 못했으며, 실제 사용자 폴더나 원본 파일은 건드리지 않았습니다.

## 남은 제한 및 재개에 필요한 조건

실기기 집중 QA를 완료하려면 Galaxy S25+가 USB ADB에서 안정적으로 온라인 상태여야 합니다. 발행 알림 검증에는 QA 앱의 알림 허용이 필요하며, 권한 요청은 사용자가 휴대폰에서 직접 허용해야 합니다. 그 후 복수 사진, 앱 내 영상 재생/탐색, 새 QA 콘텐츠 CRUD/영속성, 복사/공유, 발행 알림 및 합성 OCR end-to-end를 다시 진행할 수 있습니다. 실제 플랫폼 통계 OCR은 비식별 실계정 캡처가 제공될 때에만 별도 검증할 수 있습니다.

외부 SNS 게시, 기존 사용자 앱 삭제, 사용자 데이터 초기화, 원격 Push 및 Merge는 수행하지 않았습니다.

## STEP06-H 로컬 에뮬레이터 확인 — 2026-12-19

사용자 요청에 따라 USB 진단은 반복하지 않고 Windows Android 에뮬레이터 경로를 확인했습니다. Android Emulator 36.4.9.0, API 35 Google APIs x86_64 이미지, WHPX 가속기를 확인했고 전용 `PostCabinet_QA_API35` AVD를 구성했습니다. 가상 기기는 부팅되지 않았습니다. 에뮬레이터가 userdata 파티션 생성에 7,372.80MB 여유 공간을 요구했으나 AVD 경로의 실제 여유 공간은 약 4,008.71MB였습니다. AVD의 데이터 용량 설정을 줄여 재시도했지만 에뮬레이터가 요구하는 공간은 줄지 않았습니다. 기존 AVD나 사용자 파일은 삭제하지 않았습니다.

따라서 이번 재개에서 에뮬레이터를 통한 복수 사진 첨부, 영상 첨부·재생, CRUD/Room 재실행 유지, 복사·공유, 발행 완료, 알림, 합성 OCR 인식·저장, 앱 반복 실행/충돌 검증은 모두 **NOT RUN**입니다. QA 사진·영상과 `실제 통계 아님`이 명시된 합성 통계 이미지가 저장소의 `FINAL_SUBMISSION/QA_FIXTURES/`에 준비되어 있지만, 이번 실행에서 에뮬레이터에 넣어 처리하지 않았습니다. 합성 자료를 실제 SNS 계정 통계의 OCR 정확도 증거로 취급하지 않습니다. Galaxy S25+ 실기기 결과는 앞선 해당 실기기 세션의 캡처·검증만 별도로 유지하며, 이번 에뮬레이터 QA 결과와 합산하지 않습니다. 실제 계정 데이터 검증도 별도 NOT RUN입니다.

최종 검증 명령은 설치된 JDK 17.0.12와 Gradle Wrapper 8.11.1로 실행했습니다. `assembleDebug testDebugUnitTest lintDebug` 첫 실행은 사용자 Gradle 캐시의 Kotlin DSL `metadata.bin`이 누락되어 실패했습니다. 누락된 단일 캐시 디렉터리를 삭제하지 않고 백업 이름으로 격리한 뒤 재실행했으나 Gradle은 daemon 시작 메시지 이후 결과를 내지 않고 정지하여 중단했습니다. 이번 재개에서 새 빌드·JVM 테스트·Lint 결과는 **BLOCKED/미확정**으로 기록합니다. 기존 STEP06-F 성공 결과인 JVM 202개 PASS, Galaxy S25+ 계측 64개 PASS는 그 실행 시점의 결과로만 보존하며, 이번 재실행의 성공으로 표시하지 않습니다. 기존 Lint 34 errors / 0 warnings 결과 역시 이전 실행 결과입니다.

APK 소스 변경과 재빌드는 없었습니다. 기존 검토용 APK의 SHA-256은 `5BAAB019BA20468A788A8C1B7D6E7A257398FC6519508E5453179DE76300A695`입니다. 이번 보고서 갱신에는 에뮬레이터 공간 부족 및 Gradle 재실행 정지 결과를 추가했습니다.

## STEP06-H 최종 제출 재점검 — 2026-12-19 10:45 KST

### 빌드·자동 테스트

| 항목 | 결과 | 근거 |
|---|---|---|
| `assembleDebug` | PASS (UP-TO-DATE) | Gradle 8.11.1 / JDK 17.0.12. 기존 산출물을 유지했고 이번 명령은 새 APK를 다시 만들지 않았습니다. |
| `testDebugUnitTest` | PASS (UP-TO-DATE) | 기존 XML 결과 18 suite / 202 tests / failures 0 / errors 0 / skipped 0 확인. |
| `lintDebug` | FAIL | 34 errors / 0 warnings. 현행 소스 오류 대신 AGP 1개와 GradleDependency 33개 업데이트 권고로 확인했습니다. 호환성 미검증 버전은 올리지 않았고 규칙을 끄거나 suppress하지 않았습니다. |
| `connectedStep06AndroidTest` | BLOCKED | ADB 격리 서버 5038 `devices -l` 목록이 비었습니다. 요청에 따라 USB 복구 진단은 반복하지 않았습니다. |
| 에뮬레이터 수동 기능 QA | NOT RUN | `PostCabinet_QA_API35`는 7,372.80MB userdata 여유 공간을 요구했고 AVD 경로 여유는 약 4,008.71MB여서 부팅 불가. |

첫 번째 Gradle 시도는 Kotlin DSL 캐시 `metadata.bin` 누락으로 실패했습니다. 누락된 캐시 폴더를 삭제하지 않고 백업 격리한 뒤 오프라인 시도에서는 SDK 환경 변수가 없어서 실패했습니다. JDK 17과 SDK 경로를 프로세스 환경에 지정해 온라인 재실행했고, Android assemble과 202개 JVM 결과는 UP-TO-DATE로 확인했으며 Lint 34 errors로 종합 명령은 실패 종료했습니다. 소스 변경은 하지 않았습니다.

### 실제 기기 및 계정 데이터와의 구분

이번 마지막 USB ADB 조회 결과는 기기 없음입니다. 이 세션에서 Galaxy 실기기의 신규 기능 검증은 실행하지 않았습니다. 이전 Galaxy S25+ 계측 64개 PASS와 앞선 실기기 캡처는 해당 시점의 증빙으로만 유지합니다. 에뮬레이터 기반 미디어·CRUD·영속성·복사/공유·발행·알림·합성 OCR 저장은 NOT RUN입니다. 실제 YouTube/Instagram/Naver 계정 통계 OCR도 NOT RUN이며 QA 합성 이미지로 실제 통계 인식 정확도를 주장하지 않습니다.

### 제출 APK 확인

기존 APK: `PostCabinet-0.5.0-step06-qa.apk`; package `com.jimin.creatorflow.review.step06`; versionCode 4; versionName `0.5.0-step06-qa`; 크기 56,424,183 bytes; SHA-256 `5BAAB019BA20468A788A8C1B7D6E7A257398FC6519508E5453179DE76300A695`. `apksigner` 검증 PASS, APK Signature Scheme v2, signer Android Debug certificate SHA-256 `a84bf80dff502b0c0ee303ebaff86ab3404e211b7da787336c26cd19a372b8fb`. 기존 앱/DB/서명 설정은 변경하지 않았습니다.

최신 ZIP `PostCabinet_FINAL_SUBMISSION_STEP06H_2026-12-19.zip`을 압축 해제해 609개 파일의 SHA-256을 모두 확인했습니다. 패키지 내의 보조 STEP06H PDF는 이전 보고 시점 파일이고, 최신 상태는 이 Markdown 보고서와 `TEST_REPORT.md`에 기록되어 있습니다.

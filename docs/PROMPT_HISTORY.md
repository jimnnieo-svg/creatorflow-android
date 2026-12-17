# 실제 프롬프트 기록

실제로 확인 가능한 사용자 프롬프트만 기록한다. 각 단계의 목적·결과·후속 수정은 실제 작업에 따라 갱신한다.
학생 신원 정보가 포함된 원문은 공개 Git 대상에서 제외한다.

## 공통 개발 지침
원문 docs/prompts/COMMON_GUIDELINES.md.
목적 기술·디자인·데이터·Git·테스트·제출 기록의 공통 기준 확정.
결과 지침 이해 및 기술 충돌 검토를 답변했고 프로젝트 생성은 보류했다.
후속 사용자 STEP01에서 1단계 구현을 승인했다. 별도 수정 요청은 없었다.

## 1. 초기 개발
원문 로컬 docs/private/STEP01_original.txt (첨부 파일을 바이트 그대로 복사, Git 제외).
공개 사본 docs/prompts/STEP01.md (학번·이름이 포함된 ZIP 이름만 비식별 처리).
목적 초기 프로젝트·화면 이동·설계·빌드 및 과제 요구사항 관리 기반 마련.
결과 실제 소스/리소스/문서 생성. 현재 단계 실제 빌드·테스트 결과는 TEST_REPORT에 기록.
추가 수정 요청은 아직 없음. 작업 중 발생한 수정은 ERROR_LOG에 실제 증거로 기록한다.

## 2. 화면 구현
실제 원문 docs/prompts/STEP02.md. 첨부 파일을 그대로 복사했다.
별도 원본 docs/private/STEP02_original.txt 및 체크아웃 외부 비공개 사본도 보존했다.
목적 5개 화면의 XML UI/UX, RecyclerView, 입력·상태 UI와 Navigation 구현.
결과 실제 화면/어댑터/미리보기 계층/문서 구현, 단위 35개 PASS, Lint 0건, 두 APK 빌드 성공.
추가 사용자 수정 요청은 아직 없다. 내부 오류 수정은 ERROR_LOG와 실제 실패 로그에 기록했다.
Room/실제 CRUD와 원격 Push·PR은 이 프롬프트의 승인 범위에서 제외됐다.

## 3. 기능 구현
NOT STARTED. 실제 프롬프트 미수신.

## 4. 오류 해결
별도 단계 프롬프트는 미수신. 개발 중 오류는 ERROR_LOG에 발생 시점별로 기록한다.

## 5. 기능 개선
NOT STARTED. 실제 프롬프트 미수신.

## 6. 최종 검증
NOT STARTED. 실제 프롬프트 미수신.

환경 온보딩 과거 대화를 이 문서의 단계별 개발 프롬프트로 추정·재구성하지 않는다.
최종 PDF는 6단계의 실제 원문·목적·결과·추가 수정 기록을 바탕으로 비공개 제출용으로 만든다.

## 1단계 후속 — Git 초기 반영 승인
실제 원문 prompts/STEP01_GIT_APPROVAL.md.
목적 초기 main·커밋·Push를 승인하고 다음 단계 로컬 브랜치를 준비한다.
결과 사전 파일·민감정보·ignore·프롬프트 보존·테스트 증거를 검증했다.
이번 커밋에 승인 원문과 사전 확인 기록을 포함하며 Push 결과는 실행 뒤 원격 refs로 검증한다.
2단계 개발 프롬프트는 아직 수신하지 않았고 제품 소스는 변경하지 않는다.

## 2단계 추가 — STEP 02-R
사용자가 실제 스마트폰 설치 검토 후 UI 시안과 추가 발행 워크스페이스 요구를 제공했다.
실제 원문 docs/prompts/STEP02R.md. 원본은 docs/private/STEP02R_original.txt와
체크아웃 외부 비공개 사본에 바이트 그대로 보존한다.
목적 기존 안정 구조를 유지하면서 브랜드·밀도·미디어 중심 UI와 성장/발행/알림 설계를 개선한다.
결과6개 화면·4개 탭·확장 미리보기 모델·Canvas 성장 화면 및6개 테이블/미디어/예약 설계 문서를 작성했다.
실제 빌드·테스트·추가 수정 결과는 TEST_REPORT, ERROR_LOG 및 STEP02_REDESIGN_REPORT에 연결한다.
후속 요청 없이 내부 리뷰·테스트로 수정한 사항을 실제 로그와 구분해 기록한다.
원격 Push/PR 갱신·Merge·실제 Room/STEP03은 이번 프롬프트에서 승인하지 않았다.

## STEP 02-R 배포 및 ADB QA 추가 승인 — 2026-12-15
사용자 최신 요청의 문구/목록을 [공개 가능 원문](prompts/STEP02R_PUBLICATION_QA_APPROVAL.md)에 보존했다.
개인정보가 포함된 이전 프롬프트 원문은 여전히 docs/private와 별도 비공개 백업에 보존하며 Git에서 제외한다.
승인 범위는 feature Push·기존 PR #1 갱신·별도 APK·CreatorFlow 한정 ADB QA다.
main Merge·STEP03·새 PR 생성은 금지다.

추가 사용자 메시지 원문 `디버깅 연결 완료`. 연결 방식 확인 질문에 대한 실제 답변은
`내 PC에 USB로 연결함`이었다. 클라우드 ADB를 다시 조회했으나 기기/mDNS 목록은 비어 있었다.
로컬 PC USB와 클라우드 실행 환경의 차이를 안내하고 미실행 상태를 유지했다.

## STEP03 실제 사용자 요청 — 2026-12-15
목적: 미리보기 UI를 실제 오프라인 콘텐츠 발행 워크스페이스에 연결.
실제 원문41080 bytes를 docs/private/STEP03_original.txt와 비공개 외부 백업에 보존했다.
SHA-256 4b44ce58e2baf3247141014c42732aed0f82a268deec29383dc63da64026ab50.
공개 파일 prompts/STEP03.md는 원문이 아닌 명시적인 요청 요약이다. 비공개 원문을 Git에 넣지 않는다.
승인: 지정 PR #1 병합·main 동기화·feature/step03-core·A~G 구현/수정/검증·로컬 커밋.
금지: STEP03 Push/새 PR/main Merge·후속 단계·개인정보 공개.
실기기 UI/ADB 종합 검수는 사용자 결정으로 STEP06에 연기했고 디자인 최종 승인으로 기록하지 않는다.
결과/결정/실제 오류/테스트/추가 검수는 STEP03_REPORT, ARCHITECTURE, ERROR_LOG, TEST_REPORT, DEVICE_QA_STEP03에 대응한다.
앱 소스 로컬 커밋 `b1d067eb135a755fc46ac796d1c4dd63fcd72b08`. STEP04 작업 자체는 시작하지 않았다.

## STEP03 원격 반영/PR/APK 배포 추가 승인
실제 사용자 원문은 docs/private/STEP03_PUBLICATION_APPROVAL_original.txt와 비공개 외부 백업에 별도 보존한다.
공개 기록은 prompts/STEP03_PUBLICATION_APPROVAL.md의 명시적인 요약이다.
feature/step03-core Push·main 대상 PR #2·별도 APK 배포 승인이다. 기존 APK 보존과 공개 roundtrip 검증을 요구했다.
STEP03 main Merge·STEP04는 계속 금지이며 실제 기기 검증 연기는 유지한다.

## STEP03 배포/실기기 QA 정책 재확인
실제 새 사용자 원문은 비공개 docs/private/STEP03_PUBLICATION_RECONFIRMATION_original.txt와 별도 비공개 백업에 보존했다.
기존 완료된 Push/PR #2/APK 배포를 재확인하고 STEP06은 로컬 Codex의 ADB 종합 QA·디버깅으로 명시했다.
원문 전사본 SHA-256 31d08621c5e44aadfd6579a420ac44e71d06aa7820eabd47e9341760535d3107
이전 환경의 비추적 비공개 원문은 현재 체크아웃에 없으며 Git으로 복원됐다고 주장하지 않는다.
기존 공개 기록은 유지하고 새 원문을 공개하지 않는다.

## STEP05 OCR 우선순위 변경 실제 사용자 요청
목적: 성과 입력의 주 동선을 통계 캡처 인식으로 바꾸고 수동 입력을 보조로 전환.
실제 원문은 docs/private/OCR_STEP05_PRIORITY_original.txt와 별도 비공개 백업에 보존했다.
원문 전사본 SHA-256 0592ae393f68e8d85f0cba681a7e21787f3dd30ca64b7880cec8b50bb8665985. 공개 파일 prompts/OCR_STEP05_PRIORITY.md는 명시적인 요약이다.
사용자가 지정한 시점은 STEP05 최우선 실제 구현이며 현재 STEP04 오류 해결 범위는 유지한다.
이번 결과는 요구/사전 설계/추적 갱신이다. 기능 코드/Migration/엔진 실행은 하지 않았고 완료로 보고하지 않는다.
실제 캡처 정확도·파서 JVM·Android 엔진·Room migration·종합 실기기 QA를 구분해 기록하도록 기준을 추가했다.

## STEP04 실제 요청 — 2026-12-17

목적: 기존 오류 해결/감사에 사용자 보고 UI8개를 반영하고 회귀·APK까지 검증한다.
추가 승인: 새 Debug 키와 별도 review package, 기존 앱/데이터 보존, 업데이트 호환 미지원.
실제 수신 원문은 Git 제외 docs/private/STEP04_FIXES_original.txt 및
STEP04_REVIEW_SIGNING_APPROVAL_original.txt와 저장소 외부 비공개 백업에 보존했다.
[공개 요약](prompts/STEP04_REQUEST_SUMMARY.md)은 원문이 아니며 OCR 원문/3800207은 변경하지 않았다.
작업 결과·기술 결정·실제 Lint 오류·테스트·남은 기기 확인은 STEP04_REPORT.md/STEP04_CODE_AUDIT.md/TEST_REPORT.md 참조.

## STEP04 마무리 승인 — 2026-12-17
목적: 최종 검토/회귀·충돌·보안 확인 후 feature Push·PR·main Merge·검토 APK 배포.
원문은 docs/private/STEP04_PUBLICATION_APPROVAL_original.txt 및 별도 비공개 백업에 보존했다.
공개 기록 prompts/STEP04_PUBLICATION_APPROVAL.md는 요약이다. STEP05 미착수/기존 APK·데이터 보존/실기기 NOT RUN을 유지한다.

## STEP05 OCR 구현 실제 요청 — 2026-12-17

목적: 수동 입력 중심 성장 UX를 온디바이스 캡처 인식·확인·실제 저장 중심으로 구현한다.
추가 조건: bundled ko/Latin, 현재 .review 서명 유지, API 수집 계층 분리/실제 인증 제외,
기존129개/데이터/키/APK 보존·명시적 Migration·실제 엔진과 parser 검증 구분.
실제 입력 원문은 docs/private/STEP05_OCR_IMPLEMENTATION_original.txt와 비공개 외부 백업에 보존.
공개 요약 prompts/STEP05_REQUEST_SUMMARY.md는 원문이 아니다.
AI 실제 결과/선정 이유/발생 오류·수정/검증/추가 확인은 STEP05_REPORT.md/ERROR_LOG.md/TEST_REPORT.md에 기록.
원격 작업 및 STEP06은 승인받지 않았고 진행하지 않는다.

## STEP06 로컬 최종 검증 요청 — 2026-12-17
사용자 요청 요약(원문은 이 Codex 대화): Windows 로컬 도구/저장소 확인, 별도 feature/step06-final-qa, 첨부 원본 아이콘 적용, 안전한 검토 APK/서명 관리, 승인된 Galaxy S25+ ADB 기반 기능·OCR·UI 종합 검증과 오류 수정, 테스트/보고 및 제출자료 준비. 사용자 데이터 삭제/앱 제거/영구 서명 정책 변경/원격 Push·Merge는 별도 승인 없이 금지. 실기기 검증은 실제 캡처·계정·기기 연결이 확보될 때만 수행하며 임의 결과를 기록하지 않는다.
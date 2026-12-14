# 개발 기록

## 1단계 — 초기 개발
작업일 2026-12-14 (Asia/Seoul).
사용자 STEP01 프롬프트로 프로젝트 초기 생성·기본 이동·설계 및 빌드가 승인되었다.
작업 시작 시 원격 refs가 없고 로컬은 커밋 없는 work 브랜치였다. 기존 파일은 .git뿐이었다.
기존 JDK 17·SDK 35·Gradle 8.11.1을 재사용한다.

완료 대상으로 프로젝트/Version Catalog/Wrapper, 5개 개발용 Fragment와 Navigation,
Material 3 Light·Insets·브랜드 리소스·앱 아이콘, 로컬/계측 테스트, 설계와 과제 추적 문서를 구성했다.
1단계는 데이터 기능 구현 범위가 아니므로 DB 클래스·Repository·사용하지 않는 ViewModel을 만들지 않았다.
새 패키지는 필요한 파일이 생길 때 생성한다.

공개 저장소 개인정보 노출 방지를 위해 STEP01 원본을 ignored docs/private에 보존했다.
docs/prompts/STEP01.md는 제출 ZIP 파일명의 학번·이름만 비식별 처리한 공개용 사본이다.
공통 개발 지침은 docs/prompts/COMMON_GUIDELINES.md에 기록한다.

실제 빌드·검증·오류 결과는 TEST_REPORT 및 ERROR_LOG를 참조한다.
화면의 개발용 표시와 이동 버튼은 2단계에서 실제 제품 UI로 대체한다.
Git 초기 커밋·main 생성·Push·PR은 실행하지 않으며 별도 사용자 승인 후 진행한다.

## 이후 단계
2 화면 구현 / 3 기능 구현 / 4 실제 오류 해결 과정 정리 / 5 승인된 개선 / 6 최종 검증.
현재 모두 NOT STARTED. 오류는 실제 발생 시점에 즉시 해결하고 기록한다.

## 1단계 최종 검증
네 Gradle 명령 모두 PASS. 단위 9개 통과, Lint 0 errors/0 warnings.
실제 계측 실행 0개/NOT RUN. APK 7,089,196 bytes, 서명·SDK·패키지 확인.
실제 오류 2건 해결 및 비차단 도구 경고 1건 기록. 최종 보고 STEP01_REPORT.md.
요구사항 61개 등록. 기능 완성 0/15개이며 후속 단계 범위를 유지한다.

## 1단계 Git 초기 반영 승인 — 2026-12-15 (Asia/Seoul)
사용자가 main 최초 생성·초기 커밋·origin main Push 및 이후 로컬 feature/step02-ui 생성을 승인했다.
실제 승인 프롬프트는 prompts/STEP01_GIT_APPROVAL.md에 보존한다.
초기 커밋 직전 Wrapper 전체/필수 파일, 개인정보·인증 정보 패턴 검사, ignore 설정,
1단계 원문 SHA-256과 4개 성공 로그·JUnit 9개·Lint 0건 증빙을 재확인했다.
원본은 docs/private/STEP01_original.txt 및 체크아웃 외부의 비공개 로컬 사본으로 보존했다.
이번 초기 커밋에는 공개 GitHub noreply 이메일을 사용하고 기존 전역 Git 설정은 변경하지 않는다.
커밋 메시지는 chore: initialize CreatorFlow Android project.
이 기록은 최초 커밋에 포함되므로 Push 이후 결과를 미리 완료로 기재하지 않는다.
원격 반영은 실행 후 실제 origin refs와 커밋 파일 목록으로 확인하고 사용자에게 보고한다.
이후 feature/step02-ui는 초기 main과 동일한 커밋에서 로컬 생성한다. 2단계 구현은 미착수다.

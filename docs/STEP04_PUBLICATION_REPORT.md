# STEP04 원격 반영·검토 APK 배포 및 병합 전 검증

2026-12-17 Asia/Seoul. 추가 사용자 승인 범위: STEP04 최종 확인/회귀·충돌·보안 검사,
feature/step04-fixes Push, main PR 생성·병합, 별도 검토 APK 공개 배포.
[STEP04 PR #3](https://github.com/jimnnieo-svg/creatorflow-android/pull/3)

이 문서는 병합 전 검증/배포 기록이다. 최종 병합 상태/commit은 위 PR과
[배포 브랜치의 최종 실행 기록](https://github.com/jimnnieo-svg/creatorflow-android/blob/artifacts/step04-review/STEP04_FINAL_RESULT.md)을 따른다.
STEP05/OCR 구현은 시작하지 않는다.

## 실제 재검증

- `./gradlew testDebugUnitTest --rerun-tasks`: 종료0,129개 실행·실패0·오류0·skipped0. 전체27태스크 재실행.
- `./gradlew assembleDebug lintDebug assembleDebugAndroidTest`: 종료0, Lint0 errors/0 warnings.
  계측43개는 컴파일만 했으며 새 실제 실행은0개다.
- `python3 scripts/verify_room_schema.py`: 호스트 SQLite10개 PASS, Android Room 검증 아님.
- 최신 main은 STEP04 head의 ancestor. `git merge-tree --write-tree` 종료0/충돌 없음.
  앱 소스/빌드 입력은 검증된992fd11과 동일하고 이번 추가 변경은 승인·배포·검증 문서다.
- 공개 파일/Wrapper/ignore/비공개 원문 해시/토큰·키·개인정보 경계를 재검사했다.
  새 signing password 실제 값이 공개 파일에 포함되지 않음도 검사한다. 발견0건.
- APK zip의 assets/media/databases/keystore·비공개 파일 없음. 앱 사용자 데이터/원본 미디어를 배포하지 않는다.
- 실제 Android 충돌/ANR/Room/UI·접근성·재생·외부 공유·알림·권한/절전·설치/동시 설치는 NOT RUN.
  사용자가 STEP06 로컬 Codex QA로 연기한 결정을 유지하며 디자인 최종 승인도 주장하지 않는다.

증거: evidence/step04-publication의 regression.log/JUnit XML/build-lint.log/lint-final.xml/sqlite-ddl.log/security-scan.json.

## 다운로드 및 실제 검증

[STEP04 검토 APK 다운로드](https://raw.githubusercontent.com/jimnnieo-svg/creatorflow-android/0e4a867a7abe29043782fbe7ac1eecfb23ec56c1/CreatorFlow-step04-review-debug.apk)

- artifacts/step04-review, 커밋0e4a867a7abe29043782fbe7ac1eecfb23ec56c1.
- 파일 CreatorFlow-step04-review-debug.apk,12,151,146 bytes (11.59 MiB).
- com.jimin.creatorflow.review / CreatorFlow 검토 / versionName0.4.0-review / versionCode3.
- minSdk26/compileSdk35/targetSdk35.
- SHA-256 `d60c45267720fcfdb4947ea6136849921b68bd4b5979281864a203ac99255305`.
- 공개 링크에서 다시 다운로드한 파일·기존 승인본·로컬 빌드본 전체 바이트 및 SHA 일치.
- 공개본 apksigner verify PASS, v2 서명, 로컬 승인본과 인증서 동일.
- 인증서 SHA-256 `0b3104b7ad80fda56fc22c993d68e43cb98a8c6c534a986246249a9a38fca1be`.
- 원래 앱 com.jimin.creatorflow와 패키지/서명 다름: 기존 앱 업데이트 설치 미지원.
  별도 앱으로 동시 설치하도록 구성했다. 실제 설치/동시 설치 NOT RUN. 기존 앱을 삭제하지 않는다.
- 새 키는 저장소 외부 비공개 보관/복사 백업, 공개 업로드 없음. STEP05도 같은 review 키 정책을 유지한다.
  STEP06에서 장기 키와 안전한 로컬 백업을 확정한다.

스마트폰에서 다운로드 링크를 열고 APK 파일을 선택한다. 설치 허용 여부는 사용자가 직접 확인한다.
기존 앱/데이터를 삭제하거나 초기화할 필요가 없다. 검토 앱은 별도 DB/미디어/설정을 사용한다.

## 기존 APK 및 이력 보존

- STEP02 artifact dbe39e362b00ae8683683fa1c050c85384d93083.
- STEP02R artifact1f31064ad73e035af1ec98633d4d1d93e9b61652.
- STEP03 artifact886b488be7edf2ca85766884064c157a7ce91888.
- 위 원격 refs는 배포 전후 전체 일치. 새 APK는 새 브랜치에만 추가했다.
- STEP03 원본 APK 로컬 SHA도 기존2d567e2dbdd022d2815eee91eda4f0542bc95116ee21773820a5326c8dae725e 유지.
- 사용자 앱/DB/개인 미디어에 접근하거나 삭제하지 않았다. Room v1/기존6테이블/샘플 보호 정책 변경 없음.
- OCR_STEP05_PRIORITY.md/3800207을 보존한다. 실제 새 승인 원문은 Git 제외 비공개 보존한다.

## 병합 대상과 방식

병합 전 main은10adb36d1891211d7b9e9791074edf046b9c979c이며 STEP03 PR #2는 아직 별도 병합되지 않았다.
따라서 STEP04 PR은 선행 STEP03 핵심 기능/기록 커밋과 STEP04 안정성/UI/증빙을 함께 포함한다.
승인된 STEP04 전체 소스를 main에 반영하며 PR #2를 별도로 병합하는 명령은 실행하지 않는다.
Squash/rebase/강제 Push/브랜치 삭제 없이 merge commit을 사용해 기존 커밋/3800207/개발 기록을 보존한다.
최신 PR head/base/mergeable/check 상태를 마지막으로 확인하고 동일 head에 한정해 병합한다.
원격 branch protection/CI를 강제로 우회하지 않는다. 실제 기기 미검증은 계속 NOT RUN이다.

## PR 생성 후 병합 전 확인

PR #3 생성 및 feature/step04-fixes Push 완료. 검사 snapshot head324dd4cae116167adf981e166d71e8f2597807bf,
base main10adb36d1891211d7b9e9791074edf046b9c979c, MERGEABLE/CLEAN.
GitHub statusCheckRollup은 빈 배열로 별도 CI 검사가 설정되어 있지 않다. 클라우드 실제129개 회귀/빌드/Lint/DDL 증빙을 PR에 연결했다.
이후 변경은 PR 링크/문서/증빙뿐이며 병합 직전 최신 head와 base를 다시 확인한다.
증빙 pr-premerge-snapshot.json은 생성 당시 snapshot이며 이후 최종 head로 오해하지 않는다.

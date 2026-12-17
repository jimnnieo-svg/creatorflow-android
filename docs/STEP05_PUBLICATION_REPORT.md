# STEP 05 원격 반영 및 APK 배포

## 소스 코드

- PR #4: https://github.com/jimnnieo-svg/creatorflow-android/pull/4
- 소스 브랜치: `feature/step05-ocr`, 최신 main `9e1676c46ecbc20e564db72d311c936aafa0b453` 기반.
- 원래 사용자 지정 로컬 HEAD `49583c5`와 세 기존 구현/기록 커밋은 모두 보존했다. 이후 로컬 Codex 인계, 보안 스캔/배포 증빙 갱신은 추가 커밋으로 기록했다.
- PR은 main을 대상으로 한다. main 반영은 PR diff와 공개 검증 증빙을 검토한 다음 승인 범위 안에서만 진행한다.

## 직접 다운로드 가능한 검토 APK

[CreatorFlow STEP05 검토 APK 다운로드](https://raw.githubusercontent.com/jimnnieo-svg/creatorflow-android/d0260b97465654b778125686ad84562d3342de39/CreatorFlow-step05-review-debug.apk)

- VersionName `0.5.0-review`, versionCode `4`, applicationId `com.jimin.creatorflow.review`.
- 크기 `56,356,918 bytes`; SHA-256 `63cec316fa22b5103df9ad522088b1ef13a11916e25f7ab1552e4b759b223e97`.
- 동일한 STEP04 검토 APK 인증서 SHA-256: `0b3104b7ad80fda56fc22c993d68e43cb98a8c6c534a986246249a9a38fca1be`.
- 공개 URL에서 APK를 다시 받아 로컬 빌드와 전체 바이트 비교를 수행했고 `cmp` 결과 동일, 두 SHA-256 및 `apksigner verify` 결과도 일치했다.
- APK 파일은 소스 PR과 분리된 `artifacts/step05-review` 브랜치에 있다. STEP04 검토 APK와 기존 APK 브랜치도 보존했다.
- STEP04 검토 앱에서의 실제 업데이트 설치, 사용자 데이터 보존, Android Room Migration은 **NOT RUN**이다. 기존 원본 앱과 데이터는 삭제하지 않는다.
- GitHub는 53.75 MiB APK가 권장 50 MiB 크기를 넘는다는 경고를 냈지만 업로드를 완료했다. 다운로드본은 온전한 APK로 검증되었다.

## 코드·보안·검증 증빙

- 최종 공개 worktree 검사: 455 파일 검사, 민감정보 발견 0건, 비공개 프롬프트/키/사용자 미디어 제외. 이 검사는 자동 규칙과 확인된 비공개 값/해시 대조이며 모든 유형의 민감 정보를 완벽히 탐지한다고 주장하지 않는다.
- JVM 189 PASS (기존129 + 신규60), 호스트 SQLite 검사20 PASS, Lint 0 errors/0 warnings.
- Android 계측 테스트61개는 컴파일만 성공했다. 실제 Android 실행은 0개.
- 실제 OCR 엔진, 실제 SNS 캡처 정확도, Android Room Migration, 기기 설치/업데이트/UI 및 접근성 검증은 **NOT RUN**이며 STEP06 로컬 QA 대상이다.
- 비공개 원문 `docs/private/STEP05_OCR_IMPLEMENTATION_original.txt`, signing key 및 비밀번호는 공개 Git에 포함하지 않았다. 로컬 인계 절차는 [STEP06_LOCAL_CODEX_HANDOFF.md](STEP06_LOCAL_CODEX_HANDOFF.md).

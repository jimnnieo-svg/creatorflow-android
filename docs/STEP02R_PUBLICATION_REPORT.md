# STEP 02-R 배포 검증 — 2026-12-15 KST

기존 [PR #1](https://github.com/jimnnieo-svg/creatorflow-android/pull/1)에 반영한다.
feature/step02-ui Push 성공. main과 기존 STEP02 산출물은 유지한다.
앱 소스는 `1e8fb0cba2afd5cfdcb90cda66c61074dc87e4a7`이며 후속 변경은 승인·QA·배포 문서다.
최종 원격 feature 해시는 PR의 head SHA 또는 git ls-remote로 확인한다.

## 다운로드

[새 STEP02-R APK](https://raw.githubusercontent.com/jimnnieo-svg/creatorflow-android/1f31064ad73e035af1ec98633d4d1d93e9b61652/CreatorFlow-step02r-debug.apk)

- 8,265,410 bytes (7.88 MiB)
- SHA-256 `420a9a3e9c6ecec78b0dd7ae4851c29b207a9cc4e7a61c0c43ac02b6c3bad871`
- 산출물 브랜치 artifacts/step02r-ui, 커밋 `1f31064ad73e035af1ec98633d4d1d93e9b61652`
- 별도 인증 없이 공개 URL을 curl로 다운로드해 프로젝트 빌드와 전체 바이트 및 SHA-256 일치를 확인했다.
- 공개 다운로드 APK의 서명도 다시 검증했다.

[기존 STEP02 APK](https://raw.githubusercontent.com/jimnnieo-svg/creatorflow-android/dbe39e362b00ae8683683fa1c050c85384d93083/CreatorFlow-step02-debug.apk)도 그대로 보존했다.
다시 다운로드한 SHA-256은 `d23cbfef88a14d71082436c47bc304950f7462e3ce4f98f64dee82f57b5b537c`이며 원래 값과 같다.

앞선 STEP02 배포에서 GitHub Release 자산 업로드 도메인의 프록시 CONNECT 403이 확인됐다.
이번에는 이미 검증된 Git 전송을 이용해 APK·해시·README만의 별도 산출물 브랜치를 사용했다.
앱 소스 브랜치에는 APK/서명 키를 넣지 않았고 새 PR은 만들지 않았다.

## 설치 호환성과 QA 한계

기존/새 Debug APK 모두 com.jimin.creatorflow, versionCode 1, versionName 0.1.0이며
같은 인증서로 서명되어 일반 업데이트 설치 조건을 충족한다.
인증서 SHA-256 `ee14ca9e1fd5a36c65a5b9de5cd65209e89a01d9d81f95ff55b549775bc8056d`.
실제 스마트폰 업데이트 설치 성공은 NOT RUN이다. 데이터 삭제나 앱 제거를 하지 않았다.
이 앱의 현재 UI 예시 데이터는 메모리 전용이다.

클라우드 ADB의 devices/mDNS가 비어 있고 USB 버스도 없다.
사용자 PC의 USB 연결은 클라우드로 전달되지 않았다.
실제 모델/Android 버전·설치·실행·UI·캡처·Logcat·계측은 NOT RUN/BLOCKED다.
[항목별 QA 표와 로컬 PC 절차](DEVICE_QA_STEP02R.md)를 제공한다.
정적/JVM 68개와 Lint·빌드 성공은 [기존 실제 증빙](TEST_REPORT.md)을 따른다.

## 공개 전 검사

트래킹 파일에서 개인정보/인증정보·비공개 원문·개인 미디어 검출0건.
local.properties·캐시·서명 키·비공개 원문 제외와 Wrapper 필수 파일을 확인했다.
의도적인 example.com 잘못된 URL 테스트 입력1개는 합성 데이터로 검토했다.
검사 범위와 결과는 evidence/step02r-publication에 보존한다.
main Merge와 STEP03 착수는 하지 않는다.

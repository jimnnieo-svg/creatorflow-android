# STEP03 원격 반영 및 별도 APK 배포

[PR #2](https://github.com/jimnnieo-svg/creatorflow-android/pull/2) · feat: implement CreatorFlow core features and persistence
feature/step03-core → main, OPEN, main Merge 및 자동 병합 설정 없음.
최초 feature Push와 PR 생성 head는 `7cccc3c43ed0df0bd0d3dd91c662279a527e8f9b`다.
후속 배포 증빙 문서 커밋은 같은 feature에 반영하며 최종 head는 PR의 head SHA/최종 보고로 확인한다.
앱 소스 `b1d067eb135a755fc46ac796d1c4dd63fcd72b08` 이후 변경은 승인/배포 문서이며 앱/빌드 입력은 같다.
기존114개 단위·호스트 DDL10·Lint0/0·계측34 컴파일 증빙은 그대로 보존한다.
이번 배포 작업에서 앱을 재빌드하거나 기기 테스트를 실행하지 않았다.

## 스마트폰 다운로드

[STEP03 Debug APK](https://raw.githubusercontent.com/jimnnieo-svg/creatorflow-android/886b488be7edf2ca85766884064c157a7ce91888/CreatorFlow-step03-debug.apk)

- 12,129,196 bytes (11.57 MiB)
- com.jimin.creatorflow / versionName0.3.0 / versionCode2 / minSdk26 / compileSdk35 / targetSdk35
- SHA-256 `2d567e2dbdd022d2815eee91eda4f0542bc95116ee21773820a5326c8dae725e`
- 산출물 브랜치 `artifacts/step03-core` / 커밋 `886b488be7edf2ca85766884064c157a7ce91888`
- 공개 다운로드본과 로컬 빌드의 SHA 및 전체 바이트 일치 PASS
- 공개 APK 서명 검증 PASS

스마트폰에서 링크를 열어 다운로드 후 APK를 눌러 설치한다.
설치 허용 요청은 사용자가 신뢰하는 브라우저/파일 앱에서 직접 확인한다.
소스 브랜치에는 APK/서명 키를 넣지 않는다. 이전 Release 업로드 도메인 프록시 CONNECT403 제약을
반영해 기존에 검증한 Git 전송과 별도 artifact 브랜치를 사용했다.

## 기존 APK 보존 및 업데이트 조건

[STEP02](https://raw.githubusercontent.com/jimnnieo-svg/creatorflow-android/dbe39e362b00ae8683683fa1c050c85384d93083/CreatorFlow-step02-debug.apk),
[STEP02-R](https://raw.githubusercontent.com/jimnnieo-svg/creatorflow-android/1f31064ad73e035af1ec98633d4d1d93e9b61652/CreatorFlow-step02r-debug.apk)를 그대로 보존했다.
두 공개 파일을 다시 내려받아 원래 SHA/용량/서명 일치와 artifact refs 불변을 확인했다.
세 단계 모두 동일 패키지/인증서이며 versionCode1→2이므로 일반 업데이트 설치 조건을 충족한다.
인증서 SHA-256 `ee14ca9e1fd5a36c65a5b9de5cd65209e89a01d9d81f95ff55b549775bc8056d`.
실제 스마트폰 업데이트 성공과 Android 런타임은 NOT RUN이다. 기존 앱/사용자 데이터를 삭제하지 않았다.

## 공개 전 검사 / 승인 경계

공개 인덱스 전체의 개인정보·API 키·토큰/인증 URL·비공개 원문·개인 미디어·키스토어·생성물 경로를 검사했다.
실제 민감정보 발견0건. 새 원문은 Git에서 제외한 비공개 저장소와 별도 로컬 백업에 보존한다.
기존 main의 공개 승인된 변경 없는 프롬프트3개와 example.com 합성 URL 테스트1개는 명시적으로 검토했다.
Wrapper 공식 JAR/필수 파일·ignore 규칙·APK에 개인 미디어/비공개 assets 없음도 확인했다.
증거는 evidence/step03-publication의 보안 요약·서명 재검사·공개 다운로드 JSON이다.
패턴 검사는 모든 종류의 비밀 탐지를 보장하지 않으며 공개 변경 파일과 원문 보존 범위를 함께 검토했다.

실기기 UI/ADB 종합 QA는 사용자 결정대로 STEP06에 연기한다.
현재 설치/Android Room·재생/공유/알림·화면·충돌·ANR 검증은 NOT RUN이고 디자인 최종 승인도 아니다.
STEP03 main Merge 및 STEP04 착수는 하지 않는다.

## 배포 및 정책 재확인
PR #2 OPEN/미병합과 기존 배포본을 다시 확인했다. 원격 feature를 복원했고 새 PR은 만들지 않았다.
새 작업 폴더에 이전 빌드가 없어 artifact Git blob의 원본을 로컬 복원하고 공개 다운로드본과 전체 바이트/해시/서명을 재검증했다.
이는 이전 직접 빌드 비교를 대체하거나 새 빌드로 주장하는 증거가 아니다. download-reconfirmation.json에 출처를 명시했다.
개발은 클라우드에서, 실제 ADB 종합 QA·디버깅은 STEP06 로컬 Codex에서 수행한다.
실행하지 않은 실기기 검증은 NOT RUN이며 STEP03 Merge/STEP04는 미실행이다.

기존 Android 디버그 키스토어의 알려진 경로도 새 환경에는 없다. APK 복원은 개인 서명 키 복원이 아니다.
현재 배포본의 서명/업데이트 조건은 유지하지만 향후 같은 인증서로 재빌드하려면 기존 키 복원이 필요하다.

# STEP 06 로컬 Codex 인계 안내

이 문서는 Windows 개발 PC와 실제 Android 스마트폰에서 STEP 06을 시작할 때 사용할 준비 절차다. STEP 06 실행 승인이나 실제 기기 검증 완료 기록이 아니다. 현재 클라우드에서 실제 OCR 엔진·Room Migration·UI·ADB 설치는 실행하지 않았다.

## 현재 상태와 보존 기준

- STEP 05 브랜치: `feature/step05-ocr`; STEP 05 검증 APK: `com.jimin.creatorflow.review`, `0.5.0-review`(versionCode 4).
- APK는 STEP 04 검토용 앱과 같은 패키지 및 서명 인증서를 사용한다. 앱 업데이트 설치와 데이터 유지의 실제 결과는 STEP 06에서 확인한다.
- 기존 원본 앱 `com.jimin.creatorflow`, 검토용 앱, 두 앱의 사용자 데이터, 이전 APK 및 키를 삭제하거나 앱 데이터를 초기화하지 않는다.
- 원본 앱과 검토용 앱은 applicationId와 서명이 다르므로 서로 업데이트할 수 없다. `.review` 앱만 기존 `.review` 설치본을 대상으로 업데이트한다.
- 로컬 Git 커밋과 `main`/feature 이력을 보존한다. 검증 전 `reset --hard`, clean, force push, DB 삭제/재생성을 하지 않는다.
- 실제 수집한 통계 캡처는 개인 자료로 취급한다. 공개 저장소, PR, 공개 테스트 fixture, 공개 로그와 스크린샷에 넣지 않는다.

## Windows 개발 환경 설정

1. Android Studio의 SDK Manager에서 Android SDK Platform 35, Build Tools 35.x, Platform Tools 및 Android SDK Command-line Tools를 설치하고 SDK 라이선스를 검토해 동의한다.
2. JDK 17을 설치한다. Android Studio의 Gradle JDK도 JDK 17을 가리키게 한다. 프로젝트 Wrapper가 Gradle 8.11.1을 고정한다.
3. Git for Windows와 Android SDK Platform Tools(`adb.exe`)를 설치한다. 필요하면 Windows 장치 관리자에서 제조사 USB 드라이버를 설치한다.
4. 저장소를 일반 사용자 계정의 개발 폴더에 clone한다. SDK 경로는 Android Studio가 만든 `local.properties`에만 두며 이를 Git에 추가하지 않는다.
5. Gradle 동기화가 끝나면 `gradlew.bat --version`, `gradlew.bat assembleDebug`, `gradlew.bat testDebugUnitTest`, `gradlew.bat lintDebug`, `gradlew.bat assembleDebugAndroidTest`를 순서대로 실행한다.

```powershell
git clone https://github.com/jimnnieo-svg/creatorflow-android.git
cd creatorflow-android
git fetch origin
git switch --track origin/feature/step05-ocr
git status --short --branch
java -version
adb version
```

`main`은 병합 기준 코드다. STEP 06 작업은 사용자 승인 후 최신 `main`으로부터 별도 작업 브랜치를 만든다. STEP 05 브랜치를 직접 수정하지 않는다.

## 검토용 서명 키 안전 복원

- Cloud의 현재 검토 키는 저장소 밖 비공개 경로 `/workspace/.creatorflow/signing/creatorflow-review.jks`에 있고, 비공개 백업은 `/workspace/creatorflow-private/signing-step04/`에 있다. 이 경로는 클라우드 로컬 경로이며 Windows에서 직접 열 수 있는 경로가 아니다.
- 키스토어와 비밀번호를 Git, PR, 이슈, 공개 APK 저장소, 로그, 채팅 본문 또는 스크린샷에 올리지 않는다. Cloud 키의 사본이 필요하면 승인된 비공개 파일 전송/비밀번호 관리 경로를 통해 별도로 전달한다. 공개 저장소에 넣거나 일반 이메일 첨부로 전달하지 않는다.
- Windows에 복원한 키는 사용자 전용 암호화 저장 위치에 보관하고 백업을 확인한다. 비밀번호는 Windows 사용자 환경의 비밀 저장소에서 설정한다. Gradle에 키/비밀번호 값을 입력하거나 출력하지 않는다.
- 빌드 스크립트는 `CREATORFLOW_REVIEW_KEYSTORE`, `CREATORFLOW_REVIEW_STORE_PASSWORD`, `CREATORFLOW_REVIEW_KEY_ALIAS`, `CREATORFLOW_REVIEW_KEY_PASSWORD` 환경 변수를 사용한다. 실제 값은 이 문서에 기록하지 않는다.
- 복원 전후에 `apksigner verify --print-certs <apk>`로 APK 인증서 SHA-256을 비교한다. 기대 검토 인증서 SHA-256은 `0b3104b7ad80fda56fc22c993d68e43cb98a8c6c534a986246249a9a38fca1be`다. 불일치하면 `adb install -r`를 실행하지 않는다.
- STEP 06에서 장기 키/백업 정책을 확인하고, 키 복원이 불가능하면 별도 서명의 새 검토 앱은 동시 설치 경로로만 검증한다. 기존 설치본/데이터는 제거하지 않는다.

## ADB 연결과 비파괴 설치

1. 스마트폰 모델/Android 버전과 앱 서명·버전을 기록한다. USB 디버깅은 사용자 설정으로 켜고 PC의 RSA 디버깅 허용 대화상자를 스마트폰에서 직접 확인한다. 조직 정책이 허용하면 Android 무선 디버깅의 공식 페어링 절차를 쓸 수 있다. USB/무선 연결을 위해 방화벽을 끄거나 임의 포트를 외부 공개하지 않는다.
2. `adb devices -l`에서 기기가 `device`로 표시되는지 확인한다. `unauthorized`면 휴대폰에서 승인하고 다시 조회한다. 어떤 기기도 표시되지 않으면 케이블/USB 데이터 모드/드라이버/기기 디버깅을 점검하고 그 상태를 기록한다.
3. 설치 전 `adb shell pm list packages | findstr creatorflow` 및 `adb shell dumpsys package com.jimin.creatorflow.review`로 기존 패키지의 존재와 버전을 읽기만 한다. `pm clear`, uninstall, factory reset은 사용하지 않는다.
4. 우선 검토용 APK의 인증서를 `apksigner`로 검사한다. 같은 패키지/인증서이고 `versionCode`가 더 높은 것이 확인된 경우에만 `adb install -r <review-apk>`로 업데이트한다. 설치 후 앱을 실행해 데이터 보존을 확인한다. 서명이 다르거나 downgrade/설치 오류가 나면 기존 앱을 삭제하지 말고 중단하여 원인을 기록한다.
5. 검토 앱의 실제 파일 경로는 전달받은 STEP 05 APK를 사용한다. 로컬 빌드본을 설치한다면 먼저 용량/SHA-256/서명 일치를 기록한다.

## Room v1→v2 실제 Migration 검사

- 이전 검토용 앱의 사용자 데이터가 존재하는 기기에서 시작한다. 먼저 설정 화면과 앱에서 콘텐츠·체크리스트·미디어 메타데이터·예약·지표 수를 확인하고, 민감 자료는 비공개 기록으로 보존한다.
- STEP 04 버전(검토 앱 versionCode 3)을 실행한 상태에서 같은 서명 APK versionCode 4를 업데이트 설치한다. 앱을 처음 열 때 Room Migration이 실행되는지 Logcat을 관찰한다.
- 기존 콘텐츠 및 체크리스트를 실제로 열고 수정 가능한지 확인한다. v2의 `ocr_imports`, `ocr_import_metrics`와 측정 의미/key 컬럼, 인덱스/FK를 읽기 전용 SQLite 검사로 확인한다. 기존 데이터 보존과 새 OCR 저장을 각각 확인한다.
- 동일 DB 복사본에서 개발 전용 검증이 필요하면 원본을 수정하지 않는 복사본으로 진행한다. 실제 사용자 DB에 destructive migration, 앱 데이터 초기화, `fallbackToDestructiveMigration` 추가를 하지 않는다.
- Migration 실행 전/후 버전 및 레코드 수, Room/SQLite 오류 로그를 기록한다. Cloud 호스트 SQLite 20개 검사는 Android Room 런타임 Migration 성공을 대신하지 않는다.

## 실제 OCR 테스트 절차

1. 본인 또는 사용 허가를 받은 YouTube Studio, Instagram Insights, Naver Blog 통계의 한국어·영어 캡처를 준비한다. 계정명/프로필 사진/이메일/개인 알림은 테스트 전에 제거하거나 가리고 원본은 공개하지 않는다. 정답표는 캡처 파일과 함께 비공개로 둔다.
2. 먼저 비행기 모드에서 앱을 열어 bundled 한국어/Latin 모델의 네트워크 비사용 여부와 첫 실행 동작을 확인한다. 실제 기기/앱 로그의 요청·충돌·ANR을 확인한다. OCR 이미지는 외부 앱/서버로 자동 전송되지 않아야 한다.
3. 성장 화면의 OCR 우선 액션으로 한 장 및 복수 이미지를 선택하고, Android Sharesheet로 이미지 1장/복수 장도 전달한다. 각 단계에서 로딩, 실패, 일부 인식, 중복 및 기존 기록 충돌을 관찰한다.
4. 플랫폼, 누적/기간/시점/순증감, 날짜, 7/28/30일 및 명시 기간, COUNT/시간/축약 숫자를 정답과 대조한다. `1.2천`, `1.5만`, `14.8K`, `1.2M`은 추정 표시가 유지되어야 한다. 이미지에 없는 값을 앱이 만들면 안 된다.
5. 회전, 자르기, 원본 복원 및 재시도를 확인한다. 확실한 필드는 보존하고 불확실한 필드만 사용자 확인을 요구하는지 확인한다. 저장 전 선택 해제, 뒤로가기, 앱 회전/재생성도 시험한다.
6. 확인 저장 후 Room 및 홈/성장 시리즈 갱신을 확인한다. 같은 이미지 재등록, 다른 이미지의 같은 측정값, 수정/삭제된 기존 기록, MANUAL/OCR 출처 충돌을 순서대로 시험한다. 기존 값은 사용자 동의 없이는 변경되지 않아야 한다.
7. 외부 캡처를 테스트 fixture로 공개 저장소에 커밋하지 않는다. 공개 증빙은 비식별 요약과 실제 로그 중 민감정보를 제거한 것만 포함한다. 정확도는 언어·플랫폼·레이아웃·지표·정답 수/성공 수와 실제 실행 기기/빌드로 보고한다.

## 전체 기능 실기기 QA 체크리스트

- [ ] 기기 모델, Android 버전, 화면 크기/글자 크기, APK SHA/인증서/버전 기록
- [ ] 원본 앱 및 검토 앱 공존/기존 데이터 보존, 검토 앱 업데이트 및 실제 v1→v2 Migration
- [ ] 홈 대시보드: 실제 수치, 빈 상태, 일정/주간 캘린더, 일요일과 하단 inset, 재실행 갱신
- [ ] 보관함: 제목·캡션·설명·해시태그 검색, 채널/상태 복합 필터, 긴 문자열, 빈/오류 상태
- [ ] 콘텐츠 등록/수정/삭제 확인: Room 영속성, 체크리스트, 발행 준비/지연, 재실행 후 복원
- [ ] 사진/영상 선택, 복수 첨부, 대용량/취소/권한 거부/저장공간 부족/손상 파일/중복
- [ ] 이미지 순서·썸네일·교체·삭제, 파일 누락 및 콘텐츠 삭제 후 앱 내부 파일 정리, 원본 갤러리 파일 보존
- [ ] 세로/가로 동영상 재생·탐색·일시정지·화면 이동 시 정리, 다중 사진 갤러리/확대
- [ ] 제목/캡션/설명/해시태그 복사, Android Sharesheet, FileProvider 읽기 권한과 외부 공유 대상 없음 처리
- [ ] 발행 완료 확인, URL validation/open, 수동 조회수, 발행 완료 시 예약 알림 취소
- [ ] 날짜/시간/시간대 변경/DST, 복수 알림, Android 알림 권한과 정확 알람 권한 허용·거부
- [ ] 콘텐츠 수정/삭제/발행 후 오래된 알림 차단, 앱 재실행·재부팅 후 재예약 및 상세 화면 이동
- [ ] 성장 수동 입력과 OCR 등록, 7/30일 필터, 빈 기록/0/음수 변화/큰 수/기간 및 누적 분리
- [ ] 한국어·영어 실제 OCR 캡처, 플랫폼별/측정별 정확도, 오프라인·복수 이미지·공유·회전·자르기·재시도
- [ ] OCR 중복·기존값 충돌/사용자 취소/부분 실패/저장 실패/재실행 후 Room 데이터와 차트 갱신
- [ ] 4개 하단 메뉴, 화면 회전, IME/키보드, 긴 텍스트, 스크롤, TalkBack/큰 글씨/대비, 텍스트 잘림
- [ ] 백그라운드/프로세스 종료/저메모리, 반복 탭, 앱 충돌·ANR 및 권한 재변경

각 항목을 실제 수행한 뒤 PASS/FAIL/NOT RUN으로 기록하고 기기 모델·OS·빌드·증빙을 첨부한다. 스크린샷/Logcat 공개 전 개인정보를 비식별화한다.

## Logcat 및 충돌 분석

```powershell
adb logcat -c
adb logcat -v time > .\step06-logcat-private.txt
```

앱을 재현한 뒤 별도 터미널에서 `Ctrl+C`로 캡처를 끝낸다. 파일은 개인 개발 폴더에서 보호하고 공개 PR/저장소에 커밋하지 않는다. `FATAL EXCEPTION`, `AndroidRuntime`, `ANR`, `SQLite`, `Room`, `MLKit`, `Media3`, `AlarmManager`, `SecurityException`, `FileNotFoundException`을 확인한다. 원인 분석을 위해 필요한 최소 로그 조각만 검토하며 계정/URI/경로/캡션/이미지 텍스트/토큰을 공유 전에 제거한다. 오류는 재현 절차, 최초 오류, 실제 수정, 수정 후 같은 시나리오 결과로 기록한다.

## 기존 프롬프트 원문과 교수님 제출 항목

- STEP 05 실제 OCR 요청 원문은 공개 저장소에서 제외했다. 현재 Cloud 작업공간의 비공개 사본은 `docs/private/STEP05_OCR_IMPLEMENTATION_original.txt` 및 `/workspace/creatorflow-private/prompts/STEP05_OCR_IMPLEMENTATION_original.txt`에 mode 600으로 보관한다. 두 사본은 공개 Git 추적에서 제외되어 있다.
- 로컬 Codex로 원문을 인계할 때는 저장소 공개 파일로 옮기지 않는다. 작업공간의 비공개 파일을 별도로 내려받아 개인 로컬 보안 폴더에 저장하거나, 승인된 암호화 파일 전송/비밀번호 관리 경로를 사용한다. 로컬 Codex가 접근할 때도 `docs/private/`/ignore 정책을 유지하고 커밋 전 `git status`와 공개 변경 파일 검사를 수행한다. 원문을 공유할 필요가 없으면 공개 `docs/PROMPT_HISTORY.md`와 비식별 요약을 사용한다.
- API 키, 키스토어, 비밀번호, 개인 캡처/미디어, 민감 로그는 프롬프트 원문 인계와 함께 공개하지 않는다. signing key는 위 별도 비공개 경로로만 복원한다.
- 교수님 제출에는 실제 6단계 개발 프롬프트/결과, 오류 해결, 테스트 증빙, 계획 대비 변경, 전체 Android Native 소스, 실행 방법, APK, 실제 화면 캡처를 준비한다. 기획안 내용은 사용자 제공본과 대조해 확인된 변경만 기록한다. 미실행 테스트·실제 OCR 정확도·실기기 검증을 완료라고 표시하지 않는다.
- STEP 05에서 남은 실제 검증: bundled ML Kit 엔진 기기 실행/정확도, Room v1→v2 Android 런타임 Migration, 스마트폰 설치/업데이트/기존 데이터 보존, 전체 화면·미디어·공유·알림·접근성·회전·ANR QA.

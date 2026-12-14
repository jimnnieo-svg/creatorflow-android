# CreatorFlow STEP 02-R Debug APK

CreatorFlow-step02r-debug.apk

- 8,265,410 bytes (7.88 MiB)
- SHA-256 420a9a3e9c6ecec78b0dd7ae4851c29b207a9cc4e7a61c0c43ac02b6c3bad871
- Android 8.0 (API 26) 이상 / com.jimin.creatorflow / versionCode 1 / versionName 0.1.0
- 앱 소스 1e8fb0cba2afd5cfdcb90cda66c61074dc87e4a7
- 기존 STEP02와 같은 Debug 인증서, v2 서명 검증 성공
- 인증서 SHA-256 ee14ca9e1fd5a36c65a5b9de5cd65209e89a01d9d81f95ff55b549775bc8056d

스마트폰 브라우저에서 APK 파일의 Raw 링크를 열어 다운로드하고 파일을 눌러 설치한다.
사용자가 신뢰하는 브라우저/파일 앱의 설치 허용 요청을 직접 확인한다.
기존 STEP02 앱을 삭제할 필요 없이 업데이트 조건을 충족하지만 실기기 설치 성공은 NOT RUN이다.
ADB 설치는 본인 PC에서 adb -s SERIAL install -r CreatorFlow-step02r-debug.apk로 진행한다.

이 앱은 STEP02-R UI 미리보기다. 실제 Room 저장·파일 첨부·재생·공유·OS 알림·OCR는 미구현이다.
예시 변경은 메모리 전용이며 프로세스 종료 시 초기화된다.
68개 로컬 단위 검사 통과, Lint 0 errors/0 warnings, 앱/계측 APK 빌드 성공.
클라우드에 연결 기기가 없어 Galaxy S25+ 실행·화면·계측 검증은 NOT RUN이다.
기존 STEP02 APK는 artifacts/step02-ui 브랜치에 그대로 보존한다.
기존 PR https://github.com/jimnnieo-svg/creatorflow-android/pull/1

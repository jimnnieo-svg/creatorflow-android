# CreatorFlow STEP03 Debug APK

[CreatorFlow-step03-debug.apk](CreatorFlow-step03-debug.apk)

- 12,129,196 bytes (11.57 MiB)
- SHA-256 2d567e2dbdd022d2815eee91eda4f0542bc95116ee21773820a5326c8dae725e
- com.jimin.creatorflow / versionCode2 / versionName0.3.0 / minSdk26 / targetSdk35
- 앱 소스 b1d067eb135a755fc46ac796d1c4dd63fcd72b08
- 기존STEP02/02R와 같은 인증서, apksigner 검증 성공
- 인증서 SHA-256 ee14ca9e1fd5a36c65a5b9de5cd65209e89a01d9d81f95ff55b549775bc8056d

스마트폰에서 APK의 Raw 다운로드 링크를 열고 내려받은 파일을 눌러 설치한다.
설치 허용 요청은 사용자가 신뢰하는 브라우저/파일 앱에서 직접 확인한다.
기존 앱은 삭제하지 않고 업데이트 조건을 충족하지만 실제 설치 성공은 NOT RUN이다.

STEP03는 실제 Room6테이블·내부 미디어·Media3·발행 지원·로컬 알림·수동 성과 코드가 연결된 Debug 빌드다.
기존68+신규46 JVM114 PASS, host export DDL10 PASS, Lint0/0, Android 계측34개 컴파일 성공.
실제 스마트폰 설치·Android Room·재생/공유·알림 전달·UI/접근성은 NOT RUN이며 STEP06 검수 대상이다.
OCR·다시 알림·백업/복원·템플릿 등 후속 기능은 구현하지 않았다.
기존STEP02/02R 산출물 브랜치는 수정하지 않았다. STEP03 main Merge/STEP04는 진행하지 않는다.
소스/공개 다운로드 검증은 main 대상 STEP03 PR에서 확인한다.

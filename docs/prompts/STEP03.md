# STEP03 공개 요청 요약

이 파일은 공개 가능한 범위의 요약이며 프롬프트 원문을 대체하지 않는다.
실제 사용자 원문은 Git에서 제외한 docs/private/STEP03_original.txt 및 별도 비공개 백업에 보존했다.
본문·목록·코드/커밋 문자열을 보존했고 전사 파일은 UTF-8 LF다.
SHA-256 4b44ce58e2baf3247141014c42732aed0f82a268deec29383dc63da64026ab50.

목적은 기존 STEP02-R UI를 실제 오프라인 콘텐츠 발행 워크스페이스로 전환하는 것이다.
승인된 작업은 PR #1의 지정 head faffb9f1fd7b0d69eef48822eda36290b7884274 확인·병합,
최신 main 동기화, feature/step03-core 생성, A~G 핵심 구현·오류 수정·검증·로컬 커밋이다.

A Room6테이블·DAO·Singleton·Repository·트랜잭션·스키마.
B 콘텐츠 CRUD·복합 검색·상태·체크리스트·준비/지연·일정.
C 실제 SAF 선택·내부 영속 파일·메타데이터/썸네일·Media3/갤러리·보상 정리.
D Clipboard·FileProvider·SNS 공유/대안·수동 완료/URL/조회수.
E UTC/ZoneId·복수 알림·권한/일반 예약·취소/재예약·부팅/시간/앱 재실행 복구·상세 진입.
F MANUAL 성과 CRUD·유일 키 확인·지표/7·30일·실제 날짜 간격/누락·실제 차트/홈.
G 기존68개 회귀·신규 JVM·Room/UI 계측 작성/컴파일·네 Gradle 명령·APK/문서/보안.

기술 버전과6개 Fragment/4개 탭 및 STEP02-R 디자인을 유지한다.
실기기 UI 검수/ADB 종합 QA는 사용자 결정으로 STEP06에 연기했다.
실제 Android 실행을 PASS로 기록하거나 디자인을 최종 승인한 것으로 기록하지 않는다.
STEP03 Push·신규 PR·main Merge는 별도 승인 대상이다.
OCR·다시 알림·백업·템플릿·자동 게시·로그인 등 후속 기능을 구현하지 않는다.
최종 보고는 사용자 원문의30항목을 따른다.

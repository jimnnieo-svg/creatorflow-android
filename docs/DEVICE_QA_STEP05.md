# STEP05 실제 실행 QA 상태와 STEP06 계획

실제 Android 엔진 실행0회, 실제 SNS 통계 캡처 제공0장. 정확도 측정 NOT RUN.
기존 화면 디자인 시안/사용자 UI 문제 보고를 OCR 정답 이미지로 사용하지 않았다.
JVM parser fixture는 합성 text/box이며 실제 OCR 출력이 아니다.
OCR engine 계측2개는 Canvas로 생성하는 합성 English/Korean Bitmap smoke test이며 **아직 실행하지 않았다**.
MigrationTestHelper2개도 실제 실행하지 않았다. 전체 Android 계측61개는 컴파일만 했다.

현재 Linux 클라우드 KVM 없음, emulator 설치/사용 없음, 사용자 PC USB 전달 없음.
adb devices -l은 read-only 홈의 .android 생성 실패로 server 시작 불가(device-capability.log).
connectedDebugAndroidTest/실제 설치/갤러리·공유/크롭/회전/확인/Room/알림/미디어 회귀/충돌·ANR는 **NOT RUN**.
실기기 종합 QA는 사용자 결정대로 STEP06 로컬 Codex에서 수행한다. 이번 STEP06을 시작하지 않았다.

## 로컬 실기기에서 확인할 항목 — 미실행 계획

1. Galaxy S25+ 모델/Android 버전/화면 밀도·글꼴·시스템 탐색 모드 실제 기록.
2. STEP04 review 서명 키를 안전하게 백업하고 인증서 일치 확인. 기존 .review 앱/DB/미디어를 삭제하지 않고
   code3→4 업데이트와 v1→v2 보존을 검사. 원본 com.jimin.creatorflow는 별도 보존.
3. 기기에서 Room/Repository/Migration 계측61개 실행. 합성 테스트 DB만 정리하며 개인 DB를 초기화하지 않는다.
4. 허가된 실제 YouTube Studio/Instagram/Naver Blog 캡처를 한국어/영어로 비공개 확보.
   원본 hash·앱 버전·언어·정답 지표/수치/단위/기간/기준일을 먼저 기록한다.
5. airplane/offline 상태에서 bundled 모델 첫 실행, 갤러리 복수8장·공유1/복수·회전/크롭/복원/취소·실패/부분 성공.
6. 누적/기간/보유 수/순증감·시간/축약·백분율을 항목별 대조. 정보가 없는 날짜/채널/기준을 지어내지 않는지 확인.
7. 같은 이미지/재압축/회전재선택, 같은 날짜의 누적+기간 공존, 상충 값, 기존 MANUAL 보호, stale 동의/삭제,
   예상치 못한 DB 오류·process kill/restart 후 영속성/중복 방지·임시 이미지 정리.
8. 홈/성장 Flow 자동 갱신,7/30일 관측/7·28·30일 측정 기준, 비중첩/중첩 비교, 음수/0/큰값/시간/추정 badge.
9. STEP04 일요일/toolbar여백/insets/마지막 항목/카드 정렬/수동 Dialog 회전, 긴 입력·TalkBack·키보드/가로 회귀.
10. 실제 원본/실행 결과를 비공개 보존하고 플랫폼/지표/수치·단위/날짜·기간별 정확 수/전체 수/오검출/확인 필요/실패를 분리 기록.
    정답 레이블을 engine 출력으로 위장하거나 합성 테스트를 실제 SNS 캡처 정확도로 집계하지 않는다.

앱 범위 로그/캡처만 수집하고 개인 사진·메시지·연락처·다른 앱 데이터에 접근하지 않는다.
개인정보 포함 캡처/로그/키는 공개 저장소에 올리지 않는다. 수신/설치/실제 UI PASS는 실제 실행 후에만 표기한다.

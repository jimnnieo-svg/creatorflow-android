# STEP04 실제 기기 검증 상태

2026-12-17 Asia/Seoul. 사용자 결정: ADB 종합 QA는 STEP06 로컬 Codex에서 수행한다.
현재 클라우드에 사용자 PC USB 기기를 전달하지 않았다. /dev/kvm 없음, 에뮬레이터 없음.
adb devices -l은 이 sandbox의 읽기 전용 홈 아래 .android 생성 실패로 server 시작에 실패했다.
이는 연결 기기 목록이 비어 있다고 성공 조회한 결과와 다르다. 로그는 evidence/step04/device-capability.log에 보존한다.
임의 네트워크 스캔·포트 공개·보안 설정 변경을 하지 않았다. connectedDebugAndroidTest는 실행하지 않았다.

| 검증 | 상태 | 증거/다음 확인 |
|---|---|---|
| 사용자 보고 UI8개 대응 소스 | IMPLEMENTED | STEP04_CODE_AUDIT.md U01~U08 |
| JVM 회귀 테스트 | VERIFIED | 129실행, 실패/오류/skip0 |
| Lint | VERIFIED | 0 errors / 0 warnings |
| Room host SQLite DDL | VERIFIED (호스트 한정) | 10실행. Android Room과 구분 |
| Android 계측43개 컴파일 | VERIFIED (컴파일 한정) | assembleDebugAndroidTest |
| Android 계측43개 실행 | NOT RUN | 실제 실행0 |
| 기존 앱과 review 동시 설치 | NOT RUN | 패키지/인증서 메타데이터만 확인 |
| 사용자 앱 업데이트 | 미지원 | 다른 패키지/서명. 기존 앱 삭제 금지 |
| Samsung Galaxy S25+ Android 버전/밀도 | NOT RUN | 실제 기기 정보를 읽지 않았음 |
| 6화면/4탭/캘린더7일/mini 카드/성장 카드 | NOT RUN | 기기 화면·폰트1/1.3/2배·가로 확인 필요 |
| 키보드/제스처/3버튼/시스템 바/마지막 문구 | NOT RUN | Insets/터치/스크롤 실제 확인 필요 |
| 성과 Dialog 회전·중복·수정·삭제 | NOT RUN | 관리형 창/Material 피커 런타임 확인 |
| Room 재시작·영속성·경합·샘플 보호 | NOT RUN | RoomRepositoryTest31개 실제 실행 필요 |
| 파일 가져오기·취소·교체·원본 보호·재생 | NOT RUN | SafeFiles JVM과 Android 실제 실행 구분 |
| 공유/클립보드/알림/재부팅/Doze/권한 변경 | NOT RUN | 실제 Android 앱/OS 동작 필요 |
| 충돌/ANR/접근성/Windows Android Studio | NOT RUN | 이번 실행 자료 없음 |

작업자가 새 스마트폰 캡처·동영상·Logcat을 생성하지 않았다. docs/SCREENSHOTS에 가상 증거를 넣지 않았다.
스마트폰 문제는 사용자 보고에서 접수했다. 제공되지 않은 실제 캡처를 분석했다고 기록하지 않는다.

STEP06에서 사용할 APK는 com.jimin.creatorflow.review / CreatorFlow 검토다.
기존 com.jimin.creatorflow 앱/데이터를 보존한 채 별도 설치한다. 데이터가 있는 앱을 삭제하거나 초기화하지 않는다.
같은 review 키가 없는 APK를 기존 review 앱 위에 덮어쓰지 않는다. 장기 키와 비공개 백업을 먼저 확정한다.
앱 한정 로그/캡처를 비공개 보존하고 개인정보 검토 전 공개 저장소에 올리지 않는다.

# STEP 02-R 실기기 QA 및 로컬 연결 안내

2026-12-15 KST. 요청 대상은 Samsung Galaxy S25+다.
실제 연결 기기가 없어 모델·Android 버전·기기 API를 확인하지 못했다.
사용자가 지정한 모델을 실측 모델로 기록하지 않는다.

## 실제 연결 확인

`adb version`은 1.0.41 / Platform Tools 37.0.3으로 정상 종료했다.
`adb devices -l`의 기기 목록과 `adb mdns services`의 검색 결과가 모두 비어 있다.
`/dev/bus/usb`가 없으므로 사용자 PC에 꽂은 USB를 이 클라우드가 직접 열 수 없다.
사용자가 이후 본인 PC의 USB 디버깅 연결 완료를 알렸다. 재확인한 클라우드의 기기/mDNS 목록은 여전히 비어 있다.
PC USB 연결은 이 클라우드로 자동 전달되지 않는다.
무선 디버깅 연결 주소·페어링 및 클라우드에서 접근 가능한 경로도 제공되지 않았다.
`/dev/kvm`도 없다. 네트워크 스캔이나 다른 기기 접근은 하지 않았다.
원본 확인 결과는 [adb-availability.log](evidence/step02r-publication/adb-availability.log)에 있다.

## 실제 QA 결과

아래 기기 검증은 모두 연결 부재로 BLOCKED이며 실행 결과는 NOT RUN이다.
기기 테스트를 시작하지 않았으므로 기기에서 관측한 FAIL, 수정 전후 캡처,
Logcat 오류 기록, 충돌/ANR 부재를 주장할 근거가 없다.

| 항목 | 결과 | 미실행 범위 |
|---|---|---|
| Galaxy S25+ 식별 / Android 버전 | NOT RUN | getprop, 연결 식별 |
| 설치·기존 STEP02 업데이트·앱 시작 | NOT RUN | install -r, am start |
| 홈 대시보드 | NOT RUN | 히어로·통계·타임라인 렌더링 |
| 주간 발행 캘린더 | NOT RUN | 날짜 선택·예정/완료 표시 |
| 콘텐츠 보관함 | NOT RUN | 미디어 카드·목록 스크롤 |
| 검색 및 복합 필터 | NOT RUN | 입력·채널/상태 조합 |
| 콘텐츠 등록 및 수정 | NOT RUN | 긴 입력·오류·미저장 보호 |
| 미디어 첨부 미리보기 | NOT RUN | 예시 추가·교체·제거·순서 |
| 콘텐츠 상세 | NOT RUN | 원고·자료·체크·완료 확인 |
| 발행 날짜 및 시간 선택 | NOT RUN | 날짜/시간 대화상자 |
| 복수 미리 알림 | NOT RUN | 선택·비활성·화면 재생성 |
| 성장 인사이트 및 차트 | NOT RUN | 면적 차트·텍스트 대안 |
| 채널·기간·지표 필터 | NOT RUN | 7/30일 및 기록 없음 |
| 설정 | NOT RUN | 채널·기본 알림·초기화 보호 |
| 하단 네비게이션 4개 | NOT RUN | 이동·선택 표시·Back |
| 시안 비교 | NOT RUN | 밀도·타이포그래피·색/그라데이션·카드/여백 |
| 텍스트·버튼·필터 잘림 | NOT RUN | 작은 화면·큰 글씨 |
| 하단 메뉴·키보드 | NOT RUN | Insets·IME 겹침 |
| 회전·긴 입력·스크롤·전환 | NOT RUN | 상태 보존·터치 동작 |
| 접근성 | NOT RUN | TalkBack·초점·터치 영역 실측 |
| 충돌·ANR | NOT RUN | 앱 범위 Logcat·실행 관찰 |
| 스크린샷·UIAutomator | NOT RUN | 실제 캡처·화면 구조 |
| connectedDebugAndroidTest | NOT RUN | 실제 계측 실행 0개 |

로컬 JVM 68개·Lint·APK/계측 APK 빌드 결과는 [TEST_REPORT.md](TEST_REPORT.md)에 있다.
정적 대비/XML/Navigation 검증과 실기기 UI 검증은 별개다.
실제 Room·파일 첨부·영상 재생·복사/공유·OS 알림·OCR는 미구현이므로
이 기기 연결만으로 실제 기능을 검증할 수 없다. UI 예시만 검토할 수 있다.

## Windows PC에서 연결

1. Android Studio SDK Manager의 Android SDK Platform-Tools를 설치한다.
   필요하면 Samsung 공식 USB 드라이버를 사용한다.
2. 사용자가 스마트폰의 개발자 옵션·USB 디버깅을 직접 설정하고 데이터 USB 케이블로 연결한다.
   잠금 해제 후 신뢰하는 본인 PC의 RSA 요청을 확인한다.
   이 클라우드에서는 기기 보안 설정을 변경하지 않았다.
3. 아래 명령을 Android Studio 터미널에서 실행한다. adb가 PATH에 없으면
   본인 SDK의 platform-tools/adb.exe 전체 경로를 사용한다.
   `SERIAL`은 본인의 `adb devices -l` 결과로만 바꾸며 공개 기록에서 제외한다.

```powershell
adb devices -l
adb -s SERIAL shell getprop ro.product.model
adb -s SERIAL shell getprop ro.build.version.release
adb -s SERIAL shell getprop ro.build.version.sdk
Get-FileHash .\CreatorFlow-step02r-debug.apk -Algorithm SHA256
adb -s SERIAL install -r .\CreatorFlow-step02r-debug.apk
adb -s SERIAL shell am start -n com.jimin.creatorflow/.MainActivity
$env:ANDROID_SERIAL = 'SERIAL'
.\gradlew.bat connectedDebugAndroidTest
```

기대 SHA-256은 `420a9a3e9c6ecec78b0dd7ae4851c29b207a9cc4e7a61c0c43ac02b6c3bad871`이다.
동일 applicationId·동일 서명·동일 versionCode 1이므로 기존 Debug 앱 위의 업데이트 조건은
충족한다. 실제 설치 성공 여부는 아직 검증하지 않았다. 업데이트 실패 시 uninstall이나
데이터 삭제를 하지 말고 정확한 install 오류를 확인한다.
현재 앱의 예시 데이터는 메모리 전용이며 프로세스 종료 시 사라진다.

## CreatorFlow 범위의 비공개 증빙 수집

화면에 CreatorFlow만 표시하고 개인 알림이 없는 상태에서 캡처한다.
PC의 저장소 밖 비공개 폴더에 저장하고 공개 업로드 전에 내용을 직접 검토한다.
아래 캡처는 Windows cmd.exe에서 실행한다. 구형 PowerShell의 바이너리 리다이렉션을 피한다.

```bat
adb -s SERIAL exec-out screencap -p > creatorflow-home.png
adb -s SERIAL shell uiautomator dump /data/local/tmp/creatorflow-ui.xml
adb -s SERIAL pull /data/local/tmp/creatorflow-ui.xml creatorflow-ui.xml
adb -s SERIAL shell pidof -s com.jimin.creatorflow
```

위 pidof 결과를 PID에 넣어 `adb -s SERIAL logcat --pid=PID -d > creatorflow-logcat.txt`로
현재 앱 프로세스 로그만 수집한다. 앱이 재시작되면 PID를 다시 확인한다.
PID가 사라지면 이 명령만으로 이전 프로세스의 충돌을 검증할 수 없으므로 한계를 기록한다.
전체 앱 로그 덤프·다른 앱 화면 접근·데이터 초기화·기기 리셋은 하지 않는다.
터치/스크롤은 현재 앱의 실제 스크린샷·UI 구조에서 확인한 좌표로만 수행한다.
수정이 생기면 전후 캡처·재빌드·같은 서명 업데이트·같은 항목 재검증을 남긴다.

USB 대신 무선 디버깅을 사용하려면 본인 PC와 기기에서 사용자가 승인한
페어링 및 디버깅 주소로 `adb pair` / `adb connect`를 실행한다.
기기의 사설 LAN 주소는 이 클라우드에서 바로 접근되지 않을 수 있다.
페어링 코드·IP·기기 일련번호·개인정보가 있는 캡처/로그는 공개 저장소에 올리지 않는다.

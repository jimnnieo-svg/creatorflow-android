# STEP03 Android/실기기 QA 상태

실기기 UI·Android Room/SQLite·설치/재실행·재생·외부 공유·실제 알림 수신·재부팅/Doze·접근성·Windows 빌드는 NOT RUN이다. 사용자 결정으로 기기 QA는 STEP06으로 연기했으며 디자인 최종 승인/실기기 검증 완료를 의미하지 않는다.
대상 요청 기기 Samsung Galaxy S25+의 현재 모델/Android 버전은 실제 측정하지 않았다.
사용자 PC USB가 이 클라우드에 전달되지 않으며 네트워크 스캔·포트 공개·보안 설정 변경을 하지 않았다.

| 항목 | 상태 |
|---|---|
| 설치/기존 APK 업데이트/프로세스 재실행 | NOT RUN |
| Room DAO·SQLite FK/UNIQUE·cascade·transaction·재개방 | NOT RUN |
| 6개 화면·4개 탭·주간 캘린더·검색·CRUD·체크 | NOT RUN |
| 실제 SAF 선택·대용량/누락/공간 부족·파일 교체 | NOT RUN |
| 실제 영상 재생/seek/9:16·16:9/사진 갤러리/확대 | NOT RUN |
| Clipboard/공유 대상 앱·미설치 대안·외부 URL | NOT RUN |
| 알림 허용/거부·정확/일반 예약·수신/클릭 | NOT RUN |
| 일정 변경/취소·재부팅/시간대/Doze·강제 중지 | NOT RUN |
| 성과 CRUD·기간/채널·실제 Canvas 렌더링 | NOT RUN |
| 시안 비교·큰 글씨·IME/회전·스크롤·TalkBack | NOT RUN |
| 충돌/ANR·UIAutomator·Logcat·캡처 | NOT RUN |
| Windows Android Studio 실제 빌드 | NOT RUN |

계측34개는 NavigationSmoke3, RoomRepository26, MediaAndroid2, CoreUiWorkflow3이다.
테스트 APK 생성은 PASS, 실제 실행은0개다. 테스트는 별도 UUID DB/테스트 폴더 또는 자신이 생성한
합성 데이터만 정리하도록 작성했다. 실제 사용자 자료를 테스트 fixture로 사용하지 않았다.

STEP06에서 본인 PC의 Android Studio/Platform-Tools와 Samsung 드라이버를 준비하고
사용자가 USB 디버깅/RSA를 직접 확인한 뒤 `adb devices -l`에서 대상 기기를 선택한다.
`adb -s SERIAL install -r CreatorFlow-step03-debug.apk`로 업데이트하고 앱 데이터/원본 미디어를 삭제하지 않는다.
`ANDROID_SERIAL`을 대상 기기로 지정하고 `./gradlew connectedDebugAndroidTest` 또는 Windows BAT를 실행한다.
상세 로컬 절차는 [이전 연결 안내](DEVICE_QA_STEP02R.md)를 참고하되 APK 이름/해시는 현재 STEP03 값을 사용한다.
스크린샷·앱 PID 한정 Logcat은 비공개 폴더에 보존하고 개인정보를 검토하기 전 공개하지 않는다.
현재 실제 캡처/수신 로그/수정 전후 화면/실기기 PASS 증거는 없다.

- applicationId com.jimin.creatorflow / versionCode2 / versionName0.3.0
- minSdk26 / compileSdk35 / targetSdk35 / JDK17
- 용량 12,129,196 bytes (11.57 MiB)
- SHA-256 `2d567e2dbdd022d2815eee91eda4f0542bc95116ee21773820a5326c8dae725e`
- 앱 빌드 `app/build/outputs/apk/debug/app-debug.apk`
- 별도 보존 `/workspace/creatorflow-artifacts/step03/CreatorFlow-step03-debug.apk`
- apksigner verify PASS, v2 서명, 기존STEP02/02R 인증서와 동일
- 인증서 SHA-256 `ee14ca9e1fd5a36c65a5b9de5cd65209e89a01d9d81f95ff55b549775bc8056d`
- 실제 권한 POST_NOTIFICATIONS / RECEIVE_BOOT_COMPLETED / SCHEDULE_EXACT_ALARM / AndroidX 자체 signature 권한
- INTERNET·ACCESS_NETWORK_STATE·전체 갤러리/파일 접근 권한 없음
- 동일 서명·동일 패키지·versionCode1→2로 업데이트 조건 충족, 실제 업데이트 설치 NOT RUN
- STEP03 원격 APK 배포는 하지 않았다. 기존STEP02/02R 공개 APK는 보존한다.

## 사용자 재확인 정책
개발은 클라우드에서 계속한다. 실제 ADB 기반 종합 QA 및 디버깅은 STEP06에서 로컬 Codex를 활용해 수행한다.
현재 Android 런타임/실기기 검증은 NOT RUN이다. STEP03 main Merge 및 STEP04 착수는 별도 승인 대상이다.

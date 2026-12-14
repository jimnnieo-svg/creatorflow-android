# CreatorFlow STEP02 Debug APK

2단계 UI 확인용 설치 파일입니다.

- 원본 소스 커밋 1950ce72e543d0de47b71e85e3e084c73888eca6
- 소스 브랜치 feature/step02-ui
- 검토 PR https://github.com/jimnnieo-svg/creatorflow-android/pull/1
- Android 8.0(API26) 이상, 패키지 com.jimin.creatorflow, 버전0.1.0
- CreatorFlow-step02-debug.apk, 8,197,519 bytes, 약7.82 MiB
- SHA-256 d23cbfef88a14d71082436c47bc304950f7462e3ce4f98f64dee82f57b5b537c
- 단위 테스트35개 통과, Lint 오류/경고0건, APK v2 서명 검증
- 실제 스마트폰 설치·실행과 계측 테스트는 아직 NOT RUN

Android 스마트폰에서 APK 파일의 Raw/Download를 눌러 내려받고 파일을 열어 설치합니다.
설치 허용을 묻는 경우 파일을 연 브라우저 또는 파일 앱의 '알 수 없는 앱 설치'를 허용합니다.
설치 후에는 해당 허용을 다시 끌 수 있습니다.

현재 앱은 UI 미리보기이며 입력·체크·조회수·삭제 변경은 메모리에만 반영됩니다.
앱 프로세스 종료 시 미리보기 변경이 사라집니다. Room DB·실제 영속 CRUD는 아직 구현하지 않았습니다.

이 브랜치는 APK·체크섬·설치 안내만 배포합니다.
클라우드가 GitHub 릴리스 업로드 도메인을 차단해 Git 전송을 이용한 다운로드 경로를 제공했습니다.
main으로 Merge하지 않았고 3단계 개발도 시작하지 않았습니다.

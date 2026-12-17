# STEP04/05 검토 APK 서명 정책

2026-12-17 추가 사용자 승인. 이전 클라우드의 원래 Debug 키가 없어 동일 서명 재빌드는 불가능했다.
새 키를 저장소 밖에 생성하고 .review suffix를 사용한다. 키/암호/개인 환경은 Git에 넣지 않는다.

- 기본 applicationId: com.jimin.creatorflow (변경 없음)
- Debug applicationId: com.jimin.creatorflow.review
- Debug label: CreatorFlow 검토
- versionCode3 / versionName0.4.0-review
- FileProvider authority: com.jimin.creatorflow.review.media
- 기존 com.jimin.creatorflow와 패키지/인증서가 다르므로 기존 앱 업데이트 호환성 없음.
- 두 앱은 별도 앱/DB/미디어/설정으로 동시 설치 가능하도록 구성했다. 실제 동시 설치 NOT RUN.
- 기존 앱 삭제·사용자 데이터 초기화·자동 이전을 수행하지 않는다. 검토 앱 최초 데이터는 별도 빈 DB다.
- 복원한 STEP03 원본 APK와 원격 STEP02/02R 산출물/브랜치를 변경하지 않았다.
- 새 키와 비공개 설정은 workspace 외부 개발 도구 영역과 별도 비공개 백업에 보존했다.
  같은 클라우드 내 복사본은 환경 소멸에 대한 영구 백업이 아니다. STEP06에서 로컬 장기 키/백업을 확정한다.
- STEP05에서도 동일 review 패키지/키 정책을 유지한다. 새 환경에서 작업 전 키 보존부터 확인한다.

## 재현 빌드

외부 환경변수 CREATORFLOW_REVIEW_KEYSTORE, CREATORFLOW_REVIEW_STORE_PASSWORD,
CREATORFLOW_REVIEW_KEY_ALIAS, CREATORFLOW_REVIEW_KEY_PASSWORD가 모두 제공되면 해당 키를 사용한다.
경로나 비밀번호를 소스/커밋/공개 로그에 복사하지 않는다.

Windows Android Studio/JDK17에서 별도 서명 환경이 없으면 표준 개발용 Debug 키로 .review 앱을 빌드한다.
그 APK는 클라우드 review APK와 인증서가 다를 수 있으므로 업데이트 호환을 주장하지 않는다.
같은 review 앱을 업데이트하려면 안전하게 보존한 같은 키가 필요하다.
데이터가 있는 앱을 서명 불일치 해결 목적으로 삭제하지 않는다.

추가 승인 후 STEP04 검토 APK를 별도 artifact 브랜치에 배포한다. STEP04 원격 반영/PR/main Merge는 추가 승인 범위이며 STEP05는 미착수다.
최종 인증서·SHA-256·APK 크기는 evidence/step04/apk-metadata.json 및 STEP04_REPORT.md를 따른다.

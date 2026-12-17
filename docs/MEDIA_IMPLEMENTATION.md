# STEP03 실제 미디어

SAF OpenDocument/OpenMultipleDocuments를 사용한다. 전체 갤러리/스토리지 권한은 없다.
사용자가 선택한 URI만 열어 앱의 filesDir/media에 복사한다. 원본 URI를 삭제/수정하지 않는다.
내부 이름은 UUID + 허용 확장자, 표시 이름은 별도로 길이/제어문자를 정리한다.
정규식과 canonical 부모 검증으로 경로 순회/충돌을 차단한다.

SafeFiles는64KiB 버퍼로 스트리밍 복사하며 실제 byte 수와 SHA-256을 계산한다.
.partial → fsync → rename 완료 뒤에만 첨부 후보가 된다. 실패·취소·빈 파일은 partial을 제거한다.
MediaStore는 IO에서 MIME·표시 이름·Bitmap bounds 또는 MediaMetadataRetriever의 실제 길이/크기를 읽는다.
지원 형식 MP4/WebM/MKV, JPEG/PNG/WebP/GIF/HEIC(실제 디코더 지원에 따름).
읽을 수 없거나 손상·비지원 미디어는 오류로 처리하고 복사한 신규 파일을 정리한다.
공간은 StorageManager의 allocatable bytes 사전 확인 및 StatFs available bytes의 스트리밍 예비 공간으로 검사한다.
총 크기가 불명확하면 indeterminate 표시와 실제 복사 byte만 보여 주며 임의 %를 만들지 않는다.
취소 버튼이 import job을 취소하고 fragment-scoped EditorViewModel이 회전 동안 job/초안을 보유한다.

같은 콘텐츠에 같은 hash/역할의 파일을 다시 선택하면 중복을 알리고 신규 복사본만 제거한다.
썸네일 역할과 일반 사진은 구분한다. 파일 교체는 새 복사/검증 성공 전 기존 파일을 삭제하지 않는다.
DB 저장 실패 시 기존 DB/파일은 유지하고 신규 초안 파일은 재시도 가능하다.
성공 후 제거된 옛 파일만 정리하며 초안 이탈 시 자신이 가져온 미저장 파일만 정리한다.
프로세스가 중단된 partial/미참조 파일은 다음 초기화에서24시간 유예 후 정리한다.
참조된 파일과 최근 초안은 보존한다. DB 삭제 후 물리 삭제 실패는 고아 정리에서 재시도한다.
SQLite와 파일 시스템의 원자성은 보장할 수 없으므로 이 보상/복구 경계를 명시한다.

상세 Media3 PlayerView/ExoPlayer는 재생·일시 정지·시간/seek·FIT 비율을 제공한다.
다른 파일로 이동하면 재생 위치를 초기화하고 onStop/onDestroyView에서 release한다.
확대 플레이어는 중단 위치를 보존하고 복귀 시 player를 다시 만든다. 자동 배경 재생은 하지 않는다.
사진은 이전/다음·인덱스·확대 Dialog와 pinch zoom을 제공한다.
Bitmap은 bounds 기반 sample decode,8MiB LRU, view별 요청 key와 lifecycle scope로 제한한다.
EXIF 방향/반전을 적용하고 attach 전 bind는 doOnAttach에서 실제 로딩을 재시도한다.
영상 썸네일은 API27+ scaled retriever, API26은 bounded MINI legacy API를 사용한다.
API26 호환 호출의 Kotlin DEPRECATION 억제는 이 작은 호환 함수에만 한정하며 Lint 검사/기준을 끄지 않는다.
실제 파일이 없거나 읽을 수 없으면 UNAVAILABLE/플레이스홀더이며 준비 완료 조건에서 제외한다.

JVM SafeFiles11개와 규칙 검증 PASS. Android 실제 provider/메타데이터 테스트2개를 작성·컴파일했다.
실제 URI/대용량·저장 공간·코덱·재생·회전·사진 확대 런타임 QA는 NOT RUN, STEP06 대상이다.

## STEP04

withContext(IO)에서 복사를 끝냈지만 결과 전달 시 취소되는 경로에서도 완료 경로를 바깥에서 추적하고
NonCancellable IO로 새 내부 복사본을 정리한다. 기존 원본/기존 정상 첨부는 먼저 삭제하지 않는다.
importing 중 외부 draft 편집은 방어하고 성공한 importer만 draft를 반영한다.
기존 SafeFiles11개 JVM 회귀는 유지. 실제 Android importer/재생/공유·취소 race는 NOT RUN.

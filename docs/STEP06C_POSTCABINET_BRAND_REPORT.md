# STEP06-C PostCabinet 브랜드 적용 — 2026-12-18

## 적용 내용

- 사용자 제공 아이콘 원본을 `docs/brand/postcabinet_icon_source.png`에 그대로 보존했다.
- 폴더 심벌의 픽셀 윤곽에서 투명 전경과 테마용 단색 마스크를 만들고 Android 밀도별 아이콘 리소스로 내보냈다. 배경은 차콜 `#262822`, 심벌은 비비드 오렌지 `#FF612E`로 맞췄다.
- Adaptive Icon의 배경·전경·monochrome 레이어, 앱 아이콘, Android 12+ 스플래시 배경/아이콘을 적용했다.
- 런처 표시명, 설정 화면 워드마크와 앱 정보 설명을 `PostCabinet(포스트캐비닛)`으로 바꿨다. 앱 내 텍스트/미디어 공유 레이블도 PostCabinet으로 변경했다.
- 공통 텍스트 및 차콜 헤더 색상 토큰을 브랜드 차콜로 맞추고 기존 오렌지·딥 올리브 토큰을 유지했다.
- 프로젝트 경로, 저장소, applicationId/package, Room 데이터베이스 이름과 사용자 데이터 구조는 변경하지 않았다. Room 스키마 변경이나 Migration도 없다.

## 아이콘 안전 영역 검토

Adaptive 전경의 불투명 심벌 픽셀에서 중심으로부터 가장 먼 점은 108dp 캔버스 반경의 0.285였다. Android adaptive icon의 중앙 66dp 안전 원 반경(33/108 = 0.306) 안에 포함되며, 경계 여유는 약 2.3dp다. 사각형, 원형, 삼성 One UI와 유사한 둥근 사각 마스크를 적용한 축소 미리보기에서 심벌이 잘리지 않았다. 48px, 32px, 24px 미리보기에서도 오렌지 외곽선이 차콜 배경과 분리된다.

![PostCabinet 아이콘 마스크 및 축소 미리보기](brand/icon_mask_preview.png)

이 검토는 정적 리소스와 마스크 시뮬레이션 결과다. 새 APK가 만들어지지 않아 Galaxy S25+의 One UI 런처/실제 스플래시 육안 검증은 이번 변경에서 NOT RUN이다.

## 검증 결과

| 항목 | 결과 |
|---|---|
| Android Build Tools 35.0.0 `aapt2 compile --dir app/src/main/res` | PASS |
| Adaptive 전경·monochrome 밀도별 파일 및 아이콘 윤곽 안전 영역 | PASS (정적 검사/마스크 미리보기) |
| `assembleDebug`, JVM 테스트 | BLOCKED — Gradle 8.11.1이 기존 사용자 캐시의 Kotlin DSL `metadata.bin` 누락으로 프로젝트 설정 이전 단계에서 중단. 테스트 실행 수 0. |
| Galaxy S25+ 설치/One UI 육안 확인 | NOT RUN — APK 생성 불가, ADB 서버도 `could not read ok from ADB Server`로 시작되지 않음. |

Gradle 캐시 접근자 폴더는 문제 진단 중 임시로 이름을 바꿨다가 원래 경로로 복구했다. 캐시 파일은 삭제하지 않았다. 동일 캐시 오류가 재현되어 앱 소스의 빌드 실패로 분류하지 않았다. 다음 검증 전 Gradle 캐시 접근 문제를 복구한 뒤 `assembleDebug`, `testDebugUnitTest`, S25+ 설치 확인을 다시 실행해야 한다.

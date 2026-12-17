# STEP 05 review APK delivery

This artifact branch preserves the STEP04 review APK and adds the separate STEP05 review APK. Neither APK is included in the application source PR.

## Source PR result

- [PR #4](https://github.com/jimnnieo-svg/creatorflow-android/pull/4) was merged into `main` on 2026-12-17.
- Main merge commit: [`c73a3a6e8fe7717a4b0208104212c5678d1a3290`](https://github.com/jimnnieo-svg/creatorflow-android/commit/c73a3a6e8fe7717a4b0208104212c5678d1a3290).
- The source feature branch and this artifact branch are preserved. STEP06 remains unstarted pending separate user approval.

- STEP05 version: `0.5.0-review`, versionCode 4, `com.jimin.creatorflow.review`.
- Size: 56,356,918 bytes.
- SHA-256: `63cec316fa22b5103df9ad522088b1ef13a11916e25f7ab1552e4b759b223e97`.
- Signing certificate SHA-256: `0b3104b7ad80fda56fc22c993d68e43cb98a8c6c534a986246249a9a38fca1be`, matching STEP04 review.
- Expected update path is STEP04 review code3 to STEP05 review code4 with same package/certificate. Actual install, data retention and Android Room v1→v2 execution are NOT RUN.
- Original package `com.jimin.creatorflow` is separate and is not replaced or removed. Keep all installed apps and their data.
- The STEP05 APK contains bundled Korean/Latin ML Kit dependencies, but actual engine execution and real SNS statistics screenshot accuracy are NOT RUN.

`SHA256SUMS` contains hashes for both preserved review APKs. Public download verification is recorded after the artifact branch is pushed and the public URL is fetched back.

## Public download verification

- Direct APK: https://raw.githubusercontent.com/jimnnieo-svg/creatorflow-android/d0260b97465654b778125686ad84562d3342de39/CreatorFlow-step05-review-debug.apk
- Re-downloaded public file size: 56,356,918 bytes.
- Public download SHA-256 and local build SHA-256 both equal `63cec316fa22b5103df9ad522088b1ef13a11916e25f7ab1552e4b759b223e97`.
- Full byte comparison: identical (`cmp` exit 0).
- `apksigner verify --print-certs` succeeded for both files. Both certificate SHA-256 values equal `0b3104b7ad80fda56fc22c993d68e43cb98a8c6c534a986246249a9a38fca1be`.

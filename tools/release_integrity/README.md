# PatronHubDevs release integrity (reusable standard)

Goal: every officially signed release APK has a SHA-256 identity that can be checked **independently of the APK**.

```
signed release APK --> make_manifest.py --> <apk>.manifest.json + <apk>.sha256   (published separately, over HTTPS)
downloaded APK + trusted manifest --> verify_apk.py --> VERIFIED / HASH MISMATCH / SIGNATURE MISMATCH / ...
```

Only Python 3 (standard library) is needed. `apksigner` from the Android SDK build-tools is **strongly recommended**: it is the only
piece that cryptographically validates the APK signature. `keytool` (JDK) is used as a fallback for v1 signatures.

## 1. Sign the release (no secrets in the repository)
Set these environment variables, then build. They are read in `app/build.gradle.kts`; nothing is stored in the project.
```
PH_KEYSTORE_FILE=C:\secure\patronhubdevs-release.jks   PH_KEYSTORE_PASSWORD=...   PH_KEY_ALIAS=...   PH_KEY_PASSWORD=...
```
Without `PH_KEYSTORE_FILE` the release APK is unsigned and no manifest can be created. Keep using the same keystore for every
release: a different certificate breaks updates for installed users.

### Signing with your own script instead
If a separate script signs `app-release-unsigned.apk` (for example with `apksigner`), skip step 1 and point the task at the signed file:
`.\gradlew.bat releaseIntegrityManifest -PreleaseApk=C:\path\to\Calendar-v0.5.3-build7.apk`.
Use the same timestamp for the build and the manifest: `-PbuildTimestampUtc=2026-11-26T08:00:00Z` on both `assembleRelease` and the manifest task.
Keep the signed APK file name meaningful (it is recorded in the manifest).

## 2. Create the manifest
```
.\gradlew.bat releaseIntegrityManifest        # Linux/macOS: ./gradlew releaseIntegrityManifest
```
Output in `app/build/release-integrity/`: `<apk>.manifest.json` and `<apk>.sha256`. The hash is computed from the final signed APK
bytes. The manifest holds publisher, application name, package ID, version name/code, APK file name, APK SHA-256, signing
certificate SHA-256, UTC build timestamp and release channel. It contains no secrets.
Manual use: `python tools/release_integrity/make_manifest.py --help`.

**Publish the manifest through an official channel that is separate from the APK** (for example the official PatronHubDevs release
page over HTTPS) and protect it from tampering. A checksum served next to the file it describes proves nothing.

## 3. Verify an APK
```
python tools/release_integrity/verify_apk.py --manifest Calendar-release.apk.manifest.json --apk Calendar-release.apk
```
Optional: `--apksigner <path>` (otherwise found via `APKSIGNER`, `PATH`, `ANDROID_HOME`/`ANDROID_SDK_ROOT`) and
`--expected-cert-sha256 <fingerprint>` to pin the publisher certificate from a second trusted source.

| Status | Meaning | Exit |
|---|---|---|
| VERIFIED - HASH AND SIGNATURE MATCH | hash equals the manifest, apksigner validated the signature, certificate equals the expected one | 0 |
| HASH MISMATCH | the file differs from the released APK | 1 |
| SIGNATURE MISMATCH | other certificate, invalid signature, or unsigned | 1 |
| MANIFEST MISSING | manifest absent, unreadable or incomplete | 1 |
| INVALID APK | not a readable APK | 1 |
| HASH MATCH - SIGNATURE NOT CRYPTOGRAPHICALLY VERIFIED | hash and certificate match, but apksigner was not found, so the signature itself was not validated | 2 |

## In the app
Settings -> About -> **PatronHubDevs Release Integrity** shows the installed APK's SHA-256 and the signing certificate's SHA-256,
read from the device at runtime, with copy buttons, release information and verification instructions. The app labels them
"not verified by this app": an app can only report its own hash, so a tampered app could display anything. The hash is of the
installed base APK; it equals the published APK only when that exact file was installed (not from a store re-signing or split install).

## Tests
`python -m pytest tools/release_integrity/tests` uses real `keytool`/`jarsigner` signatures (v1) and a synthetic v2 signing block.
It does not exercise `apksigner`. Skip notes: tests needing the JDK are skipped when `keytool`/`jarsigner` are missing.

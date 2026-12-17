# Noor-A-Zakat 4.0.3 — Play Store + AdMob Release Guide

## 1. Toolchain
- JDK 17, Gradle wrapper 8.13, AGP 8.12.0.
- `compileSdk=36`, `targetSdk=36`; no dependency upgrade was needed for API 36 support.
- Run web checks: `node scripts/validate_web_assets.js` and `node scripts/smoke_test_ui.js`.
- Run Android tests/build on an internet-enabled machine: `./gradlew testDebugUnitTest assembleDebug`.

## 2. AdMob IDs
1. AdMob Console → Apps → add the Android app and copy its actual App ID.
2. Create a Banner ad unit and copy its actual Banner Ad Unit ID.
3. Never use example/test IDs as production values. Debug build uses Google test IDs; release Gradle validation rejects missing/invalid production IDs.

## 3. Create the release keystore on your own machine
Run the `keytool` command in `RELEASE_SETUP_HI.md`. Keep the `.jks` and passwords safe with an offline backup. The app cannot be updated under the same package if the signing key is lost. Do not commit the keystore to Git.

## 4. GitHub Actions secrets
Repository → Settings → Secrets and variables → Actions → New repository secret. Add all seven: `KEYSTORE_BASE64`, `KEYSTORE_PASSWORD`, `KEY_ALIAS`, `KEY_PASSWORD`, `ADMOB_APP_ID`, `ADMOB_BANNER_ID`, `PRIVACY_URL`. Instructions and local build config are in `RELEASE_SETUP_HI.md`.

## 5. Privacy Policy
Replace `[APNA NAAM]` and `[APNA EMAIL]` in `PRIVACY_POLICY.md` with your actual developer/business display name and monitored contact email. Host the finished policy at a publicly accessible HTTPS URL and set that exact URL in `PRIVACY_URL`. Release validation intentionally fails while placeholders remain or URL is missing.

## 6. Build signed AAB
- Push tag `v4.0.3`, or open Actions → **Android CI and Play Store Release** → **Run workflow**.
- The workflow first runs JS validation/smoke tests and Kotlin unit tests/debug APK. Release job then decodes the keystore secret and runs `bundleRelease assembleRelease`.
- Expected files: `Noor-A-Zakat-v4.0.3-release.aab` (upload this to Play Console), `Noor-A-Zakat-v4.0.3-release.apk` (device testing).
- Gradle fails the release build if any production AdMob ID, HTTPS privacy URL, developer contact detail or signing secret is missing.

## 7. Play Console checklist
- Confirm `com.hanafi.noorezakat` package ID and enable Play App Signing.
- Complete Ads declaration, Data Safety, target audience, content rating, public Privacy Policy URL and store listing.
- Test the signed release on physical devices before production rollout.
- Have a qualified Sunni Hanafi Mufti review `FIQH_RULES_REVIEW_HI.md` before presenting the calculator as a religious authority. The app remains a calculation aid, not a fatwa.

# Noor-A-Zakat 4.0.3 — Build / Install Verification Report

## Is source update mein
- Debug APK ka package `com.hanafi.noorezakat.debug` hai; release application ID `com.hanafi.noorezakat` unchanged hai.
- Debug build Google test AdMob IDs use karta hai. Release build real AdMob App ID + Banner ID, HTTPS `PRIVACY_URL`, completed Privacy Policy contacts aur signing credentials ke baghair fail hota hai.
- GitHub Actions verify job WebView validation, JS/UI smoke tests, release-config static checks, Kotlin unit tests aur debug APK build chalata hai.
- Release job signed `Noor-A-Zakat-v4.0.3-release.aab` aur `Noor-A-Zakat-v4.0.3-release.apk` package karta hai.

## Is workspace mein actually verified
- `node scripts/validate_web_assets.js`: PASS.
- `node scripts/smoke_test_ui.js`: PASS — languages, rate refresh, age/Baligh gate, Khata migration, year separation, confirmation and deletion.
- `node scripts/validate_release_config.js`: PASS — SDK/version consistency, release secrets guard, AAB workflow, make-keystore removal.
- Root-level compatibility entry points `node validate_web_assets.js` and `node smoke_test_ui.js`: PASS.
- `bash -n termux_push.sh`: PASS.
- GitHub Actions YAML parsed successfully with the local YAML parser.

## Is workspace mein kya build nahi hua
`bash gradlew --no-daemon testDebugUnitTest assembleDebug` chalaya gaya, lekin Gradle wrapper ko `https://services.gradle.org/distributions/gradle-8.13-bin.zip` se download karte waqt DNS `UnknownHostException` mila. Isliye Kotlin unit tests, Android APK/AAB compile, signing aur device installation yahan verify nahi hue. Build/test success ka claim nahi kiya ja raha.

## Phone par debug test
GitHub Actions verify job green hone ke baad versioned `Noor-A-Zakat-v4.0.3-debug.apk` artifact download karke extract karein aur APK install karein. Artifact ZIP ko direct install na karein.

## Play Store release
`RELEASE_SETUP_HI.md` ke mutabiq local machine par keystore banayein, GitHub ke 7 required secrets configure karein, Privacy Policy placeholders replace/host karein, phir `v4.0.3` tag push karein ya workflow manually run karein. AAB tabhi available hoga jab verify aur release jobs dono successful hon.

# Noor-A-Zakat v4.0.3 — Sirf mobile se GitHub Actions build

## A. Source repo update (Termux)
1. Termux install karein aur existing GitHub repo ka source update karein.
2. `termux_push.sh` helper se ZIP ka source push kar sakte hain; script GitHub personal token ko chat ya source file mein rakhne ke liye nahi kehti.
3. `main`/`master` par push ke baad Actions → **Android CI and Play Store Release** ka verify job HTML checks, UI smoke tests, Kotlin unit tests aur debug APK chalata hai.

## B. Debug APK
Actions run ke Artifacts mein versioned `Noor-A-Zakat-v4.0.3-debug.apk` milega. Yeh `.debug` package ID aur Google test AdMob IDs use karta hai; production app data ko replace nahi karta.

## C. Signed release ki tayyari
- `make-keystore.yml` jaan-boojh kar remove kar diya gaya hai. Keystore GitHub par generate nahi hota.
- Apne PC/laptop ya secure local machine par `RELEASE_SETUP_HI.md` ki `keytool` command se keystore banayein.
- Saat GitHub Secrets (`KEYSTORE_BASE64`, `KEYSTORE_PASSWORD`, `KEY_ALIAS`, `KEY_PASSWORD`, `ADMOB_APP_ID`, `ADMOB_BANNER_ID`, `PRIVACY_URL`) configure karein.
- `PRIVACY_POLICY.md` mein actual developer/business name aur support email replace karke policy ko public HTTPS URL par host karein. Placeholder ya missing secret par release build fail hota hai.

## D. Play Store AAB
1. Actions → **Android CI and Play Store Release** → Run workflow, ya `v4.0.3` tag push karein.
2. Verify job successful hona chahiye; phir signed release job Gradle validation, `bundleRelease` aur `assembleRelease` chalata hai.
3. Artifacts / GitHub Release se `Noor-A-Zakat-v4.0.3-release.aab` download karke Play Console par upload karein. `Noor-A-Zakat-v4.0.3-release.apk` device testing ke liye hai.

**Zaruri:** Android unit tests ya AAB ko green tabhi samjhein jab GitHub Actions run waqai successful ho. Fiqhi assumptions Mufti review ke liye `FIQH_RULES_REVIEW_HI.md` mein documented hain.

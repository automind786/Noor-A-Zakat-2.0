# Noor-A-Zakat 4.0.3

Zakat calculator build. Calendar/Hijri tool aur TTS ("Parcha Suniye") system removed. App open par animated Bismillah intro
1.8 seconds ke liye aata hai. User state encrypted Room database mein persist hoti hai.

GitHub Actions par `main`/`master` push karne se web checks, Kotlin tests aur debug APK run hote hain. Signed Play Store AAB ke liye `v4.0.3` tag push karein ya Actions → Android CI and Play Store Release → Run workflow chalayein. Release job tabhi pass hoga jab documented GitHub Secrets, signing keystore aur Privacy Policy contact details configured hon.


## Play Store release (v4.0.3)
- `compileSdk=36`, `targetSdk=36`, `versionCode=11`, `versionName=4.0.3`.
- Signed outputs ka naam `Noor-A-Zakat-v4.0.3-release.aab` aur `Noor-A-Zakat-v4.0.3-release.apk` hoga.
- Keystore aur credentials ke liye `RELEASE_SETUP_HI.md` follow karein. `make-keystore.yml` hata diya gaya hai; keystore apni machine par banayein.
- Developer name/email, real AdMob IDs aur public HTTPS `PRIVACY_URL` missing hone par release build fail hota hai.
- Fiqhi rules ka source-code snapshot aur Mufti verification checklist `FIQH_RULES_REVIEW_HI.md` mein hai.

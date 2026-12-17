# Noor-A-Zakat v4.0.3 — Local Keystore aur GitHub Secrets (Hinglish)

## 1. Apni machine par keystore banayein

JDK 17 / Android Studio terminal / macOS Terminal / Linux shell / Windows Command Prompt mein project root se chalayein:

```bash
keytool -genkeypair -v \
  -keystore noor-release.jks \
  -alias noor \
  -keyalg RSA \
  -keysize 2048 \
  -validity 10000
```

`keytool` aapse store password, key password aur certificate details puchega. Strong passwords khud banayein. Private key aur passwords kisi ko share na karein; safe offline backup aur second secure backup rakhein. Key kho jane par isi package (`com.hanafi.noorezakat`) ke Play Store updates sign karna mushkil/namumkin ho sakta hai.

**Keystore ko GitHub repository, chat ya public cloud artifact mein commit/upload na karein.** `.gitignore` mein `*.jks` aur `keystore.properties` ignored hain.

## 2. Base64 value banayein

Linux/macOS:

```bash
base64 -w 0 noor-release.jks   # Linux
base64 < noor-release.jks     # macOS (output ko poora copy karein)
```

Windows PowerShell:

```powershell
[Convert]::ToBase64String([IO.File]::ReadAllBytes("noor-release.jks"))
```

Is output ko local secure password manager mein rakhein; terminal history ya public issue mein paste na karein.

## 3. GitHub repository secrets

GitHub repo → **Settings → Secrets and variables → Actions → New repository secret** mein ye seven values add karein:

| Secret name | Value |
|---|---|
| `KEYSTORE_BASE64` | Poora Base64 keystore text |
| `KEYSTORE_PASSWORD` | Keystore ka store password |
| `KEY_ALIAS` | Command mein diya alias, e.g. `noor` |
| `KEY_PASSWORD` | Alias/private-key password |
| `ADMOB_APP_ID` | AdMob ka actual Android App ID (`ca-app-pub-…~…`) |
| `ADMOB_BANNER_ID` | AdMob ka actual Banner Ad Unit ID (`ca-app-pub-…/…`) |
| `PRIVACY_URL` | Public, working HTTPS Privacy Policy URL |

AdMob example strings ya test IDs ko secrets ke roop mein use na karein. Debug build already Google test ad IDs use karta hai. Release build real production IDs validate karta hai.

## 4. Privacy Policy placeholders

`PRIVACY_POLICY.md` mein `[APNA NAAM]` aur `[APNA EMAIL]` ko apne actual developer/business name aur monitored support email se replace karein. Finished policy ko public HTTPS page par host karein; uska exact link `PRIVACY_URL` secret mein set karein. In details ke bina release AAB intentionally fail hoga.

## 5. Local signed release (optional)

Agar apne local computer par build karna ho, project root mein ignored `keystore.properties` file banayein:

```properties
storeFile=noor-release.jks
storePassword=YOUR_STORE_PASSWORD
keyAlias=noor
keyPassword=YOUR_KEY_PASSWORD
```

Gradle properties / environment se `ADMOB_APP_ID`, `ADMOB_BANNER_ID`, `PRIVACY_URL` bhi dein. Phir:

```bash
./gradlew testDebugUnitTest bundleRelease assembleRelease
```

Build successful hone par AAB `app/build/outputs/bundle/release/app-release.aab` mein milega. Release validation placeholders, missing Ads IDs, non-HTTPS privacy URL aur signing file/credentials ko reject karti hai.

## 6. GitHub Actions se release

1. Sab seven repository secrets configure karein.
2. Privacy Policy placeholders replace karke commit karein.
3. `v4.0.3` tag push karein, ya **Actions → Android CI and Play Store Release → Run workflow** chalayein.
4. Verify job mein HTML/UI tests aur Kotlin unit tests pass hone chahiye.
5. Release job signed `Noor-A-Zakat-v4.0.3-release.aab` aur test ke liye APK upload karega. Play Console par AAB upload karein.

Workflow ke andar temporary keystore runner par decode hota hai aur job ke baad runner destroy hota hai. Koi workflow user ke liye keystore generate nahi karta.

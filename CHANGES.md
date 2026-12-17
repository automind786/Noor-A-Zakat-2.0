# Noor-A-Zakat 4.0.3

Fixes
- **Bottom menu (dock) no longer moves while scrolling.** Cause: the top header `<div>` was never closed, so the whole app,
  the dock, the popups and the toast were inside the sticky header. That made the "fixed" dock move with the page. Fixed; a
  build-time check now fails if this ever happens again. The dock also had 6 grid columns for 5 buttons (fixed) and is hidden
  while the keyboard is open.
- **Live rates with location**: tapping "Live rates" asks once for *approximate* location. The country is used to suggest the
  matching currency (confirmation dialog, asked only once per suggestion); if permission is denied, the current currency is used.
  Rates always refresh (parallel requests, no-cache, fallback source, stale-answer handling).
- Removed the unused notification permission; `lang` attribute now uses real language codes.
- Privacy policy updated for the location permission.

Earlier (4.0.1)
- App-start/language crash fixed, real English, "Parcha Suniye" removed, live-rate robustness.

Build / v4.0.3
- Version 4.0.3 (versionCode 11), compileSdk 36, targetSdk 36. AGP 8.12.0 / Gradle 8.13 retained because they already support API 36; library upgrades were not needed for this SDK change.
- Khata migrated once from legacy `kistList` / `khataWajib` to year-wise Hijri payment-history buckets; legacy source fields remain in saved data. Each installment can be deleted only after confirmation.
- Age gate now follows the selected Shar'i Baligh/Nabaligh status consistently in onboarding and calculator inputs; it does not force a minor-age cutoff on its own and does not clear stored khata.
- Live international spot-rate warning added in all 5 UI languages, including local duty/GST/tax/dealer premium exclusion and instruction to enter local rate.
- GitHub Actions now has a signed release AAB/APK job fed by GitHub Secrets. Release validates real AdMob IDs, public HTTPS Privacy URL, developer contact placeholders and signing inputs. Keystore-creation workflow removed.
- Node asset/UI smoke tests extended for age-gate and khata migration/deletion. Kotlin tests added for 12-year-old selected Baligh jewellery and Nabaligh precedence.
- Kotlin/Gradle build status must be checked on a connected runner; do not consider the AAB released until that workflow succeeds.

'use strict';
const fs = require('fs');
const path = require('path');
const root = path.resolve(__dirname, '..');
const read = (name) => fs.readFileSync(path.join(root, name), 'utf8');
const gradle = read('app/build.gradle.kts');
const workflow = read('.github/workflows/build.yml');
const html = read('app/src/main/assets/index.html');
const readme = read('README_HINDI.md');
const policy = read('PRIVACY_POLICY.md');

const requireMatch = (pattern, content, message) => {
  if (!pattern.test(content)) throw new Error(message);
};
requireMatch(/gradleValue\.isNotBlank\(\)[\s\S]*System\.getenv\(name\)/, gradle, 'Non-empty environment secrets must be used when gradle.properties values are blank.');
requireMatch(/compileSdk\s*=\s*36/, gradle, 'compileSdk must be 36.');
requireMatch(/targetSdk\s*=\s*36/, gradle, 'targetSdk must be 36.');
requireMatch(/releaseVersionName\s*=\s*"4\.0\.3"/, gradle, 'Release versionName must be 4.0.3.');
requireMatch(/releaseVersionCode\s*=\s*11/, gradle, 'Release versionCode must be increased to 11.');
requireMatch(/validateReleaseConfig[\s\S]*ADMOB_APP_ID[\s\S]*ADMOB_BANNER_ID[\s\S]*PRIVACY_URL[\s\S]*KEYSTORE_PASSWORD/, gradle,
  'Release Gradle validation must guard AdMob IDs, HTTPS privacy URL and signing credentials.');
requireMatch(/policyText\.contains\(\"\[APNA NAAM\]\"\)[\s\S]*policyText\.contains\(\"\[APNA EMAIL\]\"\)/, gradle,
  'Release Gradle validation must reject unresolved privacy-policy contact placeholders.');
requireMatch(/manifestPlaceholders\["admobAppId"\]\s*=\s*realAppId/, gradle, 'Release must never fall back to Google test App ID.');
requireMatch(/buildConfigField\("String", "ADMOB_BANNER_ID", buildConfigString\(realBannerId\)\)/, gradle,
  'Release must never fall back to Google test Banner ID.');
requireMatch(/KEYSTORE_BASE64:\s*\$\{\{\s*secrets\.KEYSTORE_BASE64\s*\}\}/, workflow, 'Workflow must restore the private keystore from GitHub Secrets.');
for (const secret of ['KEYSTORE_PASSWORD', 'KEY_ALIAS', 'KEY_PASSWORD', 'ADMOB_APP_ID', 'ADMOB_BANNER_ID', 'PRIVACY_URL']) {
  if (!workflow.includes(`secrets.${secret}`)) throw new Error(`Workflow is missing GitHub Secret ${secret}.`);
}
requireMatch(/bundleRelease assembleRelease/, workflow, 'Release workflow must build AAB and APK.');
requireMatch(/Noor-A-Zakat-v\$\{\{\s*steps\.app-version\.outputs\.version\s*\}\}-release\.aab/, workflow,
  'AAB filename must use the single Gradle version.');
requireMatch(/tag=v\$\{VERSION_NAME\}/, workflow, 'Release tag must use the same Gradle version.');
if (fs.existsSync(path.join(root, '.github/workflows/make-keystore.yml'))) throw new Error('make-keystore.yml must be removed.');
requireMatch(/AndroidBridge\.getPrivacyUrl\(\)/, html, 'WebView must receive PRIVACY_URL from the native release configuration.');
requireMatch(/Version<\/span> <span id="appVersion">4\.0\.3<\/span>/, html, 'Static version fallback must match Gradle.');
requireMatch(/Noor-A-Zakat 4\.0\.3/, readme, 'README must document the current release version.');
// These remain unresolved by design until the app owner provides their real details.
if (!policy.includes('[APNA NAAM]') || !policy.includes('[APNA EMAIL]')) throw new Error('Privacy placeholders unexpectedly changed; owner details must be supplied, not invented.');
console.log('Release configuration checks passed: SDK 36, version 4.0.3/code 11, secrets guards, signed AAB workflow and no keystore-generation workflow.');

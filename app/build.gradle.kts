import java.util.Properties
import org.gradle.api.GradleException

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.kapt")
}

// Release values can come from GitHub Actions secrets (environment) or local Gradle properties.
val keystoreProps = Properties().apply {
    val f = rootProject.file("keystore.properties")
    if (f.exists()) f.inputStream().use { load(it) }
}
fun configuredValue(name: String): String {
    val gradleValue = providers.gradleProperty(name).orNull?.trim().orEmpty()
    return if (gradleValue.isNotBlank()) gradleValue else System.getenv(name)?.trim().orEmpty()
}

val releaseVersionName = "4.0.3"
val releaseVersionCode = 11
val testAppId = "ca-app-pub-3940256099942544~3347511713"
val testBannerId = "ca-app-pub-3940256099942544/9214589741"
val realAppId = configuredValue("ADMOB_APP_ID")
val realBannerId = configuredValue("ADMOB_BANNER_ID")
val privacyUrl = configuredValue("PRIVACY_URL")

val keyStorePath = configuredValue("KEYSTORE_FILE").ifBlank { keystoreProps.getProperty("storeFile", "").trim() }
val keyStorePassword = configuredValue("KEYSTORE_PASSWORD").ifBlank { keystoreProps.getProperty("storePassword", "").trim() }
val keyAliasValue = configuredValue("KEY_ALIAS").ifBlank { keystoreProps.getProperty("keyAlias", "").trim() }
val keyPasswordValue = configuredValue("KEY_PASSWORD").ifBlank { keystoreProps.getProperty("keyPassword", "").trim() }

fun buildConfigString(value: String): String = "\"" + value.replace("\\", "\\\\").replace("\"", "\\\"") + "\""

val validateReleaseConfig = tasks.register("validateReleaseConfig") {
    group = "verification"
    description = "Fails a release build when production AdMob, privacy policy or signing values are missing."
    doLast {
        val problems = mutableListOf<String>()
        if (!Regex("^ca-app-pub-[0-9]{16}~[0-9]{10}$").matches(realAppId)) {
            problems += "ADMOB_APP_ID is missing or invalid (expected ca-app-pub-<16 digits>~<10 digits>)."
        }
        if (!Regex("^ca-app-pub-[0-9]{16}/[0-9]{10}$").matches(realBannerId)) {
            problems += "ADMOB_BANNER_ID is missing or invalid (expected ca-app-pub-<16 digits>/<10 digits>)."
        }
        if (!privacyUrl.startsWith("https://") || privacyUrl.length <= 8) {
            problems += "PRIVACY_URL is required and must be a public HTTPS URL."
        }
        if (keyStorePath.isBlank() || !rootProject.file(keyStorePath).isFile) {
            problems += "Release keystore file is missing; create it locally or provide KEYSTORE_FILE."
        }
        if (keyStorePassword.isBlank()) problems += "KEYSTORE_PASSWORD is missing."
        if (keyAliasValue.isBlank()) problems += "KEY_ALIAS is missing."
        if (keyPasswordValue.isBlank()) problems += "KEY_PASSWORD is missing."

        val policyFile = rootProject.file("PRIVACY_POLICY.md")
        val policyText = if (policyFile.isFile) policyFile.readText() else ""
        if (policyText.contains("[APNA NAAM]") || policyText.contains("[APNA EMAIL]")) {
            problems += "PRIVACY_POLICY.md still contains developer name/email placeholders."
        }
        if (!policyFile.isFile) problems += "PRIVACY_POLICY.md is missing."
        if (problems.isNotEmpty()) {
            throw GradleException("Release configuration is incomplete:\n - " + problems.joinToString("\n - "))
        }
    }
}

tasks.matching { it.name == "preReleaseBuild" || it.name == "bundleRelease" || it.name == "assembleRelease" }
    .configureEach { dependsOn(validateReleaseConfig) }

android {
    namespace = "com.hanafi.noorezakat"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.hanafi.noorezakat"
        minSdk = 24
        targetSdk = 36
        versionCode = releaseVersionCode
        versionName = releaseVersionName
    }

    signingConfigs {
        create("release") {
            storeFile = rootProject.file(keyStorePath.ifBlank { "noor-release.jks" })
            storePassword = keyStorePassword
            keyAlias = keyAliasValue
            keyPassword = keyPasswordValue
        }
    }

    buildTypes {
        debug {
            // Separate package and Google test ad IDs for safe local testing.
            applicationIdSuffix = ".debug"
            versionNameSuffix = "-debug"
            manifestPlaceholders["admobAppId"] = testAppId
            buildConfigField("String", "ADMOB_BANNER_ID", buildConfigString(testBannerId))
            buildConfigField("String", "PRIVACY_URL", buildConfigString(""))
        }
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
            manifestPlaceholders["admobAppId"] = realAppId
            buildConfigField("String", "ADMOB_BANNER_ID", buildConfigString(realBannerId))
            buildConfigField("String", "PRIVACY_URL", buildConfigString(privacyUrl))
            signingConfig = signingConfigs.getByName("release")
        }
    }

    buildFeatures {
        buildConfig = true
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions {
        jvmTarget = "17"
    }
}

dependencies {
    implementation("org.jetbrains.kotlin:kotlin-stdlib:1.9.24")
    implementation("androidx.core:core-ktx:1.15.0")
    implementation("androidx.core:core-splashscreen:1.0.1")
    implementation("androidx.appcompat:appcompat:1.7.0")
    implementation("androidx.activity:activity-ktx:1.9.3")
    implementation("com.google.android.material:material:1.12.0")
    implementation("androidx.webkit:webkit:1.12.1")
    implementation("androidx.room:room-runtime:2.6.1")
    implementation("androidx.room:room-ktx:2.6.1")
    kapt("androidx.room:room-compiler:2.6.1")

    // Google AdMob + consent (GDPR/UMP)
    implementation("com.google.android.gms:play-services-ads:23.6.0")
    implementation("com.google.android.ump:user-messaging-platform:3.1.0")

    testImplementation("junit:junit:4.13.2")
    testImplementation("org.json:json:20231013")
}

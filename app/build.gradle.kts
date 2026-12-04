import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
}

val localProps = Properties().apply {
    val file = rootProject.file("local.properties")
    if (file.exists()) {
        file.inputStream().use(::load)
    }
}

fun readConfigSecret(key: String): String {
    val fromEnv = providers.environmentVariable(key).orNull?.trim()
    if (!fromEnv.isNullOrEmpty()) return fromEnv
    return localProps.getProperty(key)?.trim().orEmpty()
}

fun versionCodeFromVersionName(rawVersion: String): Int? {
    val core = rawVersion.trim().removePrefix("v").removePrefix("V").substringBefore("-")
    val parts = core.split(".").mapNotNull { it.toIntOrNull() }
    if (parts.isEmpty()) return null
    val major = parts.getOrElse(0) { 0 }.coerceAtLeast(0)
    val minor = parts.getOrElse(1) { 0 }.coerceIn(0, 99)
    val patch = parts.getOrElse(2) { 0 }.coerceIn(0, 99)
    val code = major * 10_000 + minor * 100 + patch
    return code.takeIf { it > 0 }
}

android {
    namespace = "com.soumit.lavishly"
    compileSdk {
        version = release(37) {
            minorApiLevel = 2
        }
    }

    defaultConfig {
        applicationId = "com.soumit.lavishly"
        minSdk = 26
        targetSdk = 37
        val envVersionName = providers.environmentVariable("APP_VERSION_NAME").orNull
            ?.trim()
            ?.removePrefix("v")
            ?.removePrefix("V")
            ?.takeIf { it.isNotEmpty() }
        val envVersionCode = providers.environmentVariable("APP_VERSION_CODE").orNull
            ?.toIntOrNull()
        versionCode = envVersionCode ?: envVersionName?.let(::versionCodeFromVersionName) ?: 1
        versionName = envVersionName ?: "1.0"

        val telegramApiId = readConfigSecret("TELEGRAM_API_ID").toIntOrNull() ?: 0
        val telegramApiHash = readConfigSecret("TELEGRAM_API_HASH")
            .replace("\\", "\\\\")
            .replace("\"", "\\\"")
        buildConfigField("int", "TELEGRAM_API_ID", telegramApiId.toString())
        buildConfigField("String", "TELEGRAM_API_HASH", "\"$telegramApiHash\"")

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    signingConfigs {
        create("release") {
            val keystorePath = providers.environmentVariable("KEYSTORE_FILE").orNull
            if (!keystorePath.isNullOrBlank()) {
                storeFile = file(keystorePath)
                storePassword = providers.environmentVariable("KEYSTORE_PASSWORD").orNull
                keyAlias = providers.environmentVariable("KEY_ALIAS").orNull
                keyPassword = providers.environmentVariable("KEY_PASSWORD").orNull
            }
        }
    }

    buildTypes {
        release {
            val keystorePath = providers.environmentVariable("KEYSTORE_FILE").orNull
            if (!keystorePath.isNullOrBlank()) {
                signingConfig = signingConfigs.getByName("release")
            }
            optimization {
                enable = true
            }
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    buildFeatures {
        compose = true
        buildConfig = true
    }
}

dependencies {
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.biometric)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.material.icons.extended)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.process)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.backdrop)
    implementation(libs.coil.compose)
    implementation(libs.tdl.coroutines)
    implementation(libs.zxing.core)
    testImplementation(libs.junit)
    testImplementation(libs.kotlinx.coroutines.test)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
    debugImplementation(libs.androidx.compose.ui.tooling)
}
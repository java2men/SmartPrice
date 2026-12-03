import java.util.Calendar
import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.ksp)
    alias(libs.plugins.hilt.android)
}

val localProperties = Properties().apply {
    val file = rootProject.file("local.properties")
    if (file.exists()) {
        file.inputStream().use { load(it) }
    }
}

fun getLocalProp(key: String, defaultValue: String = ""): String {
    return localProperties.getProperty(key)?.trim()?.removeSurrounding("\"") ?: defaultValue
}

ksp {
    arg("room.schemaLocation", "$projectDir/schemas")
}

android {
    namespace = "ru.embtlab.smartprice"
    compileSdk {
        version = release(37) {
            minorApiLevel = 1
        }
    }

    defaultConfig {
        applicationId = "ru.embtlab.smartprice"
        minSdk = 26
        targetSdk = 37
        versionCode = 1
        versionName = "1.0.0"

        val buildYear = Calendar.getInstance().get(Calendar.YEAR).toString()
        buildConfigField("String", "BUILD_YEAR", "\"$buildYear\"")

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    signingConfigs {
        create("release") {
            val keystorePath = getLocalProp("RELEASE_STORE_FILE")
            if (keystorePath.isNotEmpty()) {
                storeFile = file(keystorePath)
                storePassword = getLocalProp("RELEASE_STORE_PASSWORD")
                keyAlias = getLocalProp("RELEASE_KEY_ALIAS")
                keyPassword = getLocalProp("RELEASE_KEY_PASSWORD")
            }
        }
    }

    buildTypes {
        debug {
            // В debug всегда используем безопасный демо-баннер РСЯ
            buildConfigField("String", "YANDEX_BANNER_COMPARE_BLOCK_ID", "\"demo-banner-yandex\"")
        }

        release {
            val releaseSigning = signingConfigs.getByName("release")
            if (releaseSigning.storeFile?.exists() == true) {
                signingConfig = releaseSigning
            }

            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
            optimization {
                enable = true
                packageScope = setOf("androidx.**", "kotlin.**", "kotlinx.**")
            }
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }

    flavorDimensions += "distribution"

    productFlavors {
        create("rustore") {
            dimension = "distribution"
            applicationId = "ru.embtlab.smartprice"
            versionNameSuffix = "-rustore"

            buildConfigField("String", "APPMETRICA_API_KEY", "\"${getLocalProp("RUSTORE_APPMETRICA_API_KEY")}\"")
            buildConfigField("String", "YANDEX_BANNER_COMPARE_BLOCK_ID", "\"${getLocalProp("RUSTORE_YANDEX_BANNER_COMPARE_BLOCK_ID")}\"")
            buildConfigField("Boolean", "ADS_ENABLED", "true")
        }

        create("google") {
            dimension = "distribution"
            applicationId = "ru.embtlab.smartprice.play"
            versionNameSuffix = "-google"

            buildConfigField("String", "APPMETRICA_API_KEY", "\"${getLocalProp("GOOGLE_APPMETRICA_API_KEY")}\"")
            buildConfigField("String", "YANDEX_BANNER_COMPARE_BLOCK_ID", "\"${getLocalProp("GOOGLE_YANDEX_BANNER_COMPARE_BLOCK_ID")}\"")
            buildConfigField("Boolean", "ADS_ENABLED", "true")
        }


        create("free") {
            dimension = "distribution"
            applicationId = "ru.embtlab.smartprice.dev"
            versionNameSuffix = "-dev"

            buildConfigField("String", "APPMETRICA_API_KEY", "\"\"")
            buildConfigField("String", "YANDEX_BANNER_COMPARE_BLOCK_ID", "\"\"")
            buildConfigField("Boolean", "ADS_ENABLED", "false")
        }
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }

    sourceSets {
        getByName("androidTest") {
            assets.directories.add("$projectDir/schemas")
        }
    }
}

dependencies {
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.room.ktx)
    ksp(libs.androidx.room.compiler)
    implementation(libs.androidx.datastore.preferences)
    implementation(libs.hilt.android)
    ksp(libs.hilt.compiler)
    implementation(libs.androidx.hilt.navigation.compose)
    implementation(libs.androidx.navigation.compose)

    // CameraX
    implementation(libs.androidx.camera.core)
    implementation(libs.androidx.camera.camera2)
    implementation(libs.androidx.camera.lifecycle)
    implementation(libs.androidx.camera.view)

    // ML Kit Text Recognition
    implementation(libs.google.mlkit.text.recognition)

    // Accompanist Permissions
    implementation(libs.accompanist.permissions)

    implementation(libs.androidx.core.splashscreen)

    // Зависимости для RuStore
    add("rustoreImplementation", libs.yandex.mobileads)
    add("rustoreImplementation", libs.appmetrica.analytics)

    // Зависимости для Google Play
    add("googleImplementation", libs.yandex.mobileads)
    add("googleImplementation", libs.appmetrica.analytics)

    // Для free рекламные SDK не подключаются

    testImplementation(libs.junit)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
    debugImplementation(libs.androidx.compose.ui.tooling)
}

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "com.delete.stupid"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.delete.stupid"
        minSdk = 26
        targetSdk = 35
        versionCode = 1
        versionName = "1.0.0"
    }

    buildTypes {
        debug {
            // The Android Gradle Plugin signs debug builds automatically.
        }
        release {
            isMinifyEnabled = false
            // Test-only signing so the release artifact can be installed.
            // Replace with a private keystore before public distribution.
            signingConfig = signingConfigs.getByName("debug")
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    lint {
        abortOnError = true
    }
}

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "com.redonecaster.screencroprecorder"
    compileSdk = 35
    defaultConfig {
        applicationId = "com.redonecaster.screencroprecorder"
        minSdk = 23
        targetSdk = 35
        versionCode = 1
        versionName = "0.1.0"
    }
}

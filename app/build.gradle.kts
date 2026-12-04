plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "com.mission5000.upsc"
    compileSdk = 35
    defaultConfig {
        applicationId = "com.mission5000.upsc"
        minSdk = 26
        targetSdk = 35
        versionCode = 1
        versionName = "1.0"
    }
}

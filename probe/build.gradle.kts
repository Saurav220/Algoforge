plugins {
    alias(libs.plugins.android.application)
    id("com.chaquo.python") version "17.2.0"
}
android {
    namespace = "com.algoforge.probe"
    compileSdk = 37
    defaultConfig {
        minSdk = 24
        targetSdk = 37
        ndk { abiFilters += listOf("x86_64","arm64-v8a") }
    }
}
chaquopy { defaultConfig { version = "3.11" } }

// Top-level build file where you can add configuration options common to all sub-projects/modules.
plugins {
    kotlin("android") version("2.0.21") apply false
    id("com.android.application") version("8.10.0") apply false
    id("com.android.library") version("8.10.0") apply false
    id("org.jetbrains.kotlin.kapt") version(Versions.kotlin)
    id("com.google.dagger.hilt.android") version ("2.56.2") apply false
    id("org.jetbrains.kotlin.plugin.serialization") version (Versions.kotlin)
    id("androidx.baselineprofile") version "1.3.4" apply false
    id("com.android.test") version "8.11.0" apply false
    id("org.jetbrains.kotlin.plugin.compose") version(Versions.kotlin) apply false
    // ruler 没发布 plugin marker，id 到模块的映射在 settings.gradle.kts 的 resolutionStrategy 里
    id("com.spotify.ruler") version "2.0.0-beta-3" apply false
}


subprojects {
    repositories {
        google()
        mavenCentral()
        maven("https://jitpack.io")
    }

}

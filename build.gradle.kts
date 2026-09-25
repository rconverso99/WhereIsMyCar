// Top-level build file.
//
// Da AGP 9 il supporto Kotlin è integrato ("built-in Kotlin"): non si applica
// più il plugin org.jetbrains.kotlin.android. Il blocco `buildscript` sotto
// forza la versione di Kotlin Gradle Plugin (KGP) usata dal built-in Kotlin,
// così combacia con la versione del plugin Compose (vedi
// https://developer.android.com/build/releases/agp-9-0-0-release-notes#runtime-dependency-on-kotlin-gradle-plugin).
buildscript {
    dependencies {
        classpath(libs.kotlin.gradle.plugin)
    }
}

plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.kotlin.compose) apply false
    alias(libs.plugins.google.services) apply false
}

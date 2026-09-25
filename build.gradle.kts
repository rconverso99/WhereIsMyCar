// Top-level build file. I plugin sono dichiarati qui con `apply false`
// e applicati nei moduli (vedi app/build.gradle.kts).
plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.kotlin.android) apply false
    alias(libs.plugins.kotlin.compose) apply false
}

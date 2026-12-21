// Top-level build file. Module settings live in app/build.gradle.kts.

buildscript {
    dependencies {
        // AGP 9.5 brings Kotlin 2.2.10 by default. Declaring KGP here makes the build use the
        // version in libs.versions.toml, so it matches the Compose compiler plugin below.
        classpath(libs.kotlin.gradle.plugin)
    }
}

plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.kotlin.compose) apply false
}

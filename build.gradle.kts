// Top-level build file where you can add configuration options common to all sub-projects/modules.
plugins {
    alias(libs.plugins.android.application) apply false
}

buildscript {
    dependencies {
        // Align AGP's built-in Kotlin compiler with the version used by dependencies.
        classpath(libs.kotlin.gradle.plugin)
    }
}

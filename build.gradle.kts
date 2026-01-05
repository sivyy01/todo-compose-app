// build.gradle.kts (корень проекта)

buildscript {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
    dependencies {
        classpath("com.android.tools.build:gradle:8.13.1")
        classpath("org.jetbrains.kotlin:kotlin-gradle-plugin:1.9.10") // <-- обновили
        classpath("com.google.devtools.ksp:com.google.devtools.ksp.gradle.plugin:1.9.0-1.0.13")
        classpath("com.google.dagger:hilt-android-gradle-plugin:2.48") // лучше обновить, 2.48 стабильна
        classpath("com.google.gms:google-services:4.3.15")
    }
}


// больше ничего не нужно, allprojects { repositories { ... } } убирать

buildscript {
    repositories {
        google()
        mavenCentral()
        maven { url = uri("https://dl.objectbox.io/maven") }
    }
    dependencies {
        classpath("com.android.tools.build:gradle:8.4.0")
        classpath("org.jetbrains.kotlin:kotlin-gradle-plugin:1.9.23")
        classpath("io.objectbox:objectbox-gradle-plugin:3.8.0")
    }
}

plugins {
    id("com.android.application") version "8.4.0" apply false
    id("org.jetbrains.kotlin.android") version "1.9.23" apply false
}
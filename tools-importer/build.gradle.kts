// Plain Kotlin JVM module: OpenDua dataset import + cross-check tooling.
// Runs on the developer machine only; nothing here ships in the APK.
plugins {
    alias(libs.plugins.kotlin.jvm)
    alias(libs.plugins.kotlin.serialization)
    application
}

dependencies {
    implementation(libs.kotlinx.serialization.json)
    testImplementation(libs.junit)
}

application {
    mainClass = "com.adhkar.tools.importer.ImporterMainKt"
}

kotlin {
    compilerOptions {
        jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17)
    }
}

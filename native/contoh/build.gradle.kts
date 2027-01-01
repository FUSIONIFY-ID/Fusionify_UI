import org.jetbrains.kotlin.gradle.dsl.JvmTarget

// Isi aplikasi contoh. Dipakai bersama oleh Android sekarang, lalu Windows, Linux, dan iPhone.
plugins {
    alias(libs.plugins.kotlin.multiplatform)
    alias(libs.plugins.android.kmp)
    alias(libs.plugins.compose)
    alias(libs.plugins.compose.compiler)
}

kotlin {
    android {
        namespace = "id.fusionify.contoh"
        compileSdk = libs.versions.compileSdk.get().toInt()
        minSdk = libs.versions.minSdk.get().toInt()
        compilerOptions { jvmTarget = JvmTarget.JVM_17 }
    }
    jvm { compilerOptions { jvmTarget = JvmTarget.JVM_17 } }

    sourceSets {
        commonMain.dependencies { api(project(":fusionify-ui")) }
        jvmTest.dependencies {
            implementation(kotlin("test"))
            implementation(libs.compose.ui.test)
            implementation(compose.desktop.currentOs)
        }
    }
}

tasks.withType<Test>().configureEach {
    systemProperty("java.awt.headless", "true")
    systemProperty("fy.gambar", layout.buildDirectory.dir("gambar").get().asFile.path)
}

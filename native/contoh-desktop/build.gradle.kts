import org.jetbrains.compose.desktop.application.dsl.TargetFormat
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

// Pembungkus Windows dan Linux. Hasilnya membawa Java sendiri, jadi pemakai tidak perlu memasang apa pun.
plugins {
    alias(libs.plugins.kotlin.jvm)
    alias(libs.plugins.compose)
    alias(libs.plugins.compose.compiler)
}

val versiKit = Regex("\"version\": \"([^\"]+)\"").find(rootDir.resolve("../package.json").readText())!!.groupValues[1]

java { sourceCompatibility = JavaVersion.VERSION_17; targetCompatibility = JavaVersion.VERSION_17 }
kotlin { compilerOptions { jvmTarget = JvmTarget.JVM_17 } }

dependencies {
    implementation(project(":contoh"))
    implementation(compose.desktop.currentOs)
}

compose.desktop {
    application {
        mainClass = "id.fusionify.contoh.desktop.UtamaKt"
        buildTypes.release.proguard { isEnabled = false }
        nativeDistributions {
            targetFormats(TargetFormat.Msi, TargetFormat.Deb)
            packageName = "FUSIONIFY UI Contoh"
            packageVersion = versiKit
            description = "Aplikasi contoh FUSIONIFY UI"
            vendor = "PT FUSIONIFY DIGITAL STORE"
            copyright = "PT FUSIONIFY DIGITAL STORE"
            windows {
                iconFile = file("ikon/fusionify.ico"); menu = true; menuGroup = "FUSIONIFY"; shortcut = true; perUserInstall = true; dirChooser = true
                upgradeUuid = "6f0d0c52-6a0e-4c36-9c55-0f1b6f5b2a61" // jangan diganti, supaya versi baru menimpa yang lama
            }
            linux { iconFile = file("ikon/fusionify.png"); packageName = "fusionify-ui-contoh"; debMaintainer = "hello@fusionify.id"; appCategory = "Development"; menuGroup = "Development" }
        }
    }
}

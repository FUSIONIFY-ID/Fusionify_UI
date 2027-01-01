plugins {
    alias(libs.plugins.android.app)
    alias(libs.plugins.compose.compiler)
}

val versiKit = Regex("\"version\": \"([^\"]+)\"").find(rootDir.resolve("../package.json").readText())!!.groupValues[1]

android {
    namespace = "id.fusionify.contoh.android"
    compileSdk = libs.versions.compileSdk.get().toInt()
    defaultConfig {
        applicationId = "id.fusionify.ui.contoh"
        minSdk = libs.versions.minSdk.get().toInt()
        targetSdk = libs.versions.compileSdk.get().toInt()
        versionName = versiKit
        versionCode = versiKit.split(".").map { it.toInt() }.let { (x, y, z) -> x * 10000 + y * 100 + z }
    }
    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"))
            // Aplikasi contoh ini tidak masuk Play Store, jadi cukup kunci debug komputer yang membangunnya.
            // Aplikasi sungguhan WAJIB memakai kunci rilis sendiri yang disimpan di luar repo.
            signingConfig = signingConfigs.getByName("debug")
        }
    }
    compileOptions { sourceCompatibility = JavaVersion.VERSION_17; targetCompatibility = JavaVersion.VERSION_17 }
}

dependencies {
    implementation(project(":contoh"))
    implementation(libs.activity.compose)
}

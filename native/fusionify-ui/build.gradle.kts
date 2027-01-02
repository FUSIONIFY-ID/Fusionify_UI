import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.kotlin.multiplatform)
    alias(libs.plugins.android.kmp)
    alias(libs.plugins.compose)
    alias(libs.plugins.compose.compiler)
}

kotlin {
    android {
        namespace = "id.fusionify.ui"
        compileSdk = libs.versions.compileSdk.get().toInt()
        minSdk = libs.versions.minSdk.get().toInt()
        compilerOptions { jvmTarget = JvmTarget.JVM_17 }
        androidResources { enable = true }
    }
    // Windows dan Linux memakai target ini
    jvm { compilerOptions { jvmTarget = JvmTarget.JVM_17 } }
    // iPhone dan iPad, lalu simulatornya
    iosArm64()
    iosSimulatorArm64()

    sourceSets {
        commonMain.dependencies {
            api(libs.compose.runtime)
            api(libs.compose.foundation)
            api(libs.compose.ui)
            implementation(libs.compose.resources)
        }
        androidMain.dependencies { implementation(libs.activity.compose) } // tombol kembali
        jvmTest.dependencies {
            implementation(kotlin("test"))
            implementation(libs.compose.ui.test)
            implementation(compose.desktop.currentOs)
        }
    }
}

/** Huruf dan maskot diambil langsung dari kit, jadi tidak ada salinan kedua di repo. */
abstract class AmbilAsetKit : DefaultTask() {
    @get:InputDirectory @get:PathSensitive(PathSensitivity.RELATIVE) abstract val huruf: DirectoryProperty
    @get:InputDirectory @get:PathSensitive(PathSensitivity.RELATIVE) abstract val maskot: DirectoryProperty
    @get:OutputDirectory abstract val keluar: DirectoryProperty
    @get:Inject abstract val berkas: FileSystemOperations

    @TaskAction fun jalankan() {
        val nama = { s: String -> s.lowercase().replace('-', '_').replace("_420", "") }
        berkas.sync {
            into(keluar)
            from(huruf) { include("*.ttf"); into("font"); rename { nama(it) } }
            from(maskot) { include("*-420.webp"); into("drawable"); rename { "fy_maskot_" + nama(it) } }
        }
    }
}

val asetKit = tasks.register<AmbilAsetKit>("ambilAsetKit") {
    huruf = layout.projectDirectory.dir("../../tokens/fonts-ttf")
    maskot = layout.projectDirectory.dir("../../mascot")
    keluar = layout.buildDirectory.dir("aset-kit")
}

compose.resources {
    packageOfResClass = "id.fusionify.ui.aset"
    generateResClass = always
    customDirectory(sourceSetName = "commonMain", directoryProvider = asetKit.flatMap { it.keluar })
}

tasks.withType<Test>().configureEach { systemProperty("java.awt.headless", "true") }

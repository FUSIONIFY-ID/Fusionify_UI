pluginManagement {
    repositories { google(); mavenCentral(); gradlePluginPortal() }
}
dependencyResolutionManagement {
    repositories { google(); mavenCentral() }
}
rootProject.name = "fusionify-native"
include(":fusionify-ui", ":contoh", ":contoh-android", ":contoh-desktop")

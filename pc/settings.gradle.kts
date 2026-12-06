pluginManagement {
    repositories { google(); mavenCentral(); gradlePluginPortal() }
}
dependencyResolutionManagement {
    repositories { google(); mavenCentral(); maven("https://maven.pkg.jetbrains.space/public/p/compose/dev") }
}
rootProject.name = "AbsentMotionPC"
include(":physics-core")
project(":physics-core").projectDir = file("../physics-core")

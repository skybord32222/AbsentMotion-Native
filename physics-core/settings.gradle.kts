pluginManagement {
    plugins { id("org.jetbrains.kotlin.jvm") version "2.4.21" }
    repositories {
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories { mavenCentral() }
}

rootProject.name = "AbsentMotionPhysics"

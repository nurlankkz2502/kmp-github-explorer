enableFeaturePreview("TYPESAFE_PROJECT_ACCESSORS")

pluginManagement {
    repositories {
        google()
        gradlePluginPortal()
        mavenCentral()
    }
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.PREFER_PROJECT)
    repositories {
        google()
        mavenCentral()
    }
}

rootProject.name = "kmp-github-explorer"

include(
    ":androidApp",
    ":shared",
    ":core:common",
    ":core:mvi",
    ":core:network",
    ":core:ui",
    ":domain",
    ":data",
    ":feature:search",
    ":feature:details",
    ":feature:favorites",
)

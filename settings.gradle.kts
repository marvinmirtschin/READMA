pluginManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
    }
}

rootProject.name = "MangaReader"
include(":app")
include(":core")
include(":data")
include(":domain")
include(":feature_manga")
include(":feature_reader")
include(":feature_downloads")
include(":feature_settings")
include(":sources")

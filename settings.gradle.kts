pluginManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
        maven { url = uri("https://dl.objectbox.io/maven") } // ← ObjectBox
    }
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
        maven { url = uri("https://dl.objectbox.io/maven") } // ← ObjectBox
    }
}

rootProject.name = "CollectionApp"
include(":app")
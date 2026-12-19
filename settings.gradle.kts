pluginManagement {
    includeBuild("build-logic")
    repositories {
        google {
            content {
                includeGroupByRegex("com\\.android.*")
                includeGroupByRegex("com\\.google.*")
                includeGroupByRegex("androidx.*")
            }
        }
        mavenCentral()
        gradlePluginPortal()
    }
}

plugins {
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
        maven("https://jitpack.io") {
            content {
                includeGroup("cz.adaptech.tesseract4android")
            }
        }
    }
}

rootProject.name = "HomeBookKeeper"

include(":api:auth")
include(":api:books")
include(":api:photos")
include(":app")
include(":common")
include(":composeApp")
include(":core:database")
include(":core:firebase")
include(":core:uikit")
include(":feature:auth")
include(":feature:books")
include(":feature:family")
include(":feature:photos")
include(":feature:scanner")
include(":feature:sync")
include(":ui:messages")

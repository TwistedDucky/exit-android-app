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
    }
}

rootProject.name = "exit"

include(
    ":core:model",
    ":core:designsystem",
    ":core:network",
    ":core:auth",
    ":core:location",
    ":core:maps",
    ":core:push",
    ":core:ride",
    ":core:testing",
    ":passenger:app",
    ":passenger:feature-auth",
    ":passenger:feature-ride",
    ":passenger:feature-history",
    ":passenger:feature-profile",
    ":passenger:feature-tourism",
    ":driver:app",
    ":driver:feature-auth",
    ":driver:feature-home",
    ":driver:feature-ride",
    ":driver:feature-account",
)

pluginManagement {
    // Makes the convention plugins in build-logic/ available to every module.
    includeBuild("build-logic")
}

plugins {
    // Lets Gradle download the JDK 21 toolchain if it isn't installed locally.
    // (Settings plugins can't use the version catalog, so the version lives here.)
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}

dependencyResolutionManagement {
    // Modules may not declare their own repositories: one place for all of them.
    repositoriesMode = RepositoriesMode.FAIL_ON_PROJECT_REPOS
    repositories {
        mavenCentral()
    }
}

rootProject.name = "mini-exchange"

include(
    ":libs:domain",
    ":apps:simulator",
    ":apps:ingestion",
)

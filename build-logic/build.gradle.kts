plugins {
    // Turns src/main/kotlin/*.gradle.kts files into plugins ("precompiled script plugins").
    `kotlin-dsl`
}

dependencies {
    // Putting a Gradle plugin on this classpath lets the convention plugins apply it
    // by id without a version: the version is chosen here, via the catalog.
    implementation(libs.kotlin.gradle.plugin)
    implementation(libs.kotlin.allopen) // provides kotlin("plugin.spring")
    implementation(libs.spring.boot.gradle.plugin)
}

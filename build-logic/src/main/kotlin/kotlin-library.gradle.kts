// Convention for every Kotlin module: plain Kotlin on the JVM, tested with Kotest.
plugins {
    kotlin("jvm")
}

group = "com.stocksim.exchange"
version = "0.0.1-SNAPSHOT"

// The type-safe `libs` accessor isn't generated inside precompiled script plugins,
// so we look the catalog up by name instead.
val libs = the<VersionCatalogsExtension>().named("libs")

kotlin {
    jvmToolchain(21)
}

dependencies {
    testImplementation(libs.findLibrary("kotest-runner-junit5").get())
    testImplementation(libs.findLibrary("kotest-assertions-core").get())
}

tasks.withType<Test>().configureEach {
    // Kotest runs as a JUnit Platform engine.
    useJUnitPlatform()
}

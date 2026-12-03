// Convention for deployable Spring Boot apps. Builds on kotlin-library.
import org.springframework.boot.gradle.plugin.SpringBootPlugin

plugins {
    id("kotlin-library")
    kotlin("plugin.spring") // makes @Component/@Configuration etc. classes open
    id("org.springframework.boot")
}

val libs = the<VersionCatalogsExtension>().named("libs")

kotlin {
    compilerOptions {
        // Treat Spring's @Nullable/@NonNull annotations as real Kotlin nullability.
        freeCompilerArgs.add("-Xjsr305=strict")
    }
}

dependencies {
    // Import the Spring Boot BOM (same version as the Boot plugin) so Spring
    // dependencies can be declared without versions.
    implementation(platform(SpringBootPlugin.BOM_COORDINATES))

    implementation(libs.findLibrary("spring-boot-starter").get())
    implementation(libs.findLibrary("kotlin-reflect").get())
    testImplementation(libs.findLibrary("spring-boot-starter-test").get())
}

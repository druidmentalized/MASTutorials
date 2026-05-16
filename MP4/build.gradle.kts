plugins {
    kotlin("jvm") version "2.3.20"
}

group = "org.project"
version = "unspecified"

repositories {
    mavenCentral()
}

dependencies {
    implementation(libs.bundles.exposed)
    implementation(libs.h2)
    runtimeOnly(libs.slf4j.simple)

    testImplementation(kotlin("test"))
}

kotlin {
    jvmToolchain(25)
}

tasks.test {
    useJUnitPlatform()
}

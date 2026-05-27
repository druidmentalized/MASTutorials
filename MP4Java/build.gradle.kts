plugins {
    id("java")
}

group = "org.project"
version = "unspecified"

repositories {
    mavenCentral()
}

dependencies {
    implementation(libs.hibernate)
    implementation(libs.h2)
    implementation(libs.bundles.slf4j)

    compileOnly(libs.lombok)
    annotationProcessor(libs.lombok)
}

tasks.test {
    useJUnitPlatform()
}

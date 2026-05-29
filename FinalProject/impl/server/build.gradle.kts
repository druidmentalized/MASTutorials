plugins {
    alias(libs.plugins.kotlin.jvm)
    alias(ktorLibs.plugins.ktor)
    alias(libs.plugins.kotlin.serialization)
}

//evaluationDependsOn(":FinalProject:impl:web")

application {
    mainClass = "io.ktor.server.netty.EngineMain"
}

val webProject = project(":FinalProject:impl:web")

val copyWebDistToServerResources by tasks.registering(Copy::class) {
    description = "Copy web distribution to server resources"
    dependsOn(webProject.tasks.named("jsBrowserDistribution"))
    from(webProject.layout.buildDirectory.dir("dist/js/productionExecutable"))
    into(layout.buildDirectory.dir("resources/main/web"))
}

tasks.named("processResources") {
    dependsOn(copyWebDistToServerResources)
}

kotlin {
    jvmToolchain(25)
}

dependencies {
    implementation(ktorLibs.server.config.yaml)
    implementation(ktorLibs.server.contentNegotiation)
    implementation(ktorLibs.server.core)
    implementation(ktorLibs.server.htmlBuilder)
    implementation(ktorLibs.server.htmx)
    implementation(ktorLibs.server.netty)

    implementation(ktorLibs.htmx.html)
    implementation(ktorLibs.serialization.kotlinx.json)

    implementation(libs.bundles.exposed)
    implementation(libs.h2)
    implementation(libs.kotlinx.html)
    implementation(libs.logback.classic)

    testImplementation(kotlin("test"))
    testImplementation(ktorLibs.server.testHost)
}
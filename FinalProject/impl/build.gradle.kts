plugins {
    alias(libs.plugins.kotlin.jvm)
    alias(ktorLibs.plugins.ktor)
    alias(libs.plugins.kotlin.serialization)
}

application {
    mainClass = "io.ktor.server.netty.EngineMain"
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
    implementation(ktorLibs.server.statusPages)

    implementation(ktorLibs.htmx.html)
    implementation(ktorLibs.serialization.kotlinx.json)

    implementation(libs.bundles.exposed)
    implementation(libs.h2)
    implementation(libs.kotlinx.html)
    implementation(libs.logback.classic)

    testImplementation(kotlin("test"))
    testImplementation(ktorLibs.server.testHost)
}

val submissionName = "ProjectImpl_Barmuta_Dmitriy_s29871"
val submissionStaging = layout.buildDirectory.dir("submission-staging")
val submissionTaskDescription = "Makes a zip for MAS submission"

val generateSubmissionConfigs by tasks.registering {
    description = submissionTaskDescription
    val outDir = submissionStaging
    outputs.dir(outDir)

    doLast {
        val dir = outDir.get().asFile.apply {
            deleteRecursively()
            mkdirs()
        }

        dir.resolve("settings.gradle.kts").writeText(
            """
            pluginManagement {
                repositories {
                    mavenCentral()
                    gradlePluginPortal()
                }
            }

            dependencyResolutionManagement {
                repositories {
                    mavenCentral()
                }
            }

            plugins {
                id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
            }

            rootProject.name = "$submissionName"
            """.trimIndent() + "\n"
        )

        dir.resolve("build.gradle.kts").writeText(
            """
            plugins {
                alias(libs.plugins.kotlin.jvm)
                alias(libs.plugins.kotlin.serialization)
                alias(libs.plugins.ktor)
            }

            group = "mas.finalproject"
            version = "1.0.0"

            application {
                mainClass = "io.ktor.server.netty.EngineMain"
            }

            kotlin {
                jvmToolchain(25)
            }

            repositories {
                mavenCentral()
            }

            dependencies {
                implementation(libs.ktor.server.config.yaml)
                implementation(libs.ktor.server.content.negotiation)
                implementation(libs.ktor.server.core)
                implementation(libs.ktor.server.html.builder)
                implementation(libs.ktor.server.htmx)
                implementation(libs.ktor.server.netty)
                implementation(libs.ktor.server.status.pages)

                implementation(libs.ktor.htmx.html)
                implementation(libs.ktor.serialization.kotlinx.json)

                implementation(libs.bundles.exposed)
                implementation(libs.h2)
                implementation(libs.kotlinx.html)
                implementation(libs.logback.classic)

                testImplementation(kotlin("test"))
                testImplementation(libs.ktor.server.test.host)
            }
            """.trimIndent() + "\n"
        )

        dir.resolve("libs.versions.toml").writeText(
            """
            [versions]
            exposed = "1.3.0"
            h2 = "2.4.240"
            kotlin = "2.3.21"
            kotlinx-html = "0.12.0"
            ktor = "3.5.0"
            logback = "1.5.32"

            [libraries]
            # Exposed
            exposed-core = { module = "org.jetbrains.exposed:exposed-core", version.ref = "exposed" }
            exposed-dao = { module = "org.jetbrains.exposed:exposed-dao", version.ref = "exposed" }
            exposed-jdbc = { module = "org.jetbrains.exposed:exposed-jdbc", version.ref = "exposed" }
            exposed-datetime = { module = "org.jetbrains.exposed:exposed-kotlin-datetime", version.ref = "exposed" }

            # Database
            h2 = { module = "com.h2database:h2", version.ref = "h2" }

            # Kotlin
            kotlinx-html = { module = "org.jetbrains.kotlinx:kotlinx-html", version.ref = "kotlinx-html" }

            # Ktor
            ktor-server-config-yaml = { module = "io.ktor:ktor-server-config-yaml", version.ref = "ktor" }
            ktor-server-content-negotiation = { module = "io.ktor:ktor-server-content-negotiation", version.ref = "ktor" }
            ktor-server-core = { module = "io.ktor:ktor-server-core", version.ref = "ktor" }
            ktor-server-html-builder = { module = "io.ktor:ktor-server-html-builder", version.ref = "ktor" }
            ktor-server-htmx = { module = "io.ktor:ktor-server-htmx", version.ref = "ktor" }
            ktor-server-netty = { module = "io.ktor:ktor-server-netty", version.ref = "ktor" }
            ktor-server-status-pages = { module = "io.ktor:ktor-server-status-pages", version.ref = "ktor" }
            ktor-server-test-host = { module = "io.ktor:ktor-server-test-host", version.ref = "ktor" }
            ktor-htmx-html = { module = "io.ktor:ktor-htmx-html", version.ref = "ktor" }
            ktor-serialization-kotlinx-json = { module = "io.ktor:ktor-serialization-kotlinx-json", version.ref = "ktor" }

            # Logging
            logback-classic = { module = "ch.qos.logback:logback-classic", version.ref = "logback" }

            [bundles]
            exposed = ["exposed-core", "exposed-dao", "exposed-jdbc", "exposed-datetime"]

            [plugins]
            kotlin-jvm = { id = "org.jetbrains.kotlin.jvm", version.ref = "kotlin" }
            kotlin-serialization = { id = "org.jetbrains.kotlin.plugin.serialization", version.ref = "kotlin" }
            ktor = { id = "io.ktor.plugin", version.ref = "ktor" }
            """.trimIndent() + "\n"
        )

        dir.resolve("gradle.properties").writeText(
            """
            kotlin.code.style=official

            org.gradle.parallel=true
            org.gradle.daemon=true
            org.gradle.caching=true
            """.trimIndent() + "\n"
        )

        dir.resolve(".gitignore").writeText(
            """
            .gradle/
            build/
            .idea/
            *.iml
            .kotlin/
            data/
            """.trimIndent() + "\n"
        )

        dir.resolve("application.yaml").writeText(
            """
            ktor:
              deployment:
                port: 8080
              application:
                modules:
                  - mas.finalproject.plugins.SerializationKt.configureSerialization
                  - mas.finalproject.plugins.ExposedKt.configureExposed
                  - mas.finalproject.plugins.RoutingKt.configureRouting

            database:
              url: "jdbc:h2:file:./data/h2"
              driver: "org.h2.Driver"
              user: "sa"
              password: ""
            """.trimIndent() + "\n"
        )
    }
}

tasks.register<Zip>("packageSubmission") {
    group = "distribution"
    description = submissionTaskDescription

    dependsOn(generateSubmissionConfigs)

    archiveFileName.set("$submissionName.zip")
    destinationDirectory.set(layout.buildDirectory.dir("submission"))

    into(submissionName) {
        from(generateSubmissionConfigs.map { it.outputs.files.singleFile }) {
            include("settings.gradle.kts", "build.gradle.kts", "gradle.properties", ".gitignore")
        }

        from(layout.projectDirectory.dir("src")) {
            into("src")
            exclude("main/resources/application.yaml")
        }

        from(generateSubmissionConfigs.map { it.outputs.files.singleFile }) {
            include("application.yaml")
            into("src/main/resources")
        }

        from(generateSubmissionConfigs.map { it.outputs.files.singleFile }) {
            include("libs.versions.toml")
            into("gradle")
        }

        from(rootProject.layout.projectDirectory.dir("gradle/wrapper")) {
            into("gradle/wrapper")
        }

        from(rootProject.layout.projectDirectory.file("gradlew")) {
            filePermissions { unix("0755") }
        }

        from(rootProject.layout.projectDirectory.file("gradlew.bat"))
    }
}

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
    versionCatalogs {
        create("ktorLibs").from("io.ktor:ktor-version-catalog:3.5.0")
    }
}

plugins {
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}

rootProject.name = "MAS"

include("MP1")
include("MP1Java")
include("MP2")
include("MP3")
include("MP4")
include("MP4Java")
include("FinalProject:impl:server")
include("FinalProject:impl:web")
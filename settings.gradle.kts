enableFeaturePreview("TYPESAFE_PROJECT_ACCESSORS")

rootProject.name = "compose-calendar"

pluginManagement {
    repositories {
        mavenCentral()
        google()
        gradlePluginPortal()
    }
}

plugins {
    id("org.gradle.toolchains.foojay-resolver-convention") version("1.0.0")
}

dependencyResolutionManagement {
    repositories {
        mavenCentral()
        google()
    }
}

include(
    ":sample:shared",
    ":sample:android",
    ":sample:desktop",
    ":sample:web",
    ":library:base",
    ":library:material3",
    ":detekt-rules-custom",
)

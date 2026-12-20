import org.gradle.api.initialization.resolve.RepositoriesMode

rootProject.name = "Commandant"

pluginManagement {
    includeBuild("build-logic")

    repositories {
        gradlePluginPortal()
        mavenCentral()
        maven("https://maven.whereareiam.me/release")
        maven("https://maven.whereareiam.me/development")
    }
}

// The repositories of Minecraft and NeoForge, which commandant-neoforge compiles against, and ModDevGradle on the build's
// classpath; declared here because the settings' repositories are preferred over a project's.
plugins {
    id("net.neoforged.moddev.repositories") version "2.0.150"
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.PREFER_SETTINGS)

    repositories {
        mavenCentral()
        maven("https://maven.whereareiam.me/release")
        maven("https://maven.whereareiam.me/development")
        maven("https://oss.sonatype.org/content/repositories/snapshots/")
        maven("https://maven.neoforged.net/releases/")
    }
}

include(":commandant-api")
project(":commandant-api").projectDir = file("commandant-api")

include(":commandant-common")
project(":commandant-common").projectDir = file("commandant-common")

include(":commandant")
project(":commandant").projectDir = file("commandant")

// The platforms' sides, each in commandant-platform/ and named as it is published, commandant-<platform>.
include(":commandant-neoforge")
project(":commandant-neoforge").projectDir = file("commandant-platform/platform-neoforge")

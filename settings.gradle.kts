@file:Suppress("UnstableApiUsage")

rootProject.name = "Cube"

pluginManagement {
    val kotlinVersion: String by settings
    val shadowVersion: String by settings

    plugins {
        kotlin("jvm") version kotlinVersion apply false
        id("com.gradleup.shadow") version shadowVersion apply false
        id("cube.dependency-handler-extensions")
    }

    repositories {
        mavenCentral()
        maven("https://repo.opencollab.dev/maven-releases")
        maven("https://repo.opencollab.dev/maven-snapshots")
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    repositories {
        mavenCentral()
        maven("https://repo.opencollab.dev/maven-releases")
        maven("https://repo.opencollab.dev/maven-snapshots")
        mavenLocal()
    }
}


includeBuild("build-logic")
includeAll("modules")

fun includeAll(modulesDir: String) {
    file("${rootProject.projectDir.path}/${modulesDir.replace(":", "/")}/").listFiles()?.forEach { modulePath ->
        if (modulePath.name == ".DS_Store") {
            return@forEach
        }
        include("${modulesDir.replace("/", ":")}:${modulePath.name}")
    }
}
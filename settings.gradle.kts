rootProject.name = "morphe-patches"

pluginManagement {
    repositories {
        gradlePluginPortal()
        google()
        maven { url = uri("https://jitpack.io") }
    }
}

plugins {
    id("software.morphe.patches") version "2.3.1"
}

val extensionsDirectory = rootDir.resolve("extensions")
val payloadBuildFile = rootDir.resolve("config/extension/payload.gradle.kts")

extensionsDirectory.listFiles().orEmpty().filter { it.isDirectory }.sortedBy { it.name }.forEach { module ->
    if (module.resolve("library.gradle.kts").isFile) {
        include(":extensions:${module.name}")
    }
    module.listFiles().orEmpty().filter {
        it.resolve("classes.list").isFile || it.resolve("payload-options.gradle.kts").isFile
    }.sortedBy { it.name }.forEach { group ->
        val path = ":extensions:${module.name}:${group.name}"
        include(path)
        project(path).buildFileName = payloadBuildFile.relativeTo(group).invariantSeparatorsPath
    }
}

pluginManagement {
    repositories {
        maven("https://maven.fabricmc.net/") { name = "Fabric" }
        maven("https://maven.kikugie.dev/releases") { name = "KikuGie Releases" }
        maven("https://maven.kikugie.dev/snapshots") { name = "KikuGie Snapshots" }
        mavenCentral()
        gradlePluginPortal()
    }
}

plugins {
    id("dev.kikugie.stonecutter") version "0.10.1"
    // Applies the right Loom for each Minecraft version (remapping Loom before 26.1, plain Loom after)
    id("dev.kikugie.loom-back-compat") version "0.4.3"
}

// Every Minecraft version node. Each node builds one jar per mod that covers the
// versions listed under mod.mc_releases for that node in stonecutter.properties.toml.
val nodes = listOf("26.3")

stonecutter {
    create(rootProject) {
        versions(nodes)
        vcsVersion = "26.3"
        branch("lib") { inherit() }
        branch("multi-keybinds") { inherit() }
        branch("keybind-profiles") { inherit() }
    }
}

rootProject.name = "keybind-mods"

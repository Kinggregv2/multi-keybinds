// Separate build for Minecraft versions before 1.14, on Ornithe (Fabric Loader + Ornithe's mappings).
// It reuses the version-neutral code of the main build; only the per-version glue lives here.
pluginManagement {
    repositories {
        maven("https://maven.fabricmc.net/") { name = "Fabric" }
        maven("https://maven.ornithemc.net/releases") { name = "Ornithe Releases" }
        maven("https://maven.ornithemc.net/snapshots") { name = "Ornithe Snapshots" }
        maven("https://maven.kikugie.dev/releases") { name = "KikuGie Releases" }
        mavenCentral()
        gradlePluginPortal()
    }
}

plugins {
    id("dev.kikugie.stonecutter") version "0.10.1"
}

val nodes = listOf(
    "1.13.2" to "1.13.2",
    "1.13" to "1.13",
    "1.12.2" to "1.12.2",
    "1.11.2" to "1.11.2",
    "1.10.2" to "1.10.2",
    "1.9.4" to "1.9.4",
    "1.8.9" to "1.8.9",
    "1.7.10" to "1.7.10",
    "1.6.4" to "1.6.4",
    "1.5.2" to "1.5.2",
    "1.4.7" to "1.4.7",
    "1.3.2" to "1.3.2",
)

stonecutter {
    create(rootProject) {
        nodes.forEach { (name, version) -> version(name, version) }
        vcsVersion = "1.12.2"
        branch("lib") { inherit() }
        branch("multi-keybinds") { inherit() }
        branch("keybind-profiles") { inherit() }
    }
}

rootProject.name = "keybind-mods-legacy"

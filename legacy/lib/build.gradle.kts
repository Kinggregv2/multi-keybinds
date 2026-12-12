// The same file is used by legacy/lib, legacy/multi-keybinds and legacy/keybind-profiles (keep them identical).
plugins {
    id("fabric-loom")
    id("ploceus")
}

val branch: String = project.parent!!.name
val mc: String = sc.current.version
val modVersion = rootProject.file("../gradle.properties").readLines()
    .first { it.startsWith("mod_version=") }.substringAfter("=").let { providers.gradleProperty("mod_version").orNull ?: it }

version = "$modVersion+$mc"
group = "dev.keybindmods.$branch"
base.archivesName = branch

val main = rootProject.file("..")

// Version-neutral code is shared with the main build; per-version glue for these old versions lives in
// the `legacy` packages under this directory.
val pkg = "dev/keybindmods/" + mapOf("lib" to "lib", "multi-keybinds" to "multikeybinds", "keybind-profiles" to "keybindprofiles")[branch]
sourceSets.main {
    java {
        srcDir(main.resolve("$branch/src/main/java"))
        include("$pkg/*.java".takeIf { branch == "lib" } ?: "$pkg/core/**", "$pkg/api/**", "$pkg/legacy/**")
    }
    resources {
        srcDir(main.resolve("$branch/src/main/resources"))
        // fabric.mod.json and the mixin config come from this directory instead
        exclude { it.file.startsWith(main.resolve("$branch/src/main/resources")) && !it.path.startsWith("assets") }
    }
}

dependencies {
    minecraft("com.mojang:minecraft:$mc")
    mappings(ploceus.featherMappings(sc.properties["deps.feather"].toString()))
    modImplementation("net.fabricmc:fabric-loader:${sc.properties["deps.fabric_loader"]}")

    if (branch != "lib") {
        val lib = ":lib:$mc"
        implementation(project(path = lib, configuration = "namedElements"))
        include(project(lib))
    }

    if (branch == "keybind-profiles") {
        localRuntime(project(path = ":multi-keybinds:$mc", configuration = "namedElements"))
    }
}

loom {
    runConfigs.all {
        runDir = "../../../run/$mc"
        if (providers.gradleProperty("smoketest").isPresent) {
            vmArg("-Dkeybindmods.smoketest=true")
        }
    }
}

tasks {
    withType<JavaCompile>().configureEach {
        options.release = 8
        options.encoding = "UTF-8"
        options.compilerArgs.add("-Xlint:-options")
    }

    processResources {
        val props = mapOf(
            "version" to modVersion,
            "minecraft" to sc.properties["mod.mc_compat"].toString(),
            "loader" to sc.properties["deps.fabric_loader"].toString(),
            "java" to "8",
            "java_level" to "JAVA_8",
        )
        props.forEach { (key, value) -> inputs.property(key, value) }
        filesMatching(listOf("fabric.mod.json", "*.mixins.json")) { expand(props) }
    }

    // These versions were made for Java 8 (LWJGL 2 does not work well on newer ones)
    withType<net.fabricmc.loom.task.RunGameTask>().configureEach {
        javaLauncher = project.javaToolchains.launcherFor { languageVersion = JavaLanguageVersion.of(8) }
    }

    withType<Jar>().configureEach {
        from(main.resolve("LICENSE"))
    }
}

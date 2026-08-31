plugins {
    id("net.neoforged.moddev") version "2.0.144"
}

// DO NOT set group = ...!
version = "${property("mod.version")}+${sc.current.version}"
base.archivesName = "${property("mod.id") as String}-neoforge"

val requiredJava: JavaVersion = when {
    sc.current.parsed >= "26.1" -> JavaVersion.VERSION_25
    sc.current.parsed >= "1.20.5" -> JavaVersion.VERSION_21
    sc.current.parsed >= "1.18" -> JavaVersion.VERSION_17
    sc.current.parsed >= "1.17" -> JavaVersion.VERSION_16
    else -> JavaVersion.VERSION_1_8
}

repositories {
    /**
     * Restricts dependency search of the given [groups] to the [maven URL][url],
     * improving the setup speed.
     */
    fun strictMaven(url: String, alias: String, vararg groups: String) = exclusiveContent {
        forRepository { maven(url) { name = alias } }
        filter { groups.forEach(::includeGroup) }
    }
    strictMaven("https://www.cursemaven.com", "CurseForge", "curse.maven")
    strictMaven("https://api.modrinth.com/maven", "Modrinth", "maven.modrinth")

    maven("https://maven.isxander.dev/releases") {
        name = "Xander Maven"
    }

    mavenCentral()
}

neoForge {
    version = property("deps.neo_loader") as String

    mods {
        register("deckcraft") {
            sourceSet(sourceSets.main.get())
        }
    }

    runs {
        register("client") {
            gameDirectory = file("../../run/")
            client()
        }

        register("server") {
            gameDirectory = file("../../run/")
            server()
        }
    }
}

dependencies {
    implementation("dev.isxander:yet-another-config-lib:${property("deps.yacl_version")}")

    implementation("com.code-disaster.steamworks4j:steamworks4j:1.10.0")
    implementation("com.code-disaster.steamworks4j:steamworks4j-lwjgl3:1.10.0")
    if (sc.current.parsed < "1.21.9") "additionalRuntimeClasspath"("com.code-disaster.steamworks4j:steamworks4j:1.10.0")
    if (sc.current.parsed < "1.21.9") "additionalRuntimeClasspath"("com.code-disaster.steamworks4j:steamworks4j-lwjgl3:1.10.0")
    jarJar("com.code-disaster.steamworks4j:steamworks4j:1.10.0")
    jarJar("com.code-disaster.steamworks4j:steamworks4j-lwjgl3:1.10.0")
}

java {
    withSourcesJar()
    targetCompatibility = requiredJava
    sourceCompatibility = requiredJava

    toolchain {
        vendor = JvmVendorSpec.ADOPTIUM
        languageVersion = JavaLanguageVersion.of(requiredJava.majorVersion)
    }
}

tasks {
    processResources {
        fun MutableMap<String, String>.register(key: String, property: String) {
            val value: String = sc.properties[property]
            inputs.property(key, value)
            set(key, value)
        }

        val props = buildMap {
            register("mod_id", "mod.id")
            register("mod_name", "mod.name")
            register("mod_version", "mod.version")
            register("minecraft", "mod.mc_compat")
            register("mod_license", "mod.license")
            register("mod_author", "mod.author")
            register("mod_description", "mod.description")
            register("mod_issue_tracker", "mod.issue_tracker")
            register("neoforge_loader_range", "deps.neo_loader")
            register("neoforge_minecraft_version_range", "mod.mc_compat")
            register("yacl_version", "deps.yacl_version")
        }

        filesMatching("META-INF/neoforge.mods.toml") { expand(props) }

        val mixinJava = "JAVA_${requiredJava.majorVersion}"
        filesMatching("*.mixins.json") { expand("java" to mixinJava) }

        exclude("fabric.mod.json", "*.ct", "*.classtweaker")
    }

    named("createMinecraftArtifacts") {
        dependsOn("stonecutterGenerate")
    }

    register<Copy>("buildAndCollect") {
        group = "build"
        description = "Builds mod jars and copies results to `build/libs/{mod version}/`"

        inputs.property("version", project.property("mod.version"))
        from(named<Jar>("sourcesJar").flatMap { it.archiveFile }, named<Jar>("jar").flatMap { it.archiveFile })
        into(rootProject.layout.buildDirectory.file("libs/${project.property("mod.version")}"))
    }
}

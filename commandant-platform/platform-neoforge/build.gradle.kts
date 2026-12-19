plugins {
    id("commandant.java-common")
    // ModDevGradle, on the build's classpath through its settings plugin (settings.gradle.kts)
    id("net.neoforged.moddev")
}

// Compiles against Minecraft and NeoForge, which the mod that uses Commandant runs. The tests run inside NeoForge, without
// starting a game, so that the game's types initialise; the module's classes and the tests form a mod of the tests' own
// (src/test/resources/META-INF/neoforge.mods.toml).
neoForge {
    version = libs.versions.neoforge.get()

    mods {
        create("commandant_test") {
            sourceSet(sourceSets.main.get())
            sourceSet(sourceSets.test.get())
        }
    }

    unitTest {
        enable()
        testedMod = mods["commandant_test"]
    }
}

dependencies {
    // Cloud for NeoForge stays the mod's, as a platform's Cloud does.
    compileOnly(libs.cloud.neoforge)

    // The game loads Cloud for NeoForge as the mod it is, as on a server.
    testImplementation(libs.cloud.neoforge)
    testImplementation(libs.cloud.core)
    testImplementation(libs.junit.jupiter)
    testRuntimeOnly(libs.junit.platform)
}

// It refers to Minecraft's and NeoForge's classes: NeoForge, and Attache's locator, load a jar that names no type of its
// own in the plugin layer, which reads neither the game nor the mods, so this jar names itself a game library, also when
// a mod nests it.
tasks.named<Jar>("jar") {
    manifest {
        attributes("FMLModType" to "GAMELIBRARY")
    }
}

publishing {
    publications {
        create<MavenPublication>("mavenJava") {
            from(components["java"])
            artifactId = "commandant-neoforge"
            pom {
                name.set("commandant-neoforge")
                description.set("Commandant on NeoForge servers")
            }
        }
    }
}

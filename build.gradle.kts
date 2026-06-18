import xyz.jpenilla.resourcefactory.bukkit.BukkitPluginYaml

plugins {
  `java-library`
  id("io.papermc.paperweight.userdev") version "2.0.0-beta.21"
  id("xyz.jpenilla.run-paper") version "3.0.2" // Adds runServer and runMojangMappedServer tasks for testing
  id("xyz.jpenilla.resource-factory-bukkit-convention") version "1.3.1" // Generates plugin.yml based on the Gradle config
}

group = "me.blueninjakitten.tagged"
version = "1.2.0"
description = "Tagged is a plugin that adds togglable tags"

java {
  // Configure the java toolchain. This allows gradle to auto-provision JDK 25 on systems that only have JDK 17 installed for example.
  toolchain.languageVersion = JavaLanguageVersion.of(25)
}

repositories {
  maven("https://repo.papermc.io/repository/maven-public/")
  maven("https://jitpack.io")
}

dependencies {
  paperweight.paperDevBundle("1.21.10-R0.1-SNAPSHOT")
  // paperweight.foliaDevBundle("1.21.10-R0.1-SNAPSHOT")
  // paperweight.devBundle("com.example.paperfork", "1.21.10-R0.1-SNAPSHOT")

  compileOnly("com.github.NEZNAMY:TAB-API:6.0.0")
}

tasks {
  compileJava {
    // Set the release flag. This configures what version bytecode the compiler will emit, as well as what JDK APIs are usable.
    // See https://openjdk.java.net/jeps/247 for more information.
    options.release = 25
  }
  javadoc {
    options.encoding = Charsets.UTF_8.name() // We want UTF-8 for everything
  }
}

// Configure plugin.yml generation
// - name, version, and description are inherited from the Gradle project.
bukkitPluginYaml {
  main = "me.blueninjakitten.tagged.Tagged"
  load = BukkitPluginYaml.PluginLoadOrder.POSTWORLD
  authors.add("BlueNinjaKitten")
  apiVersion = "1.21.10"
  depend.add("TAB")

  commands.register("live") {
    description = "Toggles the Live tag"
  }
  commands.register("roleplay") {
    description = "Toggles the Roleplay tag"
  }
  commands.register("afk") {
    description = "Toggles the AFK tag"
  }
  commands.register("dni") {
    description = "Toggles the DNI tag"
  }
}

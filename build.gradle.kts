plugins {
  kotlin("jvm") version "2.4.0"
  id("io.papermc.paperweight.userdev") version "2.0.0-beta.19"
}

group = "mining"
version = "1.1.0"

repositories {
  mavenCentral()
  maven("https://repo.papermc.io/repository/maven-public/")
}

dependencies {
  paperweight.paperDevBundle("1.21.11-R0.1-SNAPSHOT")
  compileOnly(kotlin("stdlib"))
}

/** Paper runs with Mojang names since 1.20.5, so the jar is shipped without remapping. */
paperweight.reobfArtifactConfiguration = io.papermc.paperweight.userdev.ReobfArtifactConfiguration.MOJANG_PRODUCTION

kotlin { jvmToolchain(21) }

tasks.processResources {
  filesMatching("plugin.yml") { expand("version" to project.version) }
}

tasks.jar { archiveFileName.set("Mining-${project.version}.jar") }

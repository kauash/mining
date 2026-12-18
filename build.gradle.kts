plugins {
  kotlin("jvm") version "2.4.0"
}

group = "mine"
version = "1.0.0"

repositories {
  mavenCentral()
  maven("https://repo.papermc.io/repository/maven-public/")
}

dependencies {
  compileOnly("io.papermc.paper:paper-api:1.21.11-R0.1-SNAPSHOT")
  compileOnly(kotlin("stdlib"))
  compileOnly(files("../debris/build/libs/Debris-1.0.0.jar"))
}

kotlin { jvmToolchain(21) }

tasks.processResources {
  filesMatching("plugin.yml") { expand("version" to project.version) }
}

tasks.jar { archiveFileName.set("Mine-${project.version}.jar") }

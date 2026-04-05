import moe.karla.maven.publishing.MavenPublishingExtension.PublishingType

plugins {
    id("java")
    id("maven-publish")
    id("signing")
    id("moe.karla.maven-publishing")
}

repositories {
    mavenCentral()
    maven("https://repo.codemc.io/repository/maven-public/")

    maven("https://hub.spigotmc.org/nexus/content/repositories/snapshots/")
    maven("https://repo.rosewooddev.io/repository/public/")
    maven("https://jitpack.io/")
}

dependencies {
    compileOnly("org.spigotmc:spigot-api:1.20-R0.1-SNAPSHOT")
    compileOnly("org.jetbrains:annotations:24.0.0")
    compileOnly("com.github.retrooper:packetevents-spigot:2.11.2")
}

setupJava(8)
setupJavadoc()
setupPublishing(
    publishGroup = "top.mrxiaom.packets",
    publishName = "item-modifier",
)

mavenPublishing {
    publishingType = PublishingType.AUTOMATIC
}

plugins {
    id("java")
    id("com.gradleup.shadow") version "9.4.0"
}

group = "fr.maxlego08.zvoteparty"
version = "1.1.0.5"

repositories {
    mavenCentral()
    mavenLocal()

    maven("https://repo.papermc.io/repository/maven-public/")
    maven("https://jitpack.io")
    maven("https://hub.spigotmc.org/nexus/content/repositories/snapshots/")
    // Mojang/AuthLib
    maven("https://libraries.minecraft.net/")
    // PAPI
    maven("https://repo.extendedclip.com/content/repositories/placeholderapi/")
    // GroupeZ (zMenu)
    maven("https://repo.groupez.dev/releases")
}

dependencies {
    compileOnly("io.papermc.paper:paper-api:26.3.build.249-stable")
    // CKSMPCore's jar bundles an older Adventure; naming Paper's own here puts it first on the classpath.
    compileOnly("net.kyori:adventure-api")
    compileOnly("net.kyori:adventure-key")
    compileOnly("net.kyori:adventure-text-serializer-gson")
    compileOnly("net.kyori:adventure-text-serializer-plain")

    // Hard dependency for cross-server sync via CKSMPCore's shared Redis connection.
    // Resolved from mavenLocal: build CKSMPCore first (its Gradle build runs
    // `publishToMavenLocal` automatically) so this artifact exists in ~/.m2.
    compileOnly("com.crescentkingdom:CKSMPCore:1.0.0")

    implementation("redis.clients:jedis:5.1.3")
    implementation("com.github.technicallycoded:FoliaLib:0.4.3")

    compileOnly("com.github.NuVotifier.NuVotifier:nuvotifier-api:2.7.2")
    compileOnly("com.github.NuVotifier.NuVotifier:nuvotifier-bukkit:2.7.2")
    compileOnly("com.mojang:authlib:4.0.43")
    compileOnly("fr.maxlego08.menu:zmenu-api:1.1.0.0")
    compileOnly("me.clip:placeholderapi:2.11.6")
    compileOnly("commons-lang:commons-lang:2.6")

    testImplementation("io.papermc.paper:paper-api:26.3.build.249-stable")
    testImplementation("net.kyori:adventure-api") // before CKSMPCore, see above
    testImplementation("net.kyori:adventure-key")
    testImplementation("net.kyori:adventure-text-serializer-gson")
    testImplementation("net.kyori:adventure-text-serializer-plain")
    testImplementation("com.crescentkingdom:CKSMPCore:1.0.0")
    testImplementation("org.junit.jupiter:junit-jupiter:5.13.4")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher:1.13.4")
}

tasks.test { useJUnitPlatform() }

tasks.compileTestJava { options.encoding = "UTF-8" }

java {
    // Matches CKSMPCore's toolchain (a hard dependency now) so its class files
    // can actually be read at compile time.
    toolchain.languageVersion.set(JavaLanguageVersion.of(25))
}

tasks.compileJava {
    options.encoding = "UTF-8"
}

tasks.processResources {
    filteringCharset = "UTF-8"
    filesMatching("paper-plugin.yml") {
        expand("version" to project.version)
    }
}

tasks.shadowJar {
    archiveClassifier.set("")

    relocate("redis.clients", "fr.maxlego08.zvoteparty.libs.redis.clients")
    relocate("org.apache.commons.pool2", "fr.maxlego08.zvoteparty.libs.org.apache.commons.pool2")
    relocate("org.slf4j", "fr.maxlego08.zvoteparty.libs.org.slf4j")
    relocate("com.google.gson", "fr.maxlego08.zvoteparty.libs.com.google.gson")
    relocate("org.json", "fr.maxlego08.zvoteparty.libs.org.json")
    relocate("com.tcoded.folialib", "fr.maxlego08.zvoteparty.libs.folialib")
}

tasks.jar {
    archiveClassifier.set("plain") // keep the unshaded jar from overwriting the shaded one
    dependsOn(tasks.shadowJar)
}

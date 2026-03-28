plugins {
    java
}

group = "dev.vibeloader.mods"
version = "0.1.0-SNAPSHOT"

val prismLibraries = rootProject.fileTree(rootProject.layout.projectDirectory.dir("PrismLauncher-Windows-MinGW-w64-Portable-10.0.5").dir("libraries")) {
    include("**/*.jar")
}

val prismModsDir = rootProject.layout.projectDirectory.dir(
    "PrismLauncher-Windows-MinGW-w64-Portable-10.0.5/instances/26.1/minecraft/mods"
)

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(25)
    }
    withSourcesJar()
}

dependencies {
    compileOnly(project(":"))
    compileOnly(prismLibraries)
}

tasks.withType<JavaCompile>().configureEach {
    options.encoding = "UTF-8"
    options.release.set(25)
}

tasks.jar {
    archiveBaseName = "test-block-mod"
}

tasks.register<Copy>("installMod") {
    dependsOn(tasks.jar)
    from(tasks.jar)
    into(prismModsDir)
}

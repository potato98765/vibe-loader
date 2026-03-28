plugins {
    application
}

group = "dev.vibeloader"
version = "0.1.0-SNAPSHOT"

val prismRoot = layout.projectDirectory.dir("PrismLauncher-Windows-MinGW-w64-Portable-10.0.5")
val prismLibraries = fileTree(prismRoot.dir("libraries")) {
    include("**/*.jar")
}
val prismLoggingConfig = prismRoot.file("assets/log_configs/client-1.21.2.xml")
val prismInstanceRoot = prismRoot.dir("instances/26.1")
val prismGameDir = prismInstanceRoot.dir("minecraft")
val prismNativesDir = prismInstanceRoot.dir("natives")

dependencies {
    compileOnly(prismLibraries)
}

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(25)
    }
    withSourcesJar()
}

application {
    mainClass = "dev.vibeloader.VibeLoaderLauncher"
}

tasks.withType<JavaCompile>().configureEach {
    options.encoding = "UTF-8"
    options.release.set(25)
}

tasks.named<JavaExec>("run") {
    workingDir = layout.projectDirectory.dir("run").asFile
    doFirst {
        workingDir.mkdirs()
    }
}

tasks.register<JavaExec>("runPrism26_1") {
    group = "application"
    description = "Launches the local PrismLauncher 26.1 instance through Vibe Loader."
    mainClass = "dev.vibeloader.prism.PrismMinecraftLauncher"
    classpath = sourceSets.main.get().runtimeClasspath + prismLibraries
    workingDir = prismGameDir.asFile

    jvmArgs(
        "-Djava.library.path=${prismNativesDir.asFile.absolutePath}",
        "-Djna.tmpdir=${prismNativesDir.asFile.absolutePath}",
        "-Dorg.lwjgl.system.SharedLibraryExtractPath=${prismNativesDir.asFile.absolutePath}",
        "-Dio.netty.native.workdir=${prismNativesDir.asFile.absolutePath}",
        "-Dvibeloader.workspaceRoot=${layout.projectDirectory.asFile.absolutePath}",
        "-Dminecraft.launcher.brand=vibe-loader",
        "-Dminecraft.launcher.version=${project.version}"
    )

    doFirst {
        prismGameDir.asFile.mkdirs()
        prismNativesDir.asFile.mkdirs()
        if (prismLoggingConfig.asFile.exists()) {
            systemProperty("log4j.configurationFile", prismLoggingConfig.asFile.absolutePath)
        }
    }
}

tasks.jar {
    manifest {
        attributes["Main-Class"] = application.mainClass.get()
    }
}

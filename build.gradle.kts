import groovy.json.JsonOutput
import groovy.json.JsonSlurper
import java.io.File
import java.security.MessageDigest
import java.time.Instant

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
val prismMetaRoot = prismRoot.dir("meta")

val vibeLoaderUid = "dev.vibeloader.vibe-loader"
val vibeLoaderName = "Vibe Loader"
val vibeLoaderReleaseTime = Instant.now().toString()
val vibeLoaderLibraryName = "dev.vibeloader:vibe-loader:${project.version}"
val vibeLoaderLibraryDir = prismRoot.dir("libraries/dev/vibeloader/vibe-loader/${project.version}")
val vibeLoaderInstalledJar = vibeLoaderLibraryDir.file("vibe-loader-${project.version}.jar")
val vibeLoaderMetaDir = prismMetaRoot.dir(vibeLoaderUid)
val vibeLoaderVersionFile = vibeLoaderMetaDir.file("${project.version}.json")
val vibeLoaderIndexFile = vibeLoaderMetaDir.file("index.json")
val prismMetaIndexFile = prismMetaRoot.file("index.json")
val prismPackFile = prismInstanceRoot.file("mmc-pack.json")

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

tasks.register("installPrismVibeLoader26_1") {
    group = "application"
    description = "Installs Vibe Loader as a local Prism component for the bundled 26.1 instance."
    dependsOn(tasks.jar)

    doLast {
        val builtJar = tasks.jar.get().archiveFile.get().asFile
        val installedJar = vibeLoaderInstalledJar.asFile
        installedJar.parentFile.mkdirs()
        builtJar.copyTo(installedJar, overwrite = true)

        val versionJson = linkedMapOf<String, Any>(
            "formatVersion" to 1,
            "uid" to vibeLoaderUid,
            "version" to project.version.toString(),
            "name" to vibeLoaderName,
            "releaseTime" to vibeLoaderReleaseTime,
            "type" to "release",
            "order" to 10,
            "mainClass" to "dev.vibeloader.prism.PrismMinecraftLauncher",
            "libraries" to listOf(
                linkedMapOf(
                    "name" to vibeLoaderLibraryName
                )
            ),
            "requires" to listOf(
                linkedMapOf(
                    "uid" to "net.minecraft",
                    "equals" to "26.1"
                )
            )
        )
        writeJson(vibeLoaderVersionFile.asFile, versionJson)

        val packageIndex = linkedMapOf<String, Any>(
            "formatVersion" to 1,
            "uid" to vibeLoaderUid,
            "name" to vibeLoaderName,
            "versions" to listOf(
                linkedMapOf(
                    "version" to project.version.toString(),
                    "recommended" to true,
                    "releaseTime" to vibeLoaderReleaseTime,
                    "type" to "release",
                    "sha256" to sha256(vibeLoaderVersionFile.asFile),
                    "requires" to listOf(
                        linkedMapOf(
                            "uid" to "net.minecraft",
                            "equals" to "26.1"
                        )
                    )
                )
            )
        )
        writeJson(vibeLoaderIndexFile.asFile, packageIndex)

        val prismMetaIndex = readJsonObject(prismMetaIndexFile.asFile)
        val packages = jsonObjectList(prismMetaIndex.getValue("packages"))
        upsertByUid(
            packages,
            linkedMapOf(
                "name" to vibeLoaderName,
                "sha256" to sha256(vibeLoaderIndexFile.asFile),
                "uid" to vibeLoaderUid
            )
        )
        packages.sortBy { it["uid"].toString() }
        writeJson(prismMetaIndexFile.asFile, prismMetaIndex)

        val prismPack = readJsonObject(prismPackFile.asFile)
        val components = jsonObjectList(prismPack.getValue("components"))
        upsertByUid(
            components,
            linkedMapOf(
                "cachedName" to vibeLoaderName,
                "cachedVersion" to project.version.toString(),
                "uid" to vibeLoaderUid,
                "version" to project.version.toString()
            )
        )
        writeJson(prismPackFile.asFile, prismPack)

        println("Installed $vibeLoaderName ${project.version} into Prism instance 26.1.")
        println("Restart Prism if it is already open, then launch the 26.1 instance normally.")
    }
}

tasks.jar {
    manifest {
        attributes["Main-Class"] = application.mainClass.get()
    }
}

fun sha256(file: File): String {
    val digest = MessageDigest.getInstance("SHA-256")
    return digest.digest(file.readBytes()).joinToString(separator = "") { byte -> "%02x".format(byte) }
}

fun writeJson(file: File, value: Any) {
    file.parentFile.mkdirs()
    file.writeText(JsonOutput.prettyPrint(JsonOutput.toJson(value)) + System.lineSeparator())
}

@Suppress("UNCHECKED_CAST")
fun readJsonObject(file: File): MutableMap<String, Any?> {
    return JsonSlurper().parse(file) as MutableMap<String, Any?>
}

@Suppress("UNCHECKED_CAST")
fun jsonObjectList(value: Any?): MutableList<MutableMap<String, Any?>> {
    return value as MutableList<MutableMap<String, Any?>>
}

fun upsertByUid(target: MutableList<MutableMap<String, Any?>>, entry: Map<String, Any>) {
    val existing = target.firstOrNull { it["uid"] == entry["uid"] }
    if (existing != null) {
        existing.clear()
        existing.putAll(entry)
    } else {
        target.add(entry.toMutableMap())
    }
}

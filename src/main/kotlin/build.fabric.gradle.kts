import buildlogic.Utils
import com.github.jengelman.gradle.plugins.shadow.tasks.ShadowJar
import org.gradle.api.publish.PublishingExtension
import org.gradle.api.publish.maven.MavenPublication

plugins {
    id("build.common")
    id("net.fabricmc.fabric-loom")
    id("com.gradleup.shadow")
}

fabricApi {
    configureTests {
        createSourceSet = true
        modId = "${rootProject.name}-tests"
        enableGameTests = true
        enableClientGameTests = true
        eula = true
        clearRunDirectory = true
        username = "Player0"
    }
}

val workingDir = project.projectDir.toPath()
val tmpDir = System.getProperty("java.io.tmpdir")

loom {
    runs {
        getByName("client") {
            runDir = "run/client"
            ideConfigGenerated(false)
            client()
        }
        getByName("server") {
            runDir = "run/server"
            ideConfigGenerated(false)
            server()
        }
        getByName("gameTest") {
            val randomString = List(16) { ('a'..'z').random() }.joinToString("")
            val tmpRunDir = file("${tmpDir}/gt_${randomString}").toPath()
            runDir = workingDir.relativize(tmpRunDir).toString()
        }
        getByName("clientGameTest") {
            val randomString = List(16) { ('a'..'z').random() }.joinToString("")
            val tmpRunDir = file("${tmpDir}/gtc_${randomString}").toPath()
            runDir = workingDir.relativize(tmpRunDir).toString()
        }
        register("testClient") {
            name = "Test Client"
            runDir = "run/testClient"
            ideConfigGenerated(false)
            client()
            source(sourceSets.getByName("gametest"))
        }
        register("testServer") {
            name = "Test Server"
            runDir = "run/testServer"
            ideConfigGenerated(false)
            server()
            source(sourceSets.getByName("gametest"))
        }
    }
    mixin {
        defaultRefmapName = "${rootProject.name}.refmap.json"
    }
}

val archiveName = Utils.getArchiveName(project)
Utils.setupResources(project, rootProject, "fabric.mod.json")

val mavenJar by tasks.registering(Jar::class) {
    group = "build"
    description = "Builds a plain jar for Maven publishing without shaded dependencies or nested jars."
    archiveBaseName.set(Utils.getArchiveName(project))
    archiveClassifier.set("")
    destinationDirectory.set(layout.buildDirectory.dir("maven"))
    from(sourceSets.main.get().output)
    manifest.from(tasks.jar.get().manifest)
    duplicatesStrategy = DuplicatesStrategy.EXCLUDE
}

tasks {
    shadowJar {
        configurations = listOf(project.configurations.shadow.get())
        archiveClassifier.set("shadow")
        exclude("META-INF/jars/**")
        exclude("fabric-installer*")
        exclude("fabric.mod.json")
        exclude("*.mixins.json")
        exclude("*.accesswidener")
    }

    jar {
        archiveClassifier.set("")
        dependsOn(shadowJar)
        from(shadowJar.map { zipTree(it.archiveFile) }) {
            exclude("META-INF/MANIFEST.MF")
        }
        duplicatesStrategy = DuplicatesStrategy.EXCLUDE
    }

    assemble {
        dependsOn(mavenJar)
    }
}

shadow {
    addShadowVariantIntoJavaComponent = false
}

configurations.apiElements {
    outgoing.artifacts.clear()
    outgoing.artifact(mavenJar)
}
configurations.runtimeElements {
    outgoing.artifacts.clear()
    outgoing.artifact(mavenJar)
}

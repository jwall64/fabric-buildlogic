import buildlogic.Utils;

plugins {
    id("java")
}

repositories {

    exclusiveContent {
        if(rootProject.version.toString().endsWith("-SNAPSHOT")) {
            forRepository {
                maven {
                    url = uri("https://maven.jwall64.dev/snapshots")
                    mavenContent {
                        snapshotsOnly()
                    }
                }
            }
        }
        forRepository {
            maven {
                url = uri("https://maven.jwall64.dev/releases")
                mavenContent {
                    releasesOnly()
                }
            }
        }
        filter {
            includeGroup("dev.jwall64")
        }
    }

    mavenCentral()
}

dependencies {

    testImplementation("org.junit.jupiter:junit-jupiter:6.1.3")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(25)
    }
    withSourcesJar()
}

tasks.withType<Jar> {
    archiveBaseName.set(Utils.getArchiveName(project))
}

tasks.named<Test>("test") {
    useJUnitPlatform()
    workingDir("run/test")
    run {
        mkdir("run/test")
    }
}

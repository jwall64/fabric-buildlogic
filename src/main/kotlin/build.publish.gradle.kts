plugins {
    id("build.library")
    id("maven-publish")
}

publishing {
    publications.create<MavenPublication>("maven") {
        artifactId = if(rootProject == project) {
            project.name
        } else {
            rootProject.name + "-" + project.name
        }

        from(components["java"])
    }

    if (project.hasProperty("pubUrl")) {

        var url: String = project.findProperty("pubUrl") as String
        var repo: String? = project.findProperty("pubRepo") as String?

        if(repo == null) {
            url += if((version as String).endsWith("-SNAPSHOT")) {
                "snapshots"
            } else {
                "releases"
            }
        } else {
            url += repo
        }

        repositories.maven(url) {
            name = "pub"
            credentials(PasswordCredentials::class.java)
        }
    }
}

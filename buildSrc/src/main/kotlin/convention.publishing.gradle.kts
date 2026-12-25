import org.gradle.api.publish.PublishingExtension
import org.gradle.api.publish.maven.MavenPublication
import org.gradle.api.publish.maven.tasks.AbstractPublishToMaven
import org.gradle.authentication.http.BasicAuthentication
import org.gradle.plugins.signing.Sign
import org.gradle.plugins.signing.SigningExtension

plugins {
    `maven-publish`
    signing
}

group = "io.github.epicarchitect"
version = Constants.libraryVersion
val artifactBase = "compose-calendar-${project.name}"

val javadocJar = tasks.register<Jar>("javadocJar") {
    group = "build"
    description = "Assembles an empty javadoc jar for Maven publication."
    archiveClassifier.set("javadoc")
}

extensions.configure<PublishingExtension>("publishing") {
    repositories {
        maven {
            name = "sonatype"
            setUrl("https://ossrh-staging-api.central.sonatype.com/service/local/staging/deploy/maven2/")
            credentials {
                username = findProperty("sonatype.username") as String?
                password = findProperty("sonatype.password") as String?
            }
            authentication {
                create<BasicAuthentication>("basic")
            }
        }
    }

    publications.withType<MavenPublication>().configureEach {
        val targetSuffix = when (name) {
            "kotlinMultiplatform" -> ""
            "wasmJs" -> "-wasm-js"
            else -> "-${name.lowercase()}"
        }
        artifactId = artifactBase + targetSuffix
        artifact(javadocJar)
        groupId = "io.github.epicarchitect"
        version = Constants.libraryVersion

        pom {
            name.set(artifactBase)
            url.set("https://github.com/epicarchitect/compose-calendar")

            licenses {
                license {
                    name.set("MIT")
                    url.set("https://opensource.org/licenses/MIT")
                }
            }
            developers {
                developer {
                    id.set("epicarchitect")
                    name.set("Alexander Kolmachikhin")
                    email.set("alexanderkolmachikhin@gmail.com")
                }
            }
            scm {
                url.set("https://github.com/epicarchitect/compose-calendar")
            }
        }
    }
}

extensions.configure<SigningExtension>("signing") {
    useGpgCmd()
    sign(extensions.getByType<PublishingExtension>().publications)
}

tasks.withType<AbstractPublishToMaven>().configureEach {
    dependsOn(tasks.withType<Sign>())
}

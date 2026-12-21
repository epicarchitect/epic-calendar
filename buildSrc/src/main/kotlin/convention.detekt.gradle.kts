import dev.detekt.gradle.Detekt
import dev.detekt.gradle.extensions.FailOnSeverity
import org.gradle.api.artifacts.VersionCatalogsExtension

plugins {
    id("dev.detekt")
}

val libsCatalog = extensions.getByType<VersionCatalogsExtension>().named("libs")

dependencies {
    add("detektPlugins", libsCatalog.findLibrary("detekt-ktlintWrapper").get())
    add("detektPlugins", libsCatalog.findLibrary("detekt-composeRules").get())
    add("detektPlugins", project(":detekt-rules-custom"))
}

tasks.withType<Detekt>().configureEach {
    dependsOn(":detekt-rules-custom:assemble")
    source = source.matching {
        exclude { element ->
            element.file.invariantSeparatorsPath.contains("/build/")
        }
    }
    // detekt анализирует expect/actual из commonMain и androidMain как один модуль.
    // https://github.com/detekt/detekt/issues/9602
    if (name == "detektMainAndroid") {
        source = source.matching {
            exclude { element ->
                element.file.invariantSeparatorsPath.contains("/androidMain/")
            }
        }
    }
    buildUponDefaultConfig.set(true)
    config.setFrom(rootProject.file("config/detekt/detekt.yml"))
    basePath.set(rootProject.projectDir.absolutePath)
    jvmTarget.set("21")
    failOnSeverity.set(FailOnSeverity.Warning)
    parallel.set(true)
}

tasks.named<Detekt>("detekt") {
    source = fileTree(projectDir) {
        include("src/**/*.kt")
    }
}

tasks.matching { it.name == "check" }.configureEach {
    dependsOn(
        tasks.matching { task ->
            task.name == "detektMain" || task.name == "detektMainAndroid"
        },
    )
}

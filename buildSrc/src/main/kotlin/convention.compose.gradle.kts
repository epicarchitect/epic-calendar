import org.gradle.api.artifacts.VersionCatalogsExtension
import org.jetbrains.kotlin.gradle.dsl.KotlinMultiplatformExtension

plugins {
    id("org.jetbrains.kotlin.plugin.compose")
    id("org.jetbrains.compose")
}

afterEvaluate {
    if (plugins.hasPlugin("maven-publish")) return@afterEvaluate

    val catalog = extensions.getByType<VersionCatalogsExtension>().named("libs")
    val composeUiTooling = catalog.findLibrary("jetbrains-composeUiTooling").get()
    val composeUiToolingPreview = catalog.findLibrary("jetbrains-composeUiToolingPreview").get()

    if (plugins.hasPlugin("org.jetbrains.kotlin.multiplatform")) {
        extensions.configure<KotlinMultiplatformExtension> {
            sourceSets.matching { it.name == "commonMain" }.configureEach {
                dependencies {
                    implementation(composeUiToolingPreview)
                }
            }
            sourceSets.matching { it.name == "androidMain" }.configureEach {
                dependencies {
                    implementation(composeUiTooling)
                }
            }
        }
    }

    if (plugins.hasPlugin("com.android.application")) {
        dependencies.add("implementation", composeUiToolingPreview)
        dependencies.add("debugImplementation", composeUiTooling)
    }
}

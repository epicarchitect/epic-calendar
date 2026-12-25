import com.android.build.api.dsl.ApplicationExtension
import com.android.build.api.dsl.KotlinMultiplatformAndroidLibraryTarget
import com.android.build.api.dsl.Lint
import org.gradle.api.plugins.ExtensionAware
import org.jetbrains.kotlin.gradle.dsl.KotlinMultiplatformExtension

fun moduleNamespace() = "io.github.epicarchitect.calendar.compose." + project.name.replace('-', '.')

fun Lint.configureProjectLint() {
    warningsAsErrors = true
    checkDependencies = true
    disable.addAll(listOf("GradleDependency", "NewerVersionAvailable"))
}

pluginManager.withPlugin("com.android.kotlin.multiplatform.library") {
    pluginManager.apply("com.android.lint")

    extensions.configure<KotlinMultiplatformExtension> {
        (this as ExtensionAware).extensions.configure<KotlinMultiplatformAndroidLibraryTarget>("android") {
            namespace = moduleNamespace()
            compileSdk {
                version = release(Constants.androidCompileSdk) {
                    minorApiLevel = Constants.androidCompileSdkMinor
                }
            }
            minSdk = Constants.androidMinSdk
            lint {
                configureProjectLint()
            }
        }
    }

    extensions.configure<Lint>("lint") {
        configureProjectLint()
    }
}

pluginManager.withPlugin("com.android.application") {
    extensions.configure<ApplicationExtension> {
        namespace = moduleNamespace()
        compileSdk {
            version = release(Constants.androidCompileSdk) {
                minorApiLevel = Constants.androidCompileSdkMinor
            }
        }
        defaultConfig {
            applicationId = moduleNamespace()
            minSdk = Constants.androidMinSdk
            targetSdk = Constants.androidCompileSdk
        }
        lint {
            configureProjectLint()
        }
    }
}

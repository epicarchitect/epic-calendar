import com.android.build.api.dsl.ApplicationExtension
import com.android.build.api.dsl.KotlinMultiplatformAndroidLibraryTarget
import org.gradle.api.plugins.ExtensionAware
import org.jetbrains.kotlin.gradle.dsl.KotlinMultiplatformExtension

fun moduleNamespace() = "epicarchitect.calendar." + project.name.replace('-', '.')

pluginManager.withPlugin("com.android.kotlin.multiplatform.library") {
    extensions.configure<KotlinMultiplatformExtension> {
        (this as ExtensionAware).extensions.configure<KotlinMultiplatformAndroidLibraryTarget>("android") {
            namespace = moduleNamespace()
            compileSdk {
                version = release(Constants.androidCompileSdk) {
                    minorApiLevel = Constants.androidCompileSdkMinor
                }
            }
            minSdk = Constants.androidMinSdk
        }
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
    }
}

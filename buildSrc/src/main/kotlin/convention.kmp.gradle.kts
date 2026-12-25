import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.jetbrains.kotlin.gradle.dsl.KotlinMultiplatformExtension

plugins {
    id("com.android.kotlin.multiplatform.library")
    id("org.jetbrains.kotlin.multiplatform")
    id("convention.android-base")
}

extensions.configure<KotlinMultiplatformExtension> {
    jvmToolchain(Constants.jvmToolchainVersion)
    jvm {
        compilerOptions {
            jvmTarget.set(JvmTarget.JVM_11)
        }
    }
    iosArm64()
    iosSimulatorArm64()

    configureWebTargets(this)
}

// Браузерные тесты JS/Wasm требуют локальный Chrome через CHROME_BIN.
tasks.matching { it.name == "jsBrowserTest" || it.name == "wasmJsBrowserTest" }.configureEach {
    enabled = false
}

excludeTestsFromCheck(project, "allTests", "iosSimulatorArm64Test", "jsBrowserTest", "wasmJsBrowserTest")

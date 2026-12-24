@file:OptIn(org.jetbrains.kotlin.gradle.ExperimentalWasmDsl::class)

import org.gradle.api.provider.Provider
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

    js {
        browser()
        binaries.executable()
    }

    wasmJs {
        browser()
        binaries.executable()
    }
}

// Браузерные тесты JS/Wasm требуют локальный Chrome через CHROME_BIN.
tasks.matching { it.name == "jsBrowserTest" || it.name == "wasmJsBrowserTest" }.configureEach {
    enabled = false
}

// В check входят только jvmTest, detekt и lint. Остальные тестовые задачи исключаются
// из зависимостей вместе с их компиляцией и линковкой (disabled-задача их зависимости
// всё равно запускает). iOS-тесты вручную — ./gradlew :module:iosSimulatorArm64Test.
// allTests исключается тоже: его отчёт агрегирует результаты остальных тестовых задач.
gradle.projectsEvaluated {
    tasks.named("check") {
        setDependsOn(
            dependsOn.filterNot { dependency ->
                val name = when (dependency) {
                    is Task -> dependency.name
                    is Provider<*> -> (dependency.orNull as? Task)?.name
                    is String -> dependency
                    else -> null
                }
                name == "allTests" ||
                    name == "iosSimulatorArm64Test" ||
                    name == "jsBrowserTest" ||
                    name == "wasmJsBrowserTest"
            },
        )
    }
}

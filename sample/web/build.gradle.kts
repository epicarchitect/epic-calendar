import org.gradle.api.provider.Provider
import org.jetbrains.kotlin.gradle.ExperimentalWasmDsl

plugins {
    id("org.jetbrains.kotlin.multiplatform")
    id("convention.compose")
    id("convention.detekt")
}

// Веб-тесты не входят в check: их компиляция и синхронизация тоже не запускаются.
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
                    name == "jsBrowserTest" ||
                    name == "wasmJsBrowserTest"
            },
        )
    }
}

@OptIn(ExperimentalWasmDsl::class)
kotlin {
    js {
        browser()
        binaries.executable()
    }

    wasmJs {
        browser()
        binaries.executable()
    }

    sourceSets {
        webMain.dependencies {
            implementation(projects.sample.shared)
            implementation(libs.jetbrains.composeUi)
        }
    }
}

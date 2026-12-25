plugins {
    id("org.jetbrains.kotlin.multiplatform")
    id("convention.compose")
    id("convention.detekt")
}

// Веб-тесты не входят в check: их компиляция и синхронизация тоже не запускаются.
excludeTestsFromCheck(project, "allTests", "jsBrowserTest", "wasmJsBrowserTest")

kotlin {
    configureWebTargets(this)

    sourceSets {
        webMain.dependencies {
            implementation(projects.sample.shared)
            implementation(libs.jetbrains.composeUi)
        }
    }
}

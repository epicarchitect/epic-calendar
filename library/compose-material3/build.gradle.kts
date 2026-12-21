plugins {
    id("convention.kmp")
    id("convention.compose")
    id("convention.publishing")
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            api(projects.library.composeBase)
            api(libs.jetbrains.composeMaterial3)
        }
    }
}

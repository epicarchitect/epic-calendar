plugins {
    id("convention.kmp")
    id("convention.compose")
    id("convention.detekt")
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation(projects.library.composeMaterial3)
            implementation(libs.jetbrains.navigation3)
        }
    }
}

plugins {
    id("convention.kmp")
    id("convention.compose")
    id("convention.publishing")
    id("convention.detekt")
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            api(projects.library.base)
            api(libs.jetbrains.composeMaterial3)
        }
        commonTest.dependencies {
            implementation(kotlin("test"))
        }
    }
}

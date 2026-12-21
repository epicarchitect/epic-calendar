plugins {
    id("convention.kmp")
    id("convention.compose")
    id("convention.publishing")
    id("convention.detekt")
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            api(libs.jetbrains.datetime)
            api(libs.jetbrains.composeUi)
            api(libs.jetbrains.composeFoundation)
        }
        commonTest.dependencies {
            implementation(kotlin("test"))
        }
    }
}

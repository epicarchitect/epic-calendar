plugins {
    id("convention.kmp")
    id("convention.compose")
    id("convention.detekt")
}

kotlin {
    listOf(
        iosArm64(),
        iosSimulatorArm64()
    ).forEach {
        it.binaries.framework {
            baseName = "KMPLib"
            isStatic = true
        }
    }

    sourceSets {
        commonMain.dependencies {
            implementation(projects.library.material3)
            implementation(libs.jetbrains.navigation3)
        }
    }
}

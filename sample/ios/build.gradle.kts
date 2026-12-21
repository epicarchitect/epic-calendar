plugins {
    id("org.jetbrains.kotlin.multiplatform")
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
        iosMain.dependencies {
            implementation(projects.sample.shared)
            implementation(libs.jetbrains.composeUi)
        }
    }
}

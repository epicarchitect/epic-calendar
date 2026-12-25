import org.jetbrains.compose.desktop.application.dsl.TargetFormat

plugins {
    id("org.jetbrains.kotlin.multiplatform")
    id("convention.compose")
    id("convention.detekt")
}

kotlin {
    jvmToolchain(Constants.jvmToolchainVersion)
    jvm()

    sourceSets {
        jvmMain.dependencies {
            implementation(projects.sample.shared)
            implementation(compose.desktop.currentOs)
        }
    }
}

compose {
    desktop {
        application {
            mainClass = "io.github.epicarchitect.calendar.compose.sample.desktop.MainKt"

            nativeDistributions {
                targetFormats(TargetFormat.Dmg, TargetFormat.Msi, TargetFormat.Deb)
                packageName = "SampleApp"
                packageVersion = "1.0.0"
            }
        }
    }
}

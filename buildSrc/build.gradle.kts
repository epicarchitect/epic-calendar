plugins {
    `kotlin-dsl`
}

repositories {
    google()
    mavenCentral()
    gradlePluginPortal()
}

dependencies {
    implementation(libs.android.gradlePlugin)
    implementation(libs.jetbrains.kotlinGradlePlugin)
    implementation(libs.jetbrains.kotlinComposeCompilerGradlePlugin)
    implementation(libs.jetbrains.composeGradlePlugin)
    implementation(libs.detekt.gradlePlugin)
}

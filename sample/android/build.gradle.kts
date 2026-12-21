plugins {
    id("com.android.application")
    id("convention.android-base")
    id("convention.compose")
    id("convention.detekt")
}

android {
    defaultConfig {
        versionCode = 1
        versionName = "1.0"
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "android-proguard-rules.pro"
            )
        }
    }
}

dependencies {
    implementation(projects.sample.shared)
    implementation(libs.android.activityCompose)
}

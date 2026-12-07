plugins {
    id("exit.android.library")
    id("exit.android.compose")
}

android {
    namespace = "com.exitcreations.exit.core.designsystem"

    buildFeatures {
        buildConfig = true
    }
}

dependencies {
    implementation(project(":core:model"))
    implementation(project(":core:network"))
    implementation(libs.androidx.core.ktx)
    implementation(libs.coil.compose)
    implementation(libs.timber)
}

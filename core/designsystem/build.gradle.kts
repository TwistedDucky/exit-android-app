plugins {
    id("exit.android.library")
    id("exit.android.compose")
}

android {
    namespace = "com.exitcreations.exit.core.designsystem"
}

dependencies {
    implementation(project(":core:model"))
    implementation(libs.androidx.core.ktx)
    implementation(libs.coil.compose)
}

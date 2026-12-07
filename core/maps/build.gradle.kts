plugins {
    id("exit.android.library")
    id("exit.android.compose")
    id("exit.android.hilt")
}

android {
    namespace = "com.exitcreations.exit.core.maps"

    defaultConfig {
        consumerProguardFiles("proguard-rules.pro")
    }
}

dependencies {
    implementation(project(":core:model"))
    implementation(project(":core:network"))
    implementation(libs.okhttp)
    implementation(libs.maplibre.android)
    implementation(libs.timber)
}

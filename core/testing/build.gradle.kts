plugins {
    id("exit.android.library")
}

android {
    namespace = "com.exitcreations.exit.core.testing"
}

dependencies {
    implementation(project(":core:model"))
    implementation(project(":core:network"))
    implementation(project(":core:auth"))
    implementation(project(":core:push"))
    implementation(project(":core:ride"))
    implementation(libs.junit)
    implementation(libs.coroutines.test)
    implementation(libs.turbine)
    implementation(libs.okhttp.mockwebserver)
    implementation(libs.kotlinx.serialization.json)
}

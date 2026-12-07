plugins {
    id("exit.android.feature")
}

android {
    namespace = "com.exitcreations.exit.driver.ride"
}

dependencies {
    implementation(project(":core:network"))
    implementation(project(":core:auth"))
    implementation(project(":core:push"))
    implementation(project(":core:ride"))
    implementation(project(":core:maps"))
    implementation(project(":core:designsystem"))
    implementation(project(":core:location"))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)
    implementation(libs.navigation.compose)
    implementation(libs.hilt.nav.compose)
    implementation(libs.lifecycle.runtime.compose)

    testImplementation(project(":core:testing"))
    testImplementation(libs.junit)
    testImplementation(libs.coroutines.test)
    testImplementation(libs.turbine)
}

plugins {
    id("exit.android.feature")
}

android {
    namespace = "com.exitcreations.exit.driver.auth"
}

dependencies {
    implementation(project(":core:network"))
    implementation(project(":core:auth"))
    implementation(project(":core:push"))
    implementation(project(":core:ride"))
    implementation(libs.okhttp)

    testImplementation(project(":core:testing"))
    testImplementation(libs.junit)
    testImplementation(libs.coroutines.test)
    testImplementation(libs.turbine)
}

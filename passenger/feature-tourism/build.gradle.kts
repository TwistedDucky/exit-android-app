plugins {
    id("exit.android.feature")
}

android {
    namespace = "com.exitcreations.exit.passenger.tourism"
}

dependencies {
    implementation(project(":core:network"))
    implementation(project(":core:auth"))
    implementation(project(":core:location"))
    implementation(project(":core:ride"))
    implementation(libs.retrofit)
    implementation(libs.timber)

    testImplementation(project(":core:testing"))
    testImplementation(libs.junit)
    testImplementation(libs.mockk)
    testImplementation(libs.turbine)
    testImplementation(libs.coroutines.test)
}

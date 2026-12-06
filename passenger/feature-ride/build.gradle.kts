plugins {
    id("exit.android.feature")
}

android {
    namespace = "com.exitcreations.exit.passenger.ride"
}

dependencies {
    implementation(project(":core:network"))
    implementation(project(":core:auth"))
    implementation(project(":core:location"))
    implementation(project(":core:maps"))
    implementation(project(":core:push"))
    implementation(project(":core:ride"))

    testImplementation(project(":core:testing"))
    testImplementation(libs.junit)
    testImplementation(libs.coroutines.test)
    testImplementation(libs.turbine)
    testImplementation(libs.mockk)
}

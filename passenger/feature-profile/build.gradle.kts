plugins {
    id("exit.android.feature")
}

android {
    namespace = "com.exitcreations.exit.passenger.profile"
}

dependencies {
    implementation(project(":core:network"))
    implementation(project(":core:auth"))

    testImplementation(project(":core:testing"))
    testImplementation(libs.junit)
    testImplementation(libs.coroutines.test)
    testImplementation(libs.turbine)
}

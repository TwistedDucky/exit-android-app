plugins {
    id("exit.android.feature")
}

android {
    namespace = "com.exitcreations.exit.driver.home"
}

dependencies {
    implementation(project(":core:network"))
    implementation(project(":core:auth"))
    implementation(project(":core:location"))
    implementation(project(":core:ride"))
    implementation(project(":core:push"))

    testImplementation(project(":core:testing"))
    testImplementation(libs.junit)
    testImplementation(libs.coroutines.test)
    testImplementation(libs.turbine)
}

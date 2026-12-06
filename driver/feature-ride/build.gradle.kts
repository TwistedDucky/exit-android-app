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
}

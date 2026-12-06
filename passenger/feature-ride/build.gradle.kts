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
}

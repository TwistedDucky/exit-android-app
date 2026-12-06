plugins {
    id("exit.android.feature")
}

android {
    namespace = "com.exitcreations.exit.passenger.profile"
}

dependencies {
    implementation(project(":core:network"))
    implementation(project(":core:auth"))
}

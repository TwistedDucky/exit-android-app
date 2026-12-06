plugins {
    id("exit.android.feature")
}

android {
    namespace = "com.exitcreations.exit.passenger.auth"
}

dependencies {
    implementation(project(":core:network"))
    implementation(project(":core:auth"))
}

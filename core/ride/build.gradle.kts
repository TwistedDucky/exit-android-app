plugins {
    id("exit.android.library")
    id("exit.android.hilt")
}

android {
    namespace = "com.exitcreations.exit.core.ride"
}

dependencies {
    implementation(project(":core:model"))
    implementation(project(":core:network"))
    implementation(project(":core:auth"))
    implementation(project(":core:push"))
}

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
}

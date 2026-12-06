plugins {
    id("exit.android.feature")
}

android {
    namespace = "com.exitcreations.exit.driver.auth"
}

dependencies {
    implementation(project(":core:network"))
    implementation(project(":core:auth"))
}

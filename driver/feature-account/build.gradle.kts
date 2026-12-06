plugins {
    id("exit.android.feature")
}

android {
    namespace = "com.exitcreations.exit.driver.account"
}

dependencies {
    implementation(project(":core:network"))
    implementation(project(":core:auth"))
    implementation(project(":core:ride"))
}

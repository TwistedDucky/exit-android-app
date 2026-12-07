plugins {
    id("exit.android.library")
    id("exit.android.compose")
    id("exit.android.hilt")
}

android {
    namespace = "com.exitcreations.exit.core.location"
}

dependencies {
    implementation(project(":core:model"))
    implementation(project(":core:designsystem"))
    implementation(libs.play.location)
    implementation(libs.coroutines.play)
    
    testImplementation(project(":core:testing"))
    testImplementation(libs.junit)
    testImplementation(libs.mockk)
    testImplementation(libs.coroutines.test)
    testImplementation(libs.turbine)
}

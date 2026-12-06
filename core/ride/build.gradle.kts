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
    implementation(libs.coroutines.android)
    implementation(libs.datastore.prefs)
    implementation(libs.kotlinx.serialization.json)

    testImplementation(project(":core:testing"))
    testImplementation(libs.junit)
    testImplementation(libs.coroutines.test)
    testImplementation(libs.turbine)
}

plugins {
    id("exit.android.library")
    id("exit.android.hilt")
}

android {
    namespace = "com.exitcreations.exit.core.push"
}

dependencies {
    implementation(project(":core:model"))
    implementation(project(":core:auth"))
    implementation(project(":core:network"))
    implementation(platform(libs.firebase.bom))
    implementation(libs.firebase.messaging)
    implementation(libs.lifecycle.process)
}

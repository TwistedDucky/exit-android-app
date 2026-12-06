plugins {
    id("exit.android.library")
    id("exit.android.hilt")
    id("org.jetbrains.kotlin.plugin.serialization")
}

android {
    namespace = "com.exitcreations.exit.core.auth"
}

dependencies {
    implementation(project(":core:model"))
    implementation(project(":core:network"))
    implementation(libs.datastore.prefs)
    implementation(platform(libs.firebase.bom))
    implementation(libs.firebase.messaging)
}

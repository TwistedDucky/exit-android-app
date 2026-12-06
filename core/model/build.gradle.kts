plugins {
    id("exit.android.library")
    id("org.jetbrains.kotlin.plugin.serialization")
}

android {
    namespace = "com.exitcreations.exit.core.model"

    defaultConfig {
        consumerProguardFiles("proguard-rules.pro")
    }
}

dependencies {
    implementation(libs.kotlinx.serialization.json)
    implementation(libs.coroutines.android)

    testImplementation(libs.junit)
    testImplementation(libs.coroutines.test)
}

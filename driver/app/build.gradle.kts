plugins {
    id("exit.android.application")
    id("exit.android.compose")
    id("exit.android.hilt")
    id("org.jetbrains.kotlin.plugin.serialization")
    id("com.google.gms.google-services")
}

android {
    namespace = "com.exitcreations.exit.driver"

    defaultConfig {
        applicationId = "com.exitcreations.exit.driver"
        versionCode = 1
        versionName = "1.0"
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }

    packaging {
        jniLibs {
            useLegacyPackaging = false
        }
    }
}

dependencies {
    implementation(project(":core:model"))
    implementation(project(":core:designsystem"))
    implementation(project(":core:network"))
    implementation(project(":core:auth"))
    implementation(project(":core:location"))
    implementation(project(":core:maps"))
    implementation(project(":core:push"))
    implementation(project(":core:ride"))
    implementation(libs.maplibre.android)

    implementation(project(":driver:feature-auth"))
    implementation(project(":driver:feature-home"))
    implementation(project(":driver:feature-ride"))
    implementation(project(":driver:feature-account"))

    implementation(platform(libs.firebase.bom))
    implementation(libs.firebase.messaging)

    implementation(libs.kotlinx.serialization.json)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(libs.navigation.compose)
    implementation(libs.hilt.nav.compose)
    implementation(libs.lifecycle.runtime.compose)
    implementation(libs.core.splashscreen)
    implementation(libs.timber)
}

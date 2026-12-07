plugins {
    id("exit.android.application")
    id("exit.android.compose")
    id("exit.android.hilt")
    id("org.jetbrains.kotlin.plugin.serialization")
    id("com.google.gms.google-services")
}

android {
    namespace = "com.exitcreations.exit"

    defaultConfig {
        applicationId = "com.exitcreations.exit"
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

    implementation(project(":passenger:feature-auth"))
    implementation(project(":passenger:feature-ride"))
    implementation(project(":passenger:feature-history"))
    implementation(project(":passenger:feature-profile"))
    implementation(project(":passenger:feature-tourism"))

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

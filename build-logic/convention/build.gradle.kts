plugins {
    `kotlin-dsl`
}

group = "com.exitcreations.exit.buildlogic"

dependencies {
    compileOnly(libs.android.gradlePlugin)
    compileOnly(libs.kotlin.gradlePlugin)
    compileOnly(libs.hilt.gradlePlugin)
    compileOnly(libs.ksp.gradlePlugin)
}

gradlePlugin {
    plugins {
        register("androidApplication") {
            id = "exit.android.application"
            implementationClass = "ExitAndroidApplicationPlugin"
        }
        register("androidLibrary") {
            id = "exit.android.library"
            implementationClass = "ExitAndroidLibraryPlugin"
        }
        register("androidCompose") {
            id = "exit.android.compose"
            implementationClass = "ExitAndroidComposePlugin"
        }
        register("androidHilt") {
            id = "exit.android.hilt"
            implementationClass = "ExitAndroidHiltPlugin"
        }
        register("androidFeature") {
            id = "exit.android.feature"
            implementationClass = "ExitAndroidFeaturePlugin"
        }
    }
}

import com.exitcreations.exit.buildlogic.LocalProps

plugins {
    id("exit.android.library")
    id("exit.android.hilt")
    id("org.jetbrains.kotlin.plugin.serialization")
}

android {
    namespace = "com.exitcreations.exit.core.network"

    buildFeatures {
        buildConfig = true
    }

    defaultConfig {
        consumerProguardFiles("proguard-rules.pro")

        val apiBase = LocalProps.getProperty(rootDir, "exit.api.baseUrl", "EXIT_API_BASE_URL")
        val tourismBase = LocalProps.getProperty(rootDir, "exit.tourism.baseUrl", "EXIT_TOURISM_BASE_URL")
        val mapBase = LocalProps.getProperty(rootDir, "exit.map.baseUrl", "EXIT_MAP_BASE_URL")

        buildConfigField("String", "API_BASE_URL", "\"$apiBase\"")
        buildConfigField("String", "TOURISM_BASE_URL", "\"$tourismBase\"")
        buildConfigField("String", "MAP_TILE_BASE_URL", "\"$mapBase\"")
    }
}

dependencies {
    implementation(project(":core:model"))
    implementation(libs.retrofit)
    implementation(libs.retrofit.kotlinx)
    api(libs.okhttp)
    implementation(libs.okhttp.logging)
    implementation(libs.kotlinx.serialization.json)
    implementation(libs.timber)
    
    testImplementation(project(":core:testing"))
    testImplementation(libs.coroutines.test)
    testImplementation(libs.okhttp.mockwebserver)
    testImplementation("junit:junit:4.13.2")
}

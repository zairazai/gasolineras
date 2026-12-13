plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
}

android {
    namespace = "com.example.gasolineras"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "com.example.gasolineras"
        minSdk = 24
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"

        // La dirección del backend se configura en gradle.properties
        buildConfigField("String", "API_URL", "\"${providers.gradleProperty("apiUrl").get()}\"")
    }

    buildTypes {
        release {
            optimization {
                enable = false
            }
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    buildFeatures {
        compose = true
        buildConfig = true
    }
}

dependencies {
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.material.icons.extended)
    implementation(libs.navigation.compose)   // prácticas 01 y 12
    implementation(libs.retrofit)             // práctica 12
    implementation(libs.retrofit.gson)        // práctica 12
    implementation(libs.coil.compose)         // práctica 09
    implementation(libs.osmdroid.android)     // práctica 14
    testImplementation(libs.junit)
}

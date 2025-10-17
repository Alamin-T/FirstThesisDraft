plugins {
    alias(libs.plugins.android.application)
}

android {
    namespace = "com.example.firstthesisdraft"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.example.firstthesisdraft"
        minSdk = 27
        targetSdk = 35
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}

dependencies {
    implementation(libs.appcompat)
    implementation(libs.material)
    implementation(libs.activity)
    implementation(libs.constraintlayout)
    implementation(libs.firebase.database) // Ensure this is correctly defined in libs.versions.toml
    testImplementation(libs.junit)
    androidTestImplementation(libs.ext.junit)
    androidTestImplementation(libs.espresso.core)

    // Add CardView dependency
    implementation("androidx.cardview:cardview:1.0.0")

    // Explicitly add Firebase dependencies (if not managed via libs.versions.toml)
    implementation("com.google.firebase:firebase-database-ktx:20.3.0") // Kotlin-friendly version
    implementation("com.google.firebase:firebase-analytics-ktx:21.5.0") // Optional, for analytics
}

apply(plugin = "com.google.gms.google-services") // Apply the Google Services plugin
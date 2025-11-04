plugins {
    alias(libs.plugins.android.application)
  alias(libs.plugins.google.gms.google.services)
  //alias(libs.plugins.google.services)
}

android {
    namespace = "com.firstapplication.app"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.firstapplication.app"
        minSdk = 24
        targetSdk = 34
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
        sourceCompatibility = JavaVersion.VERSION_1_8
        targetCompatibility = JavaVersion.VERSION_1_8
    }
  buildFeatures {
    viewBinding = true
  }
}

dependencies {
    implementation(libs.appcompat)
    implementation(libs.material)
    implementation(libs.activity)
    implementation(libs.constraintlayout)
    implementation("com.itextpdf:itextg:5.5.10")
    implementation(libs.firebase.database)
    implementation(libs.firebase.auth)
    implementation ("com.google.firebase:firebase-firestore:25.1.1") // 👈 OVO DODAJ

    testImplementation(libs.junit)
    androidTestImplementation(libs.ext.junit)
    androidTestImplementation(libs.espresso.core)

    implementation("com.github.bumptech.glide:glide:4.13.0")
    implementation("com.github.ismaeldivita:chip-navigation-bar:1.4.0")
}




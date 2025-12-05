plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
}

android {
    namespace = "com.example.josmalavanderiamovil"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.example.josmalavanderiamovil"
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
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    kotlinOptions {
        jvmTarget = "11"
    }
}

dependencies {
    // --- LIBRERÍAS DEL SISTEMA (VERSIONES FIJAS ESTABLES) ---
    // Usamos versiones específicas para evitar el error de la API 36
    implementation("androidx.core:core-ktx:1.13.1")
    implementation("androidx.appcompat:appcompat:1.6.1")
    implementation("com.google.android.material:material:1.11.0")
    implementation("androidx.constraintlayout:constraintlayout:2.1.4")

    // Esta es la clave: Forzamos una versión de Activity que NO pida API 36
    implementation("androidx.activity:activity:1.9.0")
    implementation("androidx.work:work-runtime-ktx:2.9.0")

    // --- TUS LIBRERÍAS DE FUNCIONALIDAD ---

    // Red (Retrofit & Gson)
    implementation("com.squareup.retrofit2:retrofit:2.9.0")
    implementation("com.squareup.retrofit2:converter-gson:2.9.0")

    // Biometría (Huella Digital)
    implementation("androidx.biometric:biometric:1.1.0")


    // Google Sign-In
    implementation("com.google.android.gms:play-services-auth:20.7.0")

    // Testing (Déjalos como estaban o usa estos genéricos)
    testImplementation("junit:junit:4.13.2")
    androidTestImplementation("androidx.test.ext:junit:1.1.5")
    androidTestImplementation("androidx.test.espresso:espresso-core:3.5.1")
}
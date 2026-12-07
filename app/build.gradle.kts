// build.gradle.kts del módulo app: configuración de la app y sus LIBRERÍAS (dependencias).
plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.ksp)
}

android {
    namespace = "mx.edu.utez.detector"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "mx.edu.utez.detector"
        minSdk = 33
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    buildFeatures {
        compose = true   // Activamos Jetpack Compose
    }
}

dependencies {
    // ---------- Jetpack Compose (la interfaz) ----------
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    debugImplementation(libs.androidx.compose.ui.tooling)

    // ---------- MVVM: ViewModel + collectAsStateWithLifecycle ----------
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.lifecycle.viewmodel.compose)

    // ---------- Room (base de datos local) ----------
    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.room.ktx)      // permite usar suspend y Flow en los DAO
    ksp(libs.androidx.room.compiler)            // genera el código del DAO por nosotros

    // ---------- Retrofit (peticiones HTTP al servidor) ----------
    implementation(libs.retrofit)
    implementation(libs.retrofit.gson)          // convierte objetos Kotlin <-> JSON
    implementation(libs.okhttp.logging)         // imprime en Logcat lo que se envía
}

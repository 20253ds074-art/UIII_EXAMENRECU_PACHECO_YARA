// Archivo de Gradle del proyecto completo: solo declara los plugins (no los aplica).
plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.kotlin.compose) apply false
    alias(libs.plugins.ksp) apply false   // KSP = genera el código de Room automáticamente
}

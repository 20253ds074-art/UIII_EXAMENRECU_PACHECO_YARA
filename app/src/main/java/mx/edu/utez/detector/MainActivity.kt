package mx.edu.utez.detector

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.ui.Modifier
import mx.edu.utez.detector.ui.DetectorScreen

/**
 * MainActivity = el punto de entrada de la app (lo primero que se abre).
 * Solo muestra nuestra única pantalla: DetectorScreen.
 */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // setContent = aquí empieza Jetpack Compose
        setContent {
            MaterialTheme {
                // Scaffold nos da el "innerPadding" para no tapar la barra de estado
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    DetectorScreen(modifier = Modifier.padding(innerPadding))
                }
            }
        }
    }
}

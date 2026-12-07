package mx.edu.utez.detector.ui

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.platform.LocalContext
import kotlin.math.sqrt

/**
 * Lee el ACELERÓMETRO (igual que el ShakeDetector del proyecto de Memorias).
 * Cada vez que el sensor cambia, calcula la fuerza y se la manda al ViewModel con onLectura().
 *
 * FÓRMULA (la del pizarrón):   G = √( x² + y² + z² )
 *   x, y, z = aceleración en cada eje, en m/s².
 *   Con el teléfono quieto en la mesa da ≈ 9.8 (la gravedad).
 */
@Composable
fun Acelerometro(onLectura: (Float) -> Unit) {
    val context = LocalContext.current
    // rememberUpdatedState: siempre usamos la versión más nueva de la función
    val lecturaActual by rememberUpdatedState(onLectura)

    // DisposableEffect: se ejecuta al abrir la pantalla y "onDispose" al cerrarla
    DisposableEffect(context) {
        // 1. Pedimos el administrador de sensores y el acelerómetro
        val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
        val acelerometro = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)

        // 2. El "escuchador": Android lo llama cada vez que hay datos nuevos
        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                val x = event.values[0]
                val y = event.values[1]
                val z = event.values[2]

                // G = raíz cuadrada de (x² + y² + z²)
                val fuerzaG = sqrt(x * x + y * y + z * z)
                lecturaActual(fuerzaG)
            }

            // No lo necesitamos, pero la interfaz obliga a escribirlo
            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
        }

        // 3. Registramos el listener (si el dispositivo tiene acelerómetro)
        acelerometro?.let {
            sensorManager.registerListener(listener, it, SensorManager.SENSOR_DELAY_UI)
        }

        // 4. Al salir de la pantalla dejamos de escuchar (ahorra batería)
        onDispose {
            sensorManager.unregisterListener(listener)
        }
    }
}

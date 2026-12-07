package mx.edu.utez.detector.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel

/**
 * La VISTA (la "V" de MVVM): UNA sola pantalla, como en el dibujo del pizarrón.
 *
 *   ┌──────────────────┐
 *   │   Fuerza G       │
 *   │   Sensibilidad   │  ← Slider
 *   │   Conexión       │  ← mensaje del servidor
 *   │   Registros Room │  ← lista
 *   └──────────────────┘
 *
 * Esta pantalla NO tiene lógica: solo muestra lo que dice el ViewModel
 * y le avisa cuando el usuario hace algo.
 */
@Composable
fun DetectorScreen(
    modifier: Modifier = Modifier,
    viewModel: DetectorViewModel = viewModel()   // viewModel() crea o reutiliza el ViewModel
) {
    // collectAsStateWithLifecycle: "observa" el StateFlow. Si cambia → se redibuja la pantalla.
    val fuerza by viewModel.fuerza.collectAsStateWithLifecycle()
    val umbral by viewModel.umbral.collectAsStateWithLifecycle()
    val mensaje by viewModel.mensajeServidor.collectAsStateWithLifecycle()
    val movimientos by viewModel.movimientos.collectAsStateWithLifecycle()

    // Encendemos el sensor; cada lectura se la pasamos al ViewModel
    Acelerometro(onLectura = { viewModel.nuevaLectura(it) })

    // ¿La fuerza actual supera el umbral? → la pintamos de rojo
    val superaUmbral = fuerza > umbral

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Detector de Movimientos", style = MaterialTheme.typography.headlineSmall)
        Spacer(Modifier.height(16.dp))

        // ---------- 1. FUERZA G ----------
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = if (superaUmbral) Color(0xFFFFCDD2) else Color(0xFFE3F2FD)
            )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("Fuerza G")
                Text(
                    text = "%.2f m/s²".format(fuerza),
                    fontSize = 40.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (superaUmbral) Color.Red else Color.Unspecified
                )
                if (superaUmbral) Text("¡Movimiento brusco!", color = Color.Red)
            }
        }

        Spacer(Modifier.height(16.dp))

        // ---------- 2. SENSIBILIDAD (Slider de 0 a 30 m/s²) ----------
        Text("Sensibilidad (umbral): %.1f m/s²".format(umbral))
        Slider(
            value = umbral,
            onValueChange = { viewModel.cambiarUmbral(it) },  // avisamos al ViewModel
            valueRange = 0f..30f
        )
        Text(
            "Tip: en reposo el teléfono marca ≈ 9.8 (la gravedad)",
            style = MaterialTheme.typography.bodySmall
        )

        Spacer(Modifier.height(12.dp))

        // ---------- 3. ESTADO DE LA CONEXIÓN (Retrofit) ----------
        // El texto cambia solo cada vez que el ViewModel actualiza "mensajeServidor".
        // Si es un error (empieza con ❌) lo pintamos de rojo.
        Text(
            text = "Servidor: $mensaje",
            fontWeight = FontWeight.SemiBold,
            color = if (mensaje.contains("❌")) Color.Red else Color.Unspecified
        )

        Spacer(Modifier.height(12.dp))
        HorizontalDivider()

        // ---------- 4. REGISTROS GUARDADOS EN ROOM ----------
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Registros (Room): ${movimientos.size}", fontWeight = FontWeight.Bold)
            OutlinedButton(onClick = { viewModel.borrarHistorial() }) { Text("Borrar") }
        }

        // LazyColumn = lista con scroll (solo dibuja lo que se ve en pantalla)
        LazyColumn(modifier = Modifier.fillMaxWidth()) {
            items(movimientos, key = { it.id }) { mov ->
                Text(
                    text = "${viewModel.formatearFecha(mov.fecha)}  →  %.2f m/s²".format(mov.fuerza),
                    modifier = Modifier.padding(vertical = 6.dp)
                )
                HorizontalDivider()
            }
        }
    }
}

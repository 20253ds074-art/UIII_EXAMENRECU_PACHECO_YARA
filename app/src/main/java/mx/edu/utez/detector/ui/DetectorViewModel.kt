package mx.edu.utez.detector.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import mx.edu.utez.detector.data.local.AppDatabase
import mx.edu.utez.detector.data.local.MovimientoEntity
import mx.edu.utez.detector.data.remote.RetrofitClient
import mx.edu.utez.detector.data.repository.MovimientoRepository
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * VIEWMODEL (la "VM" de MVVM).
 *
 *  MODEL      → Room, Retrofit y el Repositorio (los datos)
 *  VIEW       → DetectorScreen (lo que se ve, Compose)
 *  VIEWMODEL  → ESTA clase: guarda el ESTADO de la pantalla y tiene la LÓGICA.
 *
 * La pantalla solo "observa" los StateFlow de aquí y se redibuja sola cuando cambian.
 * Usamos AndroidViewModel porque necesitamos el "application" para crear la base de datos.
 */
class DetectorViewModel(application: Application) : AndroidViewModel(application) {

    // Creamos el repositorio con el DAO de Room y el ApiService de Retrofit
    private val repository = MovimientoRepository(
        dao = AppDatabase.getInstance(application).movimientoDao(),
        api = RetrofitClient.apiService
    )

    // ---------------- ESTADO DE LA PANTALLA ----------------
    // Patrón: "_variable" privada que SOLO el ViewModel cambia,
    //         "variable" pública de solo lectura que la pantalla observa.

    // Fuerza G actual (m/s²). En reposo ≈ 9.8 por la gravedad de la Tierra.
    private val _fuerza = MutableStateFlow(0f)
    val fuerza: StateFlow<Float> = _fuerza.asStateFlow()

    // Umbral de sensibilidad elegido con el Slider (0 a 30 m/s²)
    private val _umbral = MutableStateFlow(15f)
    val umbral: StateFlow<Float> = _umbral.asStateFlow()

    // Mensaje de ERROR del servidor.
    //   null   → no hay error → la alerta NO se muestra
    //   String → hubo error   → la alerta SÍ aparece con el detalle
    private val _errorServidor = MutableStateFlow<String?>(null)
    val errorServidor: StateFlow<String?> = _errorServidor.asStateFlow()

    // Historial guardado en Room. stateIn convierte el Flow en StateFlow para Compose.
    val movimientos: StateFlow<List<MovimientoEntity>> = repository.movimientos
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Para no mandar 60 peticiones por segundo mientras el teléfono se mueve,
    // esperamos 2 segundos entre cada registro.
    private var ultimoRegistro = 0L
    private val ESPERA_MS = 2000L

    // Cuántas veces hemos intentado mandar al servidor
    private var intentos = 0

    private val formato = SimpleDateFormat("dd/MM/yyyy HH:mm:ss", Locale.getDefault())

    // ---------------- EVENTOS QUE LLEGAN DE LA PANTALLA ----------------

    /** El usuario movió el Slider */
    fun cambiarUmbral(nuevo: Float) {
        _umbral.value = nuevo
    }

    /** El acelerómetro midió una nueva fuerza (se llama muchas veces por segundo) */
    fun nuevaLectura(fuerzaG: Float) {
        _fuerza.value = fuerzaG

        val ahora = System.currentTimeMillis()

        // ¿La fuerza SUPERA el umbral?  y  ¿ya pasaron 2 segundos desde el último?
        if (fuerzaG > _umbral.value && ahora - ultimoRegistro > ESPERA_MS) {
            ultimoRegistro = ahora
            registrarMovimiento(fuerzaG, ahora)
        }
    }

    /** Lanza una CORRUTINA que guarda en Room y manda el POST con Retrofit */
    private fun registrarMovimiento(fuerzaG: Float, fecha: Long) {
        // viewModelScope.launch = corrutina que vive mientras viva el ViewModel.
        // Se ejecuta "en segundo plano" y la pantalla NO se congela.
        viewModelScope.launch {
            // 1) Guardar localmente en Room (esto siempre funciona, no necesita internet)
            repository.guardarLocal(fuerzaG, fecha)

            // 2) Intentar mandar al servidor
            val numero = ++intentos   // contamos cada intento para que el mensaje cambie cada vez
            val error = repository.enviarAlServidor(fuerzaG, formato.format(Date(fecha)))

            // 3) Mensaje DINÁMICO: solo existe si hubo error
            _errorServidor.value = if (error == null) {
                null                              // ✅ salió bien → se oculta la alerta
            } else {
                "Intento #$numero → $error"       // ❌ falló → se muestra con el detalle
            }
        }
    }

    /** Botón "X" de la alerta: el usuario la cierra */
    fun cerrarAlerta() {
        _errorServidor.value = null
    }

    /** Botón "Borrar historial" */
    fun borrarHistorial() {
        viewModelScope.launch { repository.borrarHistorial() }
    }

    /** Convierte la fecha en milisegundos a texto bonito para la lista */
    fun formatearFecha(millis: Long): String = formato.format(Date(millis))
}

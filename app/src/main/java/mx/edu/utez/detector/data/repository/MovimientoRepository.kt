package mx.edu.utez.detector.data.repository

import kotlinx.coroutines.flow.Flow
import mx.edu.utez.detector.data.local.MovimientoDao
import mx.edu.utez.detector.data.local.MovimientoEntity
import mx.edu.utez.detector.data.remote.ApiService
import mx.edu.utez.detector.data.remote.MovimientoRequest
import mx.edu.utez.detector.data.remote.RetrofitClient
import retrofit2.HttpException
import java.io.IOException
import java.net.ConnectException
import java.net.SocketTimeoutException
import java.net.UnknownHostException

/**
 * REPOSITORIO = el "intermediario" entre el ViewModel y los datos.
 * El ViewModel no sabe si los datos vienen de Room o de Internet; solo le pide cosas al repositorio.
 *
 *   ViewModel  →  Repositorio  →  Room (local)
 *                              →  Retrofit (servidor)
 */
class MovimientoRepository(
    private val dao: MovimientoDao,
    private val api: ApiService
) {

    // Lista de registros guardados (se actualiza sola gracias a Flow)
    val movimientos: Flow<List<MovimientoEntity>> = dao.obtenerTodos()

    // ---------------- ROOM (local) ----------------
    suspend fun guardarLocal(fuerza: Float, fecha: Long) {
        dao.insertar(MovimientoEntity(fuerza = fuerza, fecha = fecha))
    }

    suspend fun borrarHistorial() = dao.borrarTodos()

    // ---------------- RETROFIT (servidor) + MANEJO DE ERRORES ----------------
    /**
     * Manda el POST y regresa:
     *   - null   → si TODO salió bien (no hay error, no hay nada que mostrar)
     *   - String → si hubo un ERROR, con el detalle para mostrar la alerta en pantalla.
     *
     * "String?" (con el signo ?) significa que puede ser texto O null.
     * El mensaje es DINÁMICO: incluye la fuerza, la hora y el MOTIVO real del error (e.message).
     * try/catch evita que la app se cierre (crash) si no hay servidor.
     */
    suspend fun enviarAlServidor(fuerza: Float, fechaTexto: String): String? {
        // Datos que se repiten en todos los mensajes (con "%.2f" mostramos 2 decimales)
        val datos = "Fuerza %.2f m/s² · $fechaTexto".format(fuerza)
        val url = RetrofitClient.BASE_URL + "api"

        return try {
            val respuesta = api.enviarMovimiento(MovimientoRequest(fuerza, fechaTexto))

            if (respuesta.isSuccessful) {
                null   // ✅ Sin error → no regresamos mensaje, la alerta NO aparece
            } else {
                // El servidor SÍ respondió pero con error (404, 500...)
                "⚠️ El servidor respondió con error ${respuesta.code()} (${respuesta.message()})\n$datos"
            }
        } catch (e: SocketTimeoutException) {
            // El servidor tardó demasiado en contestar (más de 5 s)
            "❌ No se pudo conectar al servidor: tiempo de espera agotado\n$url\n$datos"
        } catch (e: ConnectException) {
            // No hay nada escuchando en esa dirección/puerto (es lo que pasa en el examen).
            // e.message trae el motivo real, ej: "Failed to connect to localhost/127.0.0.1:8080"
            "❌ No se pudo conectar al servidor: ${e.message}\n$datos"
        } catch (e: UnknownHostException) {
            // No existe esa dirección o no hay internet
            "❌ No se pudo conectar al servidor: dirección desconocida (${e.message})\n$datos"
        } catch (e: IOException) {
            // Cualquier otro problema de red
            "❌ No se pudo conectar al servidor: ${e.javaClass.simpleName} - ${e.message}\n$datos"
        } catch (e: HttpException) {
            // Error del protocolo HTTP
            "⚠️ Error HTTP ${e.code()}\n$datos"
        } catch (e: Exception) {
            // Cualquier otro error inesperado
            "⚠️ Error: ${e.message}\n$datos"
        }
    }
}

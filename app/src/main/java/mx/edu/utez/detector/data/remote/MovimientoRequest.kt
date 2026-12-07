package mx.edu.utez.detector.data.remote

/**
 * DTO (Data Transfer Object) = el "paquete" que mandamos al servidor.
 *
 * Gson lo convierte AUTOMÁTICAMENTE a JSON, así:
 *   { "fuerza": 15.3, "fecha": "31/12/2026 14:00:00" }
 */
data class MovimientoRequest(
    val fuerza: Float,
    val fecha: String
)

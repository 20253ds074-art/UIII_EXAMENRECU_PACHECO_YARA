package mx.edu.utez.detector.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

/**
 * DAO = Data Access Object.
 * Aquí escribimos las OPERACIONES que se pueden hacer en la tabla (insertar, consultar, borrar).
 * Room escribe el código real por nosotros (gracias a KSP).
 */
@Dao
interface MovimientoDao {

    // Guarda un registro nuevo.
    // "suspend" = se ejecuta dentro de una CORRUTINA (no congela la pantalla).
    @Insert
    suspend fun insertar(movimiento: MovimientoEntity)

    // Trae todos los registros, el más reciente primero.
    // Regresa un Flow: cada vez que la tabla cambia, la lista se actualiza SOLA en pantalla.
    @Query("SELECT * FROM movimientos ORDER BY fecha DESC")
    fun obtenerTodos(): Flow<List<MovimientoEntity>>

    // Borra todo el historial
    @Query("DELETE FROM movimientos")
    suspend fun borrarTodos()
}

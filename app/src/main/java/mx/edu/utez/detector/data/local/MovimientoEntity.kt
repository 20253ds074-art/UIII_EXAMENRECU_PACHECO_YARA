package mx.edu.utez.detector.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * ENTIDAD de Room = una TABLA de la base de datos.
 *
 * Cada objeto MovimientoEntity es UNA FILA de la tabla "movimientos".
 * Ejemplo de fila:  id=1 | fuerza=15.3 | fecha=1798754400000
 *   → "El 31/12/2026 a las 14:00 se registró una fuerza de 15.3 m/s²"
 */
@Entity(tableName = "movimientos")   // nombre de la tabla
data class MovimientoEntity(

    // @PrimaryKey = llave primaria. autoGenerate = Room pone 1, 2, 3... solito
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    // La fuerza que se midió, en m/s² (metros sobre segundo al cuadrado)
    val fuerza: Float,

    // La fecha y hora en milisegundos (System.currentTimeMillis()).
    // Se guarda como número porque Room no sabe guardar "Date" directamente.
    val fecha: Long
)

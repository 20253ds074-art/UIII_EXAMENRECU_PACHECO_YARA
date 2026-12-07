package mx.edu.utez.detector.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

/**
 * La BASE DE DATOS de Room.
 * - entities: lista de tablas (aquí solo una: MovimientoEntity)
 * - version: si cambias la tabla, subes este número
 */
@Database(entities = [MovimientoEntity::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {

    // Room nos da el DAO para usar la tabla
    abstract fun movimientoDao(): MovimientoDao

    companion object {
        // Patrón SINGLETON: solo existe UNA base de datos en toda la app.
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            // Si ya existe la regresamos; si no, la creamos.
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "detector_db"          // nombre del archivo de la BD en el teléfono
                ).build().also { INSTANCE = it }
            }
        }
    }
}

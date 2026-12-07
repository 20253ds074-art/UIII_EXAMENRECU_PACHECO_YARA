# Guía del examen — Detector de Movimientos

## ¿Qué hace la app? (una sola pantalla)
1. Muestra la **Fuerza G** del teléfono en tiempo real: `G = √(x² + y² + z²)`.
2. Tiene un **Slider de sensibilidad** de 0 a 30 m/s² (el umbral).
3. Si la fuerza **supera el umbral**, lanza una **corrutina** que:
   - **Guarda** el registro (fecha, hora y fuerza) en **Room**.
   - Manda un **POST con Retrofit** a `http://localhost:8080/api`.
4. Como esa API no existe, sale **"No se pudo conectar al servidor"**. Eso es el **manejo de errores**: la app no se cierra.

> Con el teléfono quieto marca ≈ **9.8 m/s²** (la gravedad). Pon el umbral en ~15 y agítalo.

---

## Orden de los archivos (de "abajo" hacia "arriba")

| Capa MVVM | Archivo | Qué hace |
|---|---|---|
| Model (Room) | `data/local/MovimientoEntity.kt` | La **tabla** `movimientos` (id, fuerza, fecha) |
| Model (Room) | `data/local/MovimientoDao.kt` | Las **operaciones**: insertar, consultar, borrar |
| Model (Room) | `data/local/AppDatabase.kt` | Crea la **base de datos** (una sola, Singleton) |
| Model (Retrofit) | `data/remote/MovimientoRequest.kt` | El JSON que se manda |
| Model (Retrofit) | `data/remote/ApiService.kt` | El `@POST("api")` |
| Model (Retrofit) | `data/remote/RetrofitClient.kt` | Configura Retrofit con la URL |
| Model | `data/repository/MovimientoRepository.kt` | Une Room y Retrofit, y tiene el **try/catch** |
| ViewModel | `ui/DetectorViewModel.kt` | Estado + lógica (¿supera el umbral?) |
| View | `ui/Acelerometro.kt` | Lee el sensor y calcula la fuerza |
| View | `ui/DetectorScreen.kt` | La pantalla en Compose |
| — | `MainActivity.kt` | Abre la pantalla |

---

## Temas explicados fácil

### MVVM (Model – View – ViewModel)
- **Model**: los datos (Room, Retrofit, Repositorio).
- **View**: lo que se ve (Compose). **No piensa**, solo dibuja.
- **ViewModel**: el "cerebro" de la pantalla. Guarda el estado (fuerza, umbral, mensaje) en `StateFlow`. La vista los observa con `collectAsStateWithLifecycle()` y se redibuja sola.
- **Ventaja**: si giras el teléfono, el ViewModel **no se pierde** y el código queda ordenado.

### Room (base de datos local)
- Es una capa sobre **SQLite**, la base de datos del teléfono.
- 3 piezas: **@Entity** (tabla), **@Dao** (consultas), **@Database** (la BD).
- Funciona **sin internet**. Por eso el registro siempre se guarda aunque el servidor falle.
- `Flow` en el DAO = cuando insertas algo, la lista de la pantalla se actualiza sola.

### Retrofit (conexión a un servidor)
- Librería para hacer **peticiones HTTP** (GET, POST, PUT, DELETE) de forma sencilla.
- Pasos:
  1. Una **interfaz** (`ApiService`) con anotaciones: `@POST("api")`, `@Body`.
  2. Un **Retrofit.Builder** con la `baseUrl` y un **convertidor Gson** (objeto Kotlin ⇄ JSON).
  3. `.create(ApiService::class.java)` y ya puedes llamar `api.enviarMovimiento(...)`.
- **GET** = pedir datos · **POST** = enviar/crear datos · **PUT** = actualizar · **DELETE** = borrar.
- El permiso `INTERNET` va en el **Manifest**, y `usesCleartextTraffic="true"` permite usar `http` (sin "s").

### Corrutinas
- Sirven para hacer trabajo lento (internet, base de datos) **sin congelar la pantalla**.
- `viewModelScope.launch { ... }` = inicia una corrutina que se cancela sola si se destruye el ViewModel.
- Las funciones `suspend` solo se pueden llamar dentro de una corrutina.

### Manejo de errores de conexión
```kotlin
try {
    val r = api.enviarMovimiento(...)
    if (r.isSuccessful) "Enviado" else "Error ${r.code()}"   // el servidor respondió
} catch (e: IOException) {
    "No se pudo conectar al servidor"                         // NO hay servidor / sin internet
}
```
- **IOException** → no hubo conexión (es el que sale en el examen).
- **Código 404/500** → el servidor sí contestó, pero con error.
- Sin el `try/catch` la app **se cerraría (crash)**.

### Acelerómetro (sensor)
- `SensorManager` → `getDefaultSensor(TYPE_ACCELEROMETER)` → `registerListener(...)`.
- `onSensorChanged` nos da `values[0..2]` = x, y, z en m/s².
- En `onDispose` hacemos `unregisterListener` para no gastar batería.

---

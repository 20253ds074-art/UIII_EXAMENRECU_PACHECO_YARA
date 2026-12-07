package mx.edu.utez.detector.data.remote

import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

/**
 * RetrofitClient = crea y configura Retrofit UNA sola vez ("object" = singleton).
 */
object RetrofitClient {

    // Dirección del servidor que pidió el profesor. ⚠️ Debe terminar en "/"
    // Nota: en el emulador "localhost" es el MISMO teléfono; para llegar a tu PC sería "http://10.0.2.2:8080/".
    // Como la API no existe, la conexión va a FALLAR y la app debe manejar ese error.
    // Es público (sin "private") para poder mostrar la dirección en el mensaje de error.
    const val BASE_URL = "http://localhost:8080/"

    // Interceptor: imprime en Logcat la petición (útil para ver el JSON que se manda)
    private val logging = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY
    }

    // OkHttp es el que realmente hace la conexión. Le ponemos tiempos de espera cortos
    // para que el error "no se pudo conectar" aparezca rápido.
    private val okHttpClient = OkHttpClient.Builder()
        .addInterceptor(logging)
        .connectTimeout(5, TimeUnit.SECONDS)
        .readTimeout(5, TimeUnit.SECONDS)
        .build()

    // "by lazy" = se crea la primera vez que se usa
    val apiService: ApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)                                  // 1. a dónde
            .client(okHttpClient)                               // 2. con qué cliente
            .addConverterFactory(GsonConverterFactory.create()) // 3. Kotlin <-> JSON
            .build()
            .create(ApiService::class.java)                     // 4. implementa la interfaz
    }
}

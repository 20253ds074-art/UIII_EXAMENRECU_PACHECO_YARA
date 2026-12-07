package mx.edu.utez.detector.data.remote

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

/**
 * ApiService = la LISTA de peticiones que podemos hacer al servidor.
 * Solo es una interfaz: Retrofit escribe el código que hace la conexión.
 */
interface ApiService {

    // @POST("api") → manda un POST a  BASE_URL + "api"  =  http://localhost:8080/api
    // @Body        → el objeto se manda en el CUERPO de la petición, convertido a JSON
    // suspend      → se llama desde una corrutina
    // Response<Unit> → nos interesa saber si salió bien (código 200) o mal, no el contenido
    @POST("api")
    suspend fun enviarMovimiento(@Body movimiento: MovimientoRequest): Response<Unit>
}

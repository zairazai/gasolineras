package com.example.gasolineras.data

import com.example.gasolineras.BuildConfig
import okhttp3.OkHttpClient
import org.json.JSONObject
import retrofit2.HttpException
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.io.IOException
import java.util.concurrent.TimeUnit

object RetrofitClient {

    // Tiempo de espera largo por si el servidor en la nube tarda en responder
    private val cliente = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(75, TimeUnit.SECONDS)
        .build()

    val api: GasolinerasApi by lazy {
        Retrofit.Builder()
            .baseUrl(BuildConfig.API_URL)
            .client(cliente)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(GasolinerasApi::class.java)
    }
}

class GasolinerasRepository(private val dispositivo: String) {

    private val api = RetrofitClient.api

    suspend fun getMarcas() = api.getMarcas().data

    suspend fun getGasolineras(centro: Coordenadas, marca: Int?) =
        api.getGasolineras(centro.latitud, centro.longitud, marca).data

    suspend fun getCercanas(punto: Coordenadas, radio: Int, marca: Int?) =
        api.getCercanas(punto.latitud, punto.longitud, radio, marca).data

    suspend fun getGasolinera(id: Int, punto: Coordenadas?) =
        api.getGasolinera(id, punto?.latitud, punto?.longitud).data

    suspend fun getPuntos() = api.getPuntos(dispositivo).data

    suspend fun guardarPunto(punto: PuntoNuevo) = api.guardarPunto(dispositivo, punto).data

    suspend fun borrarPunto(id: String) {
        api.borrarPunto(dispositivo, id)
    }
}

// Los logos llegan como "/logos/archivo.png"; aquí se completa la dirección
fun urlCompleta(ruta: String) = BuildConfig.API_URL.trimEnd('/') + ruta

// Convierte un error en un mensaje que el usuario entienda
fun mensajeDeError(error: Exception): String = when (error) {
    is HttpException -> {
        // El backend explica el motivo en el campo "detail"
        val detalle = try {
            JSONObject(error.response()?.errorBody()?.string() ?: "").optString("detail")
        } catch (e: Exception) {
            ""
        }
        detalle.ifBlank { "El servidor respondió con un error (${error.code()})" }
    }
    is IOException -> "No se pudo conectar con el servidor. Revisa tu conexión a internet."
    else -> "Ocurrió un error inesperado"
}

package com.example.gasolineras.data

import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

// Rutas del backend (práctica 12). Retrofit omite los parámetros que valen null.
interface GasolinerasApi {

    @GET("api/v1/marcas")
    suspend fun getMarcas(): Respuesta<List<Marca>>

    @GET("api/v1/gasolineras")
    suspend fun getGasolineras(
        @Query("lat") lat: Double,
        @Query("lng") lng: Double,
        @Query("marca") marca: Int?
    ): Respuesta<List<Gasolinera>>

    @GET("api/v1/gasolineras/cercanas")
    suspend fun getCercanas(
        @Query("lat") lat: Double,
        @Query("lng") lng: Double,
        @Query("radio") radio: Int,
        @Query("marca") marca: Int?
    ): Respuesta<Cercanas>

    @GET("api/v1/gasolineras/{id}")
    suspend fun getGasolinera(
        @Path("id") id: Int,
        @Query("lat") lat: Double?,
        @Query("lng") lng: Double?
    ): Respuesta<Gasolinera>

    @GET("api/v1/puntos")
    suspend fun getPuntos(
        @Header("X-Dispositivo-Id") dispositivo: String
    ): Respuesta<List<PuntoGuardado>>

    @POST("api/v1/puntos")
    suspend fun guardarPunto(
        @Header("X-Dispositivo-Id") dispositivo: String,
        @Body punto: PuntoNuevo
    ): Respuesta<PuntoGuardado>

    @DELETE("api/v1/puntos/{id}")
    suspend fun borrarPunto(
        @Header("X-Dispositivo-Id") dispositivo: String,
        @Path("id") id: String
    ): Respuesta<Any?>
}

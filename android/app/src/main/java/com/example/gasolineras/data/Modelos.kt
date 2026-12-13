package com.example.gasolineras.data

// Todas las respuestas del backend tienen esta forma: { success, data, message }
data class Respuesta<T>(
    val data: T,
    val message: String
)

data class Marca(
    val id: Int,
    val nombre: String,
    val color: String,
    val logoUrl: String?
)

data class Gasolinera(
    val id: Int,
    val permisoCre: String,
    val nombre: String,
    val marca: Marca?,
    val marcaVerificada: Boolean,
    val latitud: Double,
    val longitud: Double,
    val direccion: String?,
    val distanciaMetros: Int?
)

// La más cercana no depende del radio
data class Cercanas(
    val radio: Int,
    val masCercana: Gasolinera?,
    val dentroDelRadio: List<Gasolinera>
)

data class PuntoGuardado(
    val id: String,
    val nombre: String,
    val descripcion: String,
    val latitud: Double,
    val longitud: Double,
    val fechaRegistro: String
)

data class PuntoNuevo(
    val nombre: String,
    val descripcion: String,
    val latitud: Double,
    val longitud: Double
)

// Punto elegido en el mapa
data class Coordenadas(
    val latitud: Double,
    val longitud: Double
)

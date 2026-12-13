package com.example.gasolineras.presentation

import com.example.gasolineras.data.Coordenadas
import com.example.gasolineras.data.Gasolinera
import java.util.Locale

// 123 -> "123 m"   1530 -> "1.5 km"
fun formatearDistancia(metros: Int): String =
    if (metros < 1000) "$metros m"
    else String.format(Locale.US, "%.1f km", metros / 1000.0)

fun formatearCoordenadas(latitud: Double, longitud: Double): String =
    String.format(Locale.US, "%.5f, %.5f", latitud, longitud)

// Nunca se presenta como segura una marca que nadie ha comprobado
fun textoMarca(gasolinera: Gasolinera): String {
    val marca = gasolinera.marca ?: return "Marca sin identificar"
    return if (gasolinera.marcaVerificada) marca.nombre else "${marca.nombre} (sin verificar)"
}

// Hasta dos letras para las marcas que todavía no tienen logo
fun iniciales(nombre: String?): String {
    if (nombre == null) return "?"
    val palabras = nombre.split(" ").filter { it.isNotBlank() }
    return if (palabras.size > 1) "${palabras[0].first()}${palabras[1].first()}".uppercase()
    else nombre.take(2)
}

// Abre Street View en Google Maps; no necesita clave
fun urlPanorama(lugar: Coordenadas): String =
    "https://www.google.com/maps/@?api=1&map_action=pano" +
            "&viewpoint=${lugar.latitud},${lugar.longitud}"

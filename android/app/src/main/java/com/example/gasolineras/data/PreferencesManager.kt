package com.example.gasolineras.data

import android.content.Context
import java.util.UUID

// Datos pequeños que se quedan en el teléfono (práctica 05).
// Los puntos guardados NO están aquí: se almacenan en la nube.
class PreferencesManager(context: Context) {

    private val preferencias =
        context.getSharedPreferences("GasolinerasPreferences", Context.MODE_PRIVATE)

    companion object {
        const val KEY_DISPOSITIVO = "key_dispositivo"
        const val KEY_RADIO = "key_radio"
    }

    // Identificador al azar; le dice al backend de qué teléfono es cada punto
    fun getDispositivo(): String {
        val guardado = preferencias.getString(KEY_DISPOSITIVO, null)
        if (guardado != null) return guardado
        val nuevo = UUID.randomUUID().toString()
        preferencias.edit().putString(KEY_DISPOSITIVO, nuevo).apply()
        return nuevo
    }

    fun getRadio(): Int = preferencias.getInt(KEY_RADIO, 300)

    fun saveRadio(radio: Int) {
        preferencias.edit().putInt(KEY_RADIO, radio).apply()
    }
}

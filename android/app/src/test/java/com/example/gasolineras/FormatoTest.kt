package com.example.gasolineras

import com.example.gasolineras.data.Coordenadas
import com.example.gasolineras.data.Gasolinera
import com.example.gasolineras.data.Marca
import com.example.gasolineras.data.mensajeDeError
import com.example.gasolineras.presentation.formatearDistancia
import com.example.gasolineras.presentation.iniciales
import com.example.gasolineras.presentation.textoMarca
import com.example.gasolineras.presentation.urlPanorama
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.IOException

class FormatoTest {

    private val chevron = Marca(3, "Chevron", "#0D47A1", null)
    private fun gasolinera(marca: Marca?, verificada: Boolean) =
        Gasolinera(1, "PL/1", "EMPRESA SA", marca, verificada, 25.7, -108.9, null, null)

    @Test
    fun distanciaEnMetrosYKilometros() {
        assertEquals("123 m", formatearDistancia(123))
        assertEquals("999 m", formatearDistancia(999))
        assertEquals("1.0 km", formatearDistancia(1000))
        assertEquals("1.5 km", formatearDistancia(1530))
    }

    @Test
    fun laMarcaSinComprobarSeAdvierte() {
        assertEquals("Chevron", textoMarca(gasolinera(chevron, true)))
        assertEquals("Chevron (sin verificar)", textoMarca(gasolinera(chevron, false)))
        assertEquals("Marca sin identificar", textoMarca(gasolinera(null, false)))
    }

    @Test
    fun inicialesDeLaMarca() {
        assertEquals("MS", iniciales("Mesa Seca"))
        assertEquals("Ch", iniciales("Chevron"))
        assertEquals("?", iniciales(null))
    }

    @Test
    fun streetViewUsaLasCoordenadasDelPunto() {
        assertTrue(urlPanorama(Coordenadas(25.793, -108.9945)).endsWith("viewpoint=25.793,-108.9945"))
    }

    @Test
    fun sinInternetHayUnMensajeClaro() {
        assertTrue(mensajeDeError(IOException()).contains("conexión"))
    }
}

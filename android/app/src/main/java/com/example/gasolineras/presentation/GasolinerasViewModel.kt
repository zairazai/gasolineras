package com.example.gasolineras.presentation

import android.app.Application
import android.graphics.Bitmap
import androidx.compose.runtime.mutableStateOf
import androidx.core.graphics.drawable.toBitmap
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import coil.imageLoader
import coil.request.ImageRequest
import com.example.gasolineras.data.*
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

// Centro de Los Mochis: lo que se muestra antes de elegir un punto
val LOS_MOCHIS = Coordenadas(25.7904, -108.9859)

// Orden para mover el mapa; cada orden nueva lleva otro número
data class MoverMapa(val lugar: Coordenadas, val zoom: Double, val numero: Int)

class GasolinerasViewModel(application: Application) : AndroidViewModel(application) {

    private val preferencias = PreferencesManager(application)
    private val repository = GasolinerasRepository(preferencias.getDispositivo())

    // --- Búsqueda en el mapa ---
    var marcas = mutableStateOf<List<Marca>>(emptyList())
    var logos = mutableStateOf<Map<Int, Bitmap>>(emptyMap())
    var marcaElegida = mutableStateOf<Int?>(null)
    var radio = mutableStateOf(preferencias.getRadio())
    var punto = mutableStateOf<Coordenadas?>(null)
    var gasolinerasZona = mutableStateOf<List<Gasolinera>>(emptyList())
    var resultado = mutableStateOf<Cercanas?>(null)
    var cargando = mutableStateOf(false)
    var error = mutableStateOf<String?>(null)
    private var busqueda: Job? = null

    // --- Lista por marca ---
    var listaPorMarca = mutableStateOf<List<Gasolinera>>(emptyList())
    var cargandoLista = mutableStateOf(false)
    var errorLista = mutableStateOf<String?>(null)

    // --- Detalle ---
    var detalle = mutableStateOf<Gasolinera?>(null)
    var errorDetalle = mutableStateOf<String?>(null)
    private var cargaDetalle: Job? = null

    // --- Puntos guardados en el servidor ---
    var puntos = mutableStateOf<List<PuntoGuardado>>(emptyList())
    var cargandoPuntos = mutableStateOf(false)
    var errorPuntos = mutableStateOf<String?>(null)
    var guardando = mutableStateOf(false)
    var errorGuardar = mutableStateOf<String?>(null)

    // --- Posición del mapa, para conservarla al cambiar de pantalla ---
    var centroMapa = LOS_MOCHIS
    var zoomMapa = 14.0
    var permisoSolicitado = false
    var moverMapa = mutableStateOf<MoverMapa?>(null)

    init {
        buscar()
        cargarPuntos()
    }

    // Ejecuta una llamada al backend y, si falla, entrega el mensaje para el usuario
    private fun llamar(onError: (String) -> Unit, trabajo: suspend () -> Unit): Job =
        viewModelScope.launch {
            try {
                trabajo()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                onError(mensajeDeError(e))
            }
        }

    // Se llama al elegir un punto, cambiar el radio o cambiar la marca
    fun buscar() {
        // Si había una búsqueda en curso se cancela, para no mezclar resultados
        busqueda?.cancel()
        cargando.value = true
        error.value = null
        busqueda = llamar({
            resultado.value = null
            error.value = it
            cargando.value = false
        }) {
            if (marcas.value.isEmpty()) {
                marcas.value = repository.getMarcas()
                cargarLogos()
            }
            val elegido = punto.value
            if (elegido == null) {
                resultado.value = null
                gasolinerasZona.value = repository.getGasolineras(LOS_MOCHIS, marcaElegida.value)
            } else {
                resultado.value = repository.getCercanas(elegido, radio.value, marcaElegida.value)
            }
            cargando.value = false
        }
    }

    fun elegirPunto(nuevo: Coordenadas) {
        punto.value = nuevo
        resultado.value = null
        buscar()
    }

    fun quitarPunto() {
        punto.value = null
        buscar()
    }

    fun cambiarRadio(nuevo: Int) {
        radio.value = nuevo
        preferencias.saveRadio(nuevo)
        buscar()
    }

    fun cambiarMarca(id: Int?) {
        marcaElegida.value = id
        buscar()
    }

    fun irA(lugar: Coordenadas, zoom: Double = 16.5) {
        centroMapa = lugar
        zoomMapa = zoom
        moverMapa.value = MoverMapa(lugar, zoom, (moverMapa.value?.numero ?: 0) + 1)
    }

    // Descarga los logos para dibujarlos dentro de los marcadores
    private fun cargarLogos() {
        val contexto = getApplication<Application>()
        marcas.value.forEach { marca ->
            val ruta = marca.logoUrl ?: return@forEach
            viewModelScope.launch {
                val pedido = ImageRequest.Builder(contexto)
                    .data(urlCompleta(ruta))
                    .allowHardware(false)
                    .build()
                val imagen = contexto.imageLoader.execute(pedido).drawable
                if (imagen != null) logos.value = logos.value + (marca.id to imagen.toBitmap())
            }
        }
    }

    fun cargarLista() {
        cargandoLista.value = true
        errorLista.value = null
        llamar({
            errorLista.value = it
            cargandoLista.value = false
        }) {
            listaPorMarca.value = repository.getGasolineras(punto.value ?: LOS_MOCHIS, null)
            cargandoLista.value = false
        }
    }

    fun cargarDetalle(id: Int) {
        detalle.value = null
        errorDetalle.value = null
        cargaDetalle?.cancel()
        cargaDetalle = llamar({ errorDetalle.value = it }) {
            detalle.value = repository.getGasolinera(id, punto.value)
        }
    }

    fun cargarPuntos() {
        cargandoPuntos.value = true
        errorPuntos.value = null
        llamar({
            errorPuntos.value = it
            cargandoPuntos.value = false
        }) {
            puntos.value = repository.getPuntos()
            cargandoPuntos.value = false
        }
    }

    fun guardarPunto(nombre: String, descripcion: String, onGuardado: () -> Unit) {
        val lugar = punto.value ?: return
        if (guardando.value) return
        guardando.value = true
        errorGuardar.value = null
        llamar({
            errorGuardar.value = it
            guardando.value = false
        }) {
            val nuevo = repository.guardarPunto(
                PuntoNuevo(nombre.trim(), descripcion.trim(), lugar.latitud, lugar.longitud)
            )
            puntos.value = listOf(nuevo) + puntos.value
            guardando.value = false
            onGuardado()
        }
    }

    fun borrarPunto(id: String) {
        errorPuntos.value = null
        llamar({ errorPuntos.value = it }) {
            repository.borrarPunto(id)
            puntos.value = puntos.value.filter { it.id != id }
        }
    }
}

package com.example.gasolineras.components

import android.graphics.drawable.BitmapDrawable
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.gasolineras.data.Coordenadas
import com.example.gasolineras.data.Gasolinera
import com.example.gasolineras.presentation.GasolinerasViewModel
import org.osmdroid.events.MapEventsReceiver
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.CustomZoomButtonsController
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.MapEventsOverlay
import org.osmdroid.views.overlay.Marker
import org.osmdroid.views.overlay.Polygon
import org.osmdroid.views.overlay.mylocation.GpsMyLocationProvider
import org.osmdroid.views.overlay.mylocation.MyLocationNewOverlay

// Mapa de la práctica 14, ahora con gasolineras, círculo del radio y selección de un punto
@Composable
fun MapaOSM(
    viewModel: GasolinerasViewModel,
    permisoUbicacion: Boolean,
    onGasolineraClick: (Int) -> Unit,
    onUbicacionLista: (MyLocationNewOverlay) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val punto = viewModel.punto.value
    val radio = viewModel.radio.value
    val resultado = viewModel.resultado.value
    val guardados = viewModel.puntos.value
    val logos = viewModel.logos.value
    val mover = viewModel.moverMapa.value

    // Sin punto elegido se ven las de la zona; con punto, solo las del radio y la más cercana
    val gasolineras: List<Gasolinera> = when {
        punto == null -> viewModel.gasolinerasZona.value
        resultado == null -> emptyList()
        else -> (listOfNotNull(resultado.masCercana) + resultado.dentroDelRadio).distinctBy { it.id }
    }

    // Cada dibujo se hace una sola vez y se reutiliza en todas las gasolineras de la marca
    val iconos = remember(logos) { mutableMapOf<Pair<Int?, Boolean>, BitmapDrawable>() }
    val iconoGuardado = remember { marcadorGuardado(context) }
    val iconoElegido = remember { marcadorElegido(context) }

    var mapa by remember { mutableStateOf<MapView?>(null) }
    var ultimoMovimiento by remember { mutableIntStateOf(mover?.numero ?: 0) }

    // El GPS se apaga cuando la app no está en pantalla, para no gastar batería
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    DisposableEffect(lifecycle, mapa) {
        val observador = LifecycleEventObserver { _, evento ->
            if (evento == Lifecycle.Event.ON_RESUME) mapa?.onResume()
            if (evento == Lifecycle.Event.ON_PAUSE) mapa?.onPause()
        }
        lifecycle.addObserver(observador)
        onDispose { lifecycle.removeObserver(observador) }
    }

    AndroidView(
        modifier = modifier,
        factory = { ctx ->
            MapView(ctx).apply {
                // El mismo mapa de la práctica 14; el servidor principal de OpenStreetMap bloqueó la app
                setTileSource(TileSourceFactory.OpenTopo)
                setMultiTouchControls(true)
                zoomController.setVisibility(CustomZoomButtonsController.Visibility.NEVER)
                minZoomLevel = 4.0
                maxZoomLevel = 19.0
                controller.setZoom(viewModel.zoomMapa)
                controller.setCenter(
                    GeoPoint(viewModel.centroMapa.latitud, viewModel.centroMapa.longitud)
                )
                // Tocar el mapa selecciona ese punto
                overlays.add(MapEventsOverlay(object : MapEventsReceiver {
                    override fun singleTapConfirmedHelper(p: GeoPoint): Boolean {
                        viewModel.elegirPunto(Coordenadas(p.latitude, p.longitude))
                        return true
                    }

                    override fun longPressHelper(p: GeoPoint) = false
                }))
                mapa = this
            }
        },
        update = { mapView ->
            if (permisoUbicacion && mapView.overlays.none { it is MyLocationNewOverlay }) {
                val ubicacion = MyLocationNewOverlay(GpsMyLocationProvider(context), mapView)
                ubicacion.enableMyLocation()
                mapView.overlays.add(ubicacion)
                onUbicacionLista(ubicacion)
            }

            // Se quitan los dibujos anteriores y se ponen los actuales
            mapView.overlays.removeAll { it is Marker || it is Polygon }

            if (punto != null) {
                mapView.overlays.add(Polygon(mapView).apply {
                    points = Polygon.pointsAsCircle(
                        GeoPoint(punto.latitud, punto.longitud), radio.toDouble()
                    )
                    fillPaint.color = 0x220B4F6C
                    outlinePaint.color = 0xFF0B4F6C.toInt()
                    outlinePaint.strokeWidth = 4f
                    // Un toque dentro del círculo también elige un punto nuevo
                    setOnClickListener { _, _, _ -> false }
                })
            }

            guardados.forEach { guardado ->
                mapView.overlays.add(Marker(mapView).apply {
                    position = GeoPoint(guardado.latitud, guardado.longitud)
                    icon = iconoGuardado
                    setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                    title = guardado.nombre
                    snippet = guardado.descripcion
                })
            }

            if (punto != null) {
                mapView.overlays.add(Marker(mapView).apply {
                    position = GeoPoint(punto.latitud, punto.longitud)
                    icon = iconoElegido
                    setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                    title = "Punto seleccionado"
                })
            }

            // Al revés, para que la más cercana quede encima
            gasolineras.reversed().forEach { gasolinera ->
                val marca = gasolinera.marca
                val destacada = gasolinera.id == resultado?.masCercana?.id
                mapView.overlays.add(Marker(mapView).apply {
                    position = GeoPoint(gasolinera.latitud, gasolinera.longitud)
                    icon = iconos.getOrPut(marca?.id to destacada) {
                        marcadorGasolinera(context, marca, marca?.let { logos[it.id] }, destacada)
                    }
                    setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                    setOnMarkerClickListener { _, _ ->
                        onGasolineraClick(gasolinera.id)
                        true
                    }
                })
            }

            if (mover != null && mover.numero != ultimoMovimiento) {
                ultimoMovimiento = mover.numero
                mapView.controller.setZoom(mover.zoom)
                mapView.controller.setCenter(GeoPoint(mover.lugar.latitud, mover.lugar.longitud))
            }
            mapView.invalidate()
        },
        onRelease = { mapView ->
            mapView.onDetach()
        }
    )

    // Al salir de la pantalla se recuerda la posición, salvo que se haya pedido ir a otro lugar
    DisposableEffect(mapa) {
        onDispose {
            mapa?.let {
                if ((viewModel.moverMapa.value?.numero ?: 0) == ultimoMovimiento) {
                    viewModel.centroMapa = Coordenadas(it.mapCenter.latitude, it.mapCenter.longitude)
                    viewModel.zoomMapa = it.zoomLevelDouble
                }
            }
        }
    }
}

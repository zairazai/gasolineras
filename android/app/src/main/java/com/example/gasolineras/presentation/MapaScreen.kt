package com.example.gasolineras.presentation

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.gasolineras.components.*
import com.example.gasolineras.data.Cercanas
import com.example.gasolineras.data.Coordenadas
import com.example.gasolineras.data.Gasolinera
import org.osmdroid.views.overlay.mylocation.MyLocationNewOverlay

val RADIOS = listOf(200, 300, 400, 500, 1000, 2000)

private val PERMISOS = arrayOf(
    Manifest.permission.ACCESS_FINE_LOCATION,
    Manifest.permission.ACCESS_COARSE_LOCATION
)

private fun tienePermiso(context: Context) = PERMISOS.any {
    ContextCompat.checkSelfPermission(context, it) == PackageManager.PERMISSION_GRANTED
}

@Composable
fun MapaScreen(viewModel: GasolinerasViewModel, onGasolineraClick: (Int) -> Unit) {
    val context = LocalContext.current
    var permiso by remember { mutableStateOf(tienePermiso(context)) }
    var ubicacion by remember { mutableStateOf<MyLocationNewOverlay?>(null) }
    var mostrarDialogo by remember { mutableStateOf(false) }

    val launcher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) {
        permiso = tienePermiso(context)
        if (!permiso) {
            Toast.makeText(
                context,
                "Sin permiso de ubicación también puedes tocar el mapa para buscar",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    // Se pide una sola vez por sesión; después, con el botón "Mi ubicación"
    LaunchedEffect(Unit) {
        if (!permiso && !viewModel.permisoSolicitado) {
            viewModel.permisoSolicitado = true
            launcher.launch(PERMISOS)
        }
    }

    fun irAMiUbicacion() {
        if (!permiso) {
            launcher.launch(PERMISOS)
            return
        }
        val actual = ubicacion?.myLocation
        if (actual == null) {
            Toast.makeText(
                context,
                "Buscando tu ubicación. Revisa que el GPS esté encendido.",
                Toast.LENGTH_SHORT
            ).show()
        } else {
            val lugar = Coordenadas(actual.latitude, actual.longitude)
            viewModel.irA(lugar)
            viewModel.elegirPunto(lugar)
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        Box(modifier = Modifier.weight(1f)) {
            MapaOSM(
                viewModel = viewModel,
                permisoUbicacion = permiso,
                onGasolineraClick = onGasolineraClick,
                onUbicacionLista = { ubicacion = it },
                modifier = Modifier.fillMaxSize()
            )
            FiltroMarcas(viewModel)
            FloatingActionButton(
                onClick = { irAMiUbicacion() },
                containerColor = MaterialTheme.colorScheme.tertiary,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(16.dp)
            ) {
                Icon(Icons.Default.MyLocation, contentDescription = "Mi ubicación")
            }
            Surface(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(end = 88.dp),
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.8f)
            ) {
                Text(
                    "© colaboradores de OpenStreetMap, SRTM | © OpenTopoMap (CC-BY-SA)",
                    style = MaterialTheme.typography.labelSmall,
                    fontSize = 9.sp,
                    lineHeight = 11.sp,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                )
            }
        }
        Panel(viewModel, onGasolineraClick) {
            viewModel.errorGuardar.value = null
            mostrarDialogo = true
        }
    }

    if (mostrarDialogo) {
        GuardarPuntoDialog(viewModel) { mostrarDialogo = false }
    }
}

@Composable
private fun FiltroMarcas(viewModel: GasolinerasViewModel) {
    val elegida = viewModel.marcaElegida.value
    val colores = FilterChipDefaults.elevatedFilterChipColors(
        selectedContainerColor = MaterialTheme.colorScheme.primary,
        selectedLabelColor = MaterialTheme.colorScheme.onPrimary
    )
    LazyRow(
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item {
            ElevatedFilterChip(
                selected = elegida == null,
                onClick = { viewModel.cambiarMarca(null) },
                label = { Text("Todas") },
                colors = colores
            )
        }
        items(viewModel.marcas.value) { marca ->
            ElevatedFilterChip(
                selected = elegida == marca.id,
                onClick = { viewModel.cambiarMarca(marca.id) },
                label = { Text(marca.nombre) },
                leadingIcon = { LogoMarca(marca, 22.dp) },
                colors = colores
            )
        }
    }
}

// Parte inferior: radio, gasolinera más cercana y resultados
@Composable
private fun Panel(
    viewModel: GasolinerasViewModel,
    onGasolineraClick: (Int) -> Unit,
    onGuardar: () -> Unit
) {
    val punto = viewModel.punto.value
    val error = viewModel.error.value
    val resultado = viewModel.resultado.value

    Surface(
        shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        shadowElevation = 12.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.heightIn(max = 340.dp)) {
            if (punto != null) {
                EncabezadoPunto(punto, onGuardar) { viewModel.quitarPunto() }
                SelectorRadio(viewModel.radio.value) { viewModel.cambiarRadio(it) }
            }
            when {
                error != null -> MensajeError(error) { viewModel.buscar() }
                punto != null && resultado != null ->
                    Resultados(viewModel, resultado, onGasolineraClick)
                viewModel.cargando.value -> Cargando("Buscando gasolineras…")
                else -> Column(modifier = Modifier.padding(20.dp)) {
                    Text(
                        "Toca el mapa para elegir un punto",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        "Te diremos cuál es la gasolinera más cercana.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun EncabezadoPunto(punto: Coordenadas, onGuardar: () -> Unit, onQuitar: () -> Unit) {
    Row(
        modifier = Modifier.padding(start = 16.dp, top = 8.dp, end = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                "Punto seleccionado",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                formatearCoordenadas(punto.latitud, punto.longitud),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        TextButton(onClick = onGuardar) {
            Icon(Icons.Default.Star, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(4.dp))
            Text("Guardar punto")
        }
        IconButton(onClick = onQuitar) {
            Icon(Icons.Default.Close, contentDescription = "Quitar punto")
        }
    }
}

@Composable
private fun SelectorRadio(radio: Int, onCambiar: (Int) -> Unit) {
    LazyRow(
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(RADIOS) { opcion ->
            FilterChip(
                selected = opcion == radio,
                onClick = { onCambiar(opcion) },
                label = { Text(if (opcion < 1000) "$opcion m" else "${opcion / 1000} km") }
            )
        }
    }
}

@Composable
private fun Resultados(
    viewModel: GasolinerasViewModel,
    resultado: Cercanas,
    onGasolineraClick: (Int) -> Unit
) {
    val total = resultado.dentroDelRadio.size
    val radio = formatearDistancia(resultado.radio)
    LazyColumn(contentPadding = PaddingValues(bottom = 12.dp)) {
        resultado.masCercana?.let { cercana ->
            item { TarjetaMasCercana(cercana) { onGasolineraClick(cercana.id) } }
        }
        item {
            viewModel.punto.value?.let { lugar ->
                BotonStreetView(lugar, Modifier.padding(horizontal = 16.dp, vertical = 4.dp))
            }
        }
        item {
            Text(
                text = when (total) {
                    0 -> "No hay gasolineras en $radio. Prueba con un radio mayor."
                    1 -> "1 gasolinera en $radio"
                    else -> "$total gasolineras en $radio"
                },
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
            )
        }
        items(resultado.dentroDelRadio, key = { it.id }) { gasolinera ->
            FilaGasolinera(gasolinera) { onGasolineraClick(gasolinera.id) }
        }
    }
}

@Composable
private fun TarjetaMasCercana(gasolinera: Gasolinera, onClick: () -> Unit) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.tertiaryContainer
        ),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp)
    ) {
        Text(
            "Más cercana",
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(start = 16.dp, top = 10.dp)
        )
        FilaGasolinera(gasolinera, onClick)
    }
}

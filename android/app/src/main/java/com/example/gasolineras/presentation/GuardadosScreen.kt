package com.example.gasolineras.presentation

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.gasolineras.components.Cargando
import com.example.gasolineras.components.MensajeError
import com.example.gasolineras.data.Coordenadas
import com.example.gasolineras.data.PuntoGuardado

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GuardadosScreen(viewModel: GasolinerasViewModel, onVerEnMapa: () -> Unit) {
    LaunchedEffect(Unit) { viewModel.cargarPuntos() }

    val puntos = viewModel.puntos.value
    val error = viewModel.errorPuntos.value
    var porBorrar by remember { mutableStateOf<PuntoGuardado?>(null) }

    Column(modifier = Modifier.fillMaxSize()) {
        TopAppBar(title = { Text("Puntos guardados") }, windowInsets = WindowInsets(0))
        if (error != null) MensajeError(error) { viewModel.cargarPuntos() }
        when {
            puntos.isNotEmpty() -> LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(puntos, key = { it.id }) { punto ->
                    TarjetaPunto(
                        punto = punto,
                        onVer = {
                            val lugar = Coordenadas(punto.latitud, punto.longitud)
                            viewModel.irA(lugar)
                            viewModel.elegirPunto(lugar)
                            onVerEnMapa()
                        },
                        onBorrar = { porBorrar = punto }
                    )
                }
            }
            viewModel.cargandoPuntos.value -> Cargando("Cargando puntos…")
            error == null -> Text(
                "Todavía no hay puntos. Toca el mapa y elige \"Guardar punto\".",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(16.dp)
            )
        }
    }

    porBorrar?.let { punto ->
        AlertDialog(
            onDismissRequest = { porBorrar = null },
            title = { Text("¿Borrar \"${punto.nombre}\"?") },
            text = { Text("Esta acción no se puede deshacer.") },
            confirmButton = {
                Button(onClick = {
                    viewModel.borrarPunto(punto.id)
                    porBorrar = null
                }) { Text("Borrar") }
            },
            dismissButton = {
                TextButton(onClick = { porBorrar = null }) { Text("Cancelar") }
            }
        )
    }
}

@Composable
private fun TarjetaPunto(punto: PuntoGuardado, onVer: () -> Unit, onBorrar: () -> Unit) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    Icons.Default.Star,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.tertiary
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    punto.nombre,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
            }
            if (punto.descripcion.isNotBlank()) Text(punto.descripcion)
            Text(
                formatearCoordenadas(punto.latitud, punto.longitud),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Row(modifier = Modifier.align(Alignment.End)) {
                TextButton(onClick = onBorrar) { Text("Borrar") }
                TextButton(onClick = onVer) { Text("Ver en el mapa") }
            }
        }
    }
}

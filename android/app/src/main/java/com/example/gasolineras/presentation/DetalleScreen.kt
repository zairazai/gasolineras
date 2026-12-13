package com.example.gasolineras.presentation

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Map
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.gasolineras.components.Cargando
import com.example.gasolineras.components.LogoMarca
import com.example.gasolineras.components.MensajeError
import com.example.gasolineras.components.BotonStreetView
import com.example.gasolineras.data.Coordenadas

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetalleScreen(
    viewModel: GasolinerasViewModel,
    id: Int,
    onVerEnMapa: () -> Unit,
    onBack: () -> Unit
) {
    LaunchedEffect(id) { viewModel.cargarDetalle(id) }

    val gasolinera = viewModel.detalle.value
    val error = viewModel.errorDetalle.value

    Column(modifier = Modifier.fillMaxSize()) {
        TopAppBar(
            title = { Text("Detalle") },
            navigationIcon = {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Regresar")
                }
            },
            windowInsets = WindowInsets(0)
        )
        when {
            error != null -> MensajeError(error) { viewModel.cargarDetalle(id) }
            gasolinera == null -> Cargando("Cargando…")
            else -> Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    LogoMarca(gasolinera.marca, 64.dp)
                    Spacer(modifier = Modifier.width(16.dp))
                    Column {
                        Text(
                            textoMarca(gasolinera),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            gasolinera.nombre,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        gasolinera.distanciaMetros?.let {
                            Dato("Distancia al punto seleccionado", formatearDistancia(it))
                        }
                        Dato("Dirección", gasolinera.direccion ?: "No disponible en el registro")
                        Dato(
                            "Coordenadas",
                            formatearCoordenadas(gasolinera.latitud, gasolinera.longitud)
                        )
                        Dato("Permiso de la CRE", gasolinera.permisoCre)
                    }
                }
                BotonStreetView(Coordenadas(gasolinera.latitud, gasolinera.longitud))
                Button(
                    onClick = {
                        viewModel.irA(Coordenadas(gasolinera.latitud, gasolinera.longitud))
                        onVerEnMapa()
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.Map, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Ver en el mapa")
                }
            }
        }
    }
}

@Composable
private fun Dato(titulo: String, valor: String) {
    Column {
        Text(
            titulo,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(valor, style = MaterialTheme.typography.bodyLarge)
    }
}

package com.example.gasolineras.presentation

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.gasolineras.components.Cargando
import com.example.gasolineras.components.FilaGasolinera
import com.example.gasolineras.components.LogoMarca
import com.example.gasolineras.components.MensajeError

// Gasolineras clasificadas por marca
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ListaScreen(viewModel: GasolinerasViewModel, onGasolineraClick: (Int) -> Unit) {
    LaunchedEffect(Unit) { viewModel.cargarLista() }

    val lista = viewModel.listaPorMarca.value
    val error = viewModel.errorLista.value

    // Un grupo por marca, en orden alfabético; las que no tienen marca van al final
    val grupos = lista.groupBy { it.marca }.toList()
        .sortedWith(compareBy({ it.first == null }, { it.first?.nombre }))

    Column(modifier = Modifier.fillMaxSize()) {
        TopAppBar(
            title = { Text("Gasolineras por marca") },
            windowInsets = WindowInsets(0)
        )
        Text(
            text = if (viewModel.punto.value == null) "Las más próximas al centro de Los Mochis"
            else "Las más próximas al punto seleccionado",
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 16.dp)
        )
        when {
            error != null -> MensajeError(error) { viewModel.cargarLista() }
            lista.isEmpty() && viewModel.cargandoLista.value -> Cargando("Cargando gasolineras…")
            else -> LazyColumn(contentPadding = PaddingValues(vertical = 8.dp)) {
                grupos.forEach { (marca, gasolineras) ->
                    item(key = "marca-${marca?.id}") {
                        Row(
                            modifier = Modifier.padding(start = 16.dp, top = 16.dp, bottom = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            LogoMarca(marca, 28.dp)
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                "${marca?.nombre ?: "Marca sin identificar"} (${gasolineras.size})",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    items(gasolineras, key = { it.id }) { gasolinera ->
                        FilaGasolinera(gasolinera) { onGasolineraClick(gasolinera.id) }
                    }
                }
            }
        }
    }
}

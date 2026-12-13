package com.example.gasolineras.presentation

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

@Composable
fun GuardarPuntoDialog(viewModel: GasolinerasViewModel, onCerrar: () -> Unit) {
    val context = LocalContext.current
    val punto = viewModel.punto.value ?: return
    var nombre by remember { mutableStateOf("") }
    var descripcion by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onCerrar,
        title = { Text("Guardar punto") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(formatearCoordenadas(punto.latitud, punto.longitud))
                // Mismos límites que valida el backend
                OutlinedTextField(
                    value = nombre,
                    onValueChange = { nombre = it.take(80) },
                    label = { Text("Nombre") },
                    singleLine = true
                )
                OutlinedTextField(
                    value = descripcion,
                    onValueChange = { descripcion = it.take(250) },
                    label = { Text("Descripción (opcional)") },
                    maxLines = 3
                )
                viewModel.errorGuardar.value?.let {
                    Text(it, color = MaterialTheme.colorScheme.error)
                }
            }
        },
        confirmButton = {
            Button(
                enabled = nombre.isNotBlank() && !viewModel.guardando.value,
                onClick = {
                    viewModel.guardarPunto(nombre, descripcion) {
                        Toast.makeText(context, "Punto guardado", Toast.LENGTH_SHORT).show()
                        onCerrar()
                    }
                }
            ) {
                Text(if (viewModel.guardando.value) "Guardando…" else "Guardar")
            }
        },
        dismissButton = {
            TextButton(onClick = onCerrar) { Text("Cancelar") }
        }
    )
}

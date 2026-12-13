package com.example.gasolineras.components

import android.content.ActivityNotFoundException
import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Streetview
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import com.example.gasolineras.data.Coordenadas
import com.example.gasolineras.presentation.urlPanorama

// Botón que abre Google Street View del lugar en la app de Google Maps (o en el navegador).
@Composable
fun BotonStreetView(lugar: Coordenadas, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    OutlinedButton(
        onClick = {
            val url = urlPanorama(lugar)
            try {
                context.startActivity(Intent(Intent.ACTION_VIEW, url.toUri()))
            } catch (e: ActivityNotFoundException) {
                Toast.makeText(
                    context,
                    "Instala Google Maps o un navegador para ver Street View",
                    Toast.LENGTH_LONG
                ).show()
            }
        },
        modifier = modifier.fillMaxWidth()
    ) {
        Icon(Icons.Default.Streetview, contentDescription = null)
        Spacer(modifier = Modifier.width(8.dp))
        Text("Ver en Street View")
    }
}

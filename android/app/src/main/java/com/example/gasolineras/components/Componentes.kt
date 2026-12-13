package com.example.gasolineras.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.graphics.toColorInt
import coil.compose.AsyncImage
import com.example.gasolineras.data.Gasolinera
import com.example.gasolineras.data.Marca
import com.example.gasolineras.data.urlCompleta
import com.example.gasolineras.presentation.formatearDistancia
import com.example.gasolineras.presentation.iniciales
import com.example.gasolineras.presentation.textoMarca

const val COLOR_SIN_MARCA = "#607D8B"

// Logo de la marca; mientras no exista el archivo, un círculo con su color e iniciales
@Composable
fun LogoMarca(marca: Marca?, tamano: Dp = 44.dp) {
    if (marca?.logoUrl != null) {
        AsyncImage(
            model = urlCompleta(marca.logoUrl),
            contentDescription = "Logo de ${marca.nombre}",
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .size(tamano)
                .clip(CircleShape)
                .background(Color.White)
                .padding(tamano * 0.1f)
        )
    } else {
        Box(
            modifier = Modifier
                .size(tamano)
                .background(Color((marca?.color ?: COLOR_SIN_MARCA).toColorInt()), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            val letra = (tamano.value * 0.36f).sp
            Text(
                text = iniciales(marca?.nombre),
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = letra,
                lineHeight = letra
            )
        }
    }
}

@Composable
fun FilaGasolinera(gasolinera: Gasolinera, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        LogoMarca(gasolinera.marca)
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = textoMarca(gasolinera),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = gasolinera.nombre,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        gasolinera.distanciaMetros?.let {
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = formatearDistancia(it),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}

@Composable
fun Cargando(texto: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(20.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        CircularProgressIndicator(modifier = Modifier.size(24.dp), strokeWidth = 3.dp)
        Spacer(modifier = Modifier.width(12.dp))
        Text(texto)
    }
}

@Composable
fun MensajeError(mensaje: String, onReintentar: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = mensaje,
            color = MaterialTheme.colorScheme.error,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(8.dp))
        Button(onClick = onReintentar) { Text("Reintentar") }
    }
}

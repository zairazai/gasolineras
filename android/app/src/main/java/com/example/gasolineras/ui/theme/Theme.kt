package com.example.gasolineras.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val Colores = lightColorScheme(
    primary = AzulPetroleo,
    onPrimary = Blanco,
    primaryContainer = AzulClaro,
    onPrimaryContainer = AzulPetroleo,
    secondary = AzulPetroleo,
    onSecondary = Blanco,
    secondaryContainer = AzulClaro,
    onSecondaryContainer = AzulPetroleo,
    tertiary = Ambar,
    onTertiary = Tinta,
    tertiaryContainer = AmbarClaro,
    onTertiaryContainer = Tinta,
    background = Fondo,
    onBackground = Tinta,
    surface = Fondo,
    onSurface = Tinta,
    onSurfaceVariant = GrisTexto,
    surfaceContainer = Blanco,
    surfaceContainerLow = Blanco,
    surfaceContainerHigh = Blanco,
    surfaceContainerHighest = Blanco
)

@Composable
fun GasolinerasTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = Colores, content = content)
}

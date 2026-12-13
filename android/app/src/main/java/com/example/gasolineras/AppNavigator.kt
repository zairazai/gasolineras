package com.example.gasolineras

import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocalGasStation
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.gasolineras.presentation.*

private data class Seccion(val ruta: String, val titulo: String, val icono: ImageVector)

private val SECCIONES = listOf(
    Seccion("mapa", "Mapa", Icons.Default.Map),
    Seccion("gasolineras", "Gasolineras", Icons.Default.LocalGasStation),
    Seccion("guardados", "Guardados", Icons.Default.Star)
)

@Composable
fun AppNavigation(viewModel: GasolinerasViewModel) {
    val navController = rememberNavController()
    val entrada by navController.currentBackStackEntryAsState()
    val rutaActual = entrada?.destination?.route

    // El mapa siempre queda al fondo; así "atrás" regresa a él
    fun irASeccion(ruta: String) {
        navController.navigate(ruta) {
            popUpTo("mapa") { inclusive = ruta == "mapa" }
            launchSingleTop = true
        }
    }

    Scaffold(
        bottomBar = {
            NavigationBar {
                SECCIONES.forEach { seccion ->
                    NavigationBarItem(
                        selected = rutaActual == seccion.ruta,
                        onClick = { if (rutaActual != seccion.ruta) irASeccion(seccion.ruta) },
                        icon = { Icon(seccion.icono, contentDescription = null) },
                        label = { Text(seccion.titulo) }
                    )
                }
            }
        }
    ) { margen ->
        NavHost(
            navController = navController,
            startDestination = "mapa",
            modifier = Modifier
                .padding(margen)
                .consumeWindowInsets(margen)
        ) {
            composable("mapa") {
                MapaScreen(viewModel) { id -> navController.navigate("detalle/$id") }
            }
            composable("gasolineras") {
                ListaScreen(viewModel) { id -> navController.navigate("detalle/$id") }
            }
            composable("guardados") {
                GuardadosScreen(viewModel) { irASeccion("mapa") }
            }
            composable(
                route = "detalle/{id}",
                arguments = listOf(navArgument("id") { type = NavType.IntType })
            ) { backStackEntry ->
                DetalleScreen(
                    viewModel = viewModel,
                    id = backStackEntry.arguments?.getInt("id") ?: 0,
                    onVerEnMapa = { irASeccion("mapa") },
                    onBack = { navController.popBackStack() }
                )
            }
        }
    }
}

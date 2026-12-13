package com.example.gasolineras

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.example.gasolineras.presentation.GasolinerasViewModel
import com.example.gasolineras.ui.theme.GasolinerasTheme
import org.osmdroid.config.Configuration

class MainActivity : ComponentActivity() {

    private val viewModel: GasolinerasViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // OpenStreetMap pide que cada app se identifique (práctica 14)
        Configuration.getInstance().load(
            applicationContext,
            applicationContext.getSharedPreferences("osmdroid", MODE_PRIVATE)
        )
        Configuration.getInstance().userAgentValue =
            "${BuildConfig.APPLICATION_ID}/${BuildConfig.VERSION_NAME}"

        enableEdgeToEdge()
        setContent {
            GasolinerasTheme {
                AppNavigation(viewModel)
            }
        }
    }
}

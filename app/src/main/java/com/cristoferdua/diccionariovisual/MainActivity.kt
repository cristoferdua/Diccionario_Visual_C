package com.cristoferdua.diccionariovisual

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.cristoferdua.diccionariovisual.ui.AppViewModel
import com.cristoferdua.diccionariovisual.ui.DiccionarioVisualApp
import com.cristoferdua.diccionariovisual.ui.theme.DiccionarioTheme
import com.cristoferdua.diccionariovisual.ui.theme.esTemaOscuro

class MainActivity : ComponentActivity() {

    private val viewModel: AppViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
        )
        setContent {
            val estado by viewModel.uiState.collectAsStateWithLifecycle()
            val oscuro = esTemaOscuro(estado.modoTema)

            LaunchedEffect(oscuro) {
                enableEdgeToEdge(
                    statusBarStyle = if (oscuro) {
                        SystemBarStyle.dark(Color.TRANSPARENT)
                    } else {
                        SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
                    },
                    navigationBarStyle = if (oscuro) {
                        SystemBarStyle.dark(Color.TRANSPARENT)
                    } else {
                        SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
                    },
                )
            }

            DiccionarioTheme(darkTheme = oscuro) {
                DiccionarioVisualApp(viewModel = viewModel)
            }
        }
    }

    override fun onStop() {
        super.onStop()
        viewModel.detenerAudio()
    }
}

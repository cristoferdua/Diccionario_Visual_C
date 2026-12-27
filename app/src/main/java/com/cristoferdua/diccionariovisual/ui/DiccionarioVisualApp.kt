package com.cristoferdua.diccionariovisual.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.cristoferdua.diccionariovisual.ui.screens.AjustesScreen
import com.cristoferdua.diccionariovisual.ui.screens.BuscarScreen
import com.cristoferdua.diccionariovisual.ui.screens.CategoriaScreen
import com.cristoferdua.diccionariovisual.ui.screens.CreditosScreen
import com.cristoferdua.diccionariovisual.ui.screens.FavoritosScreen
import com.cristoferdua.diccionariovisual.ui.screens.InicioScreen
import com.cristoferdua.diccionariovisual.ui.screens.JuegoScreen
import com.cristoferdua.diccionariovisual.ui.screens.PalabraScreen

object Rutas {
    const val INICIO = "inicio"
    const val JUEGO = "juego"
    const val BUSCAR = "buscar"
    const val FAVORITOS = "favoritos"
    const val AJUSTES = "ajustes"
    const val CREDITOS = "creditos"

    const val CATEGORIA = "categoria/{categoriaId}"
    const val PALABRA = "palabra/{palabraId}"

    fun categoria(id: String): String = "categoria/$id"
    fun palabra(id: String): String = "palabra/$id"
}

@Composable
fun DiccionarioVisualApp(viewModel: AppViewModel) {
    val estado by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(estado.mensaje) {
        val texto = estado.mensaje ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(
            message = texto,
            duration = SnackbarDuration.Short,
        )
        viewModel.consumirMensaje()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        val lexicon = estado.lexicon
        when {
            estado.cargando -> PantallaCargando()

            estado.error != null || lexicon == null -> PantallaError(
                detalle = estado.error,
                onReintentar = viewModel::cargarContenido,
            )

            else -> {
                val navController = rememberNavController()
                NavHost(
                    navController = navController,
                    startDestination = Rutas.INICIO,
                    modifier = Modifier.fillMaxSize(),
                ) {
                    composable(Rutas.INICIO) {
                        InicioScreen(
                            estado = estado,
                            onAbrirCategoria = { id -> navController.navigate(Rutas.categoria(id)) },
                            onAbrirJuego = { navController.navigate(Rutas.JUEGO) },
                            onAbrirBuscar = { navController.navigate(Rutas.BUSCAR) },
                            onAbrirFavoritos = { navController.navigate(Rutas.FAVORITOS) },
                            onAbrirAjustes = { navController.navigate(Rutas.AJUSTES) },
                        )
                    }

                    composable(
                        route = Rutas.CATEGORIA,
                        arguments = listOf(navArgument("categoriaId") { type = NavType.StringType }),
                    ) { entrada ->
                        val categoriaId = entrada.arguments?.getString("categoriaId").orEmpty()
                        CategoriaScreen(
                            lexicon = lexicon,
                            categoriaId = categoriaId,
                            onVolver = { navController.popBackStack() },
                            onAbrirPalabra = { id -> navController.navigate(Rutas.palabra(id)) },
                        )
                    }

                    composable(
                        route = Rutas.PALABRA,
                        arguments = listOf(navArgument("palabraId") { type = NavType.StringType }),
                    ) { entrada ->
                        val palabraId = entrada.arguments?.getString("palabraId").orEmpty()
                        PalabraScreen(
                            lexicon = lexicon,
                            palabraId = palabraId,
                            esFavorita = palabraId in estado.favoritos,
                            onVolver = { navController.popBackStack() },
                            onAlternarFavorito = { viewModel.alternarFavorito(palabraId) },
                            onMarcarVista = { viewModel.marcarVista(palabraId) },
                            onReproducir = { ruta, etiqueta -> viewModel.reproducir(ruta, etiqueta) },
                            onAbrirPalabra = { otraId -> navController.navigate(Rutas.palabra(otraId)) },
                            onDetenerAudio = viewModel::detenerAudio,
                        )
                    }

                    composable(Rutas.JUEGO) {
                        JuegoScreen(
                            lexicon = lexicon,
                            sonidoActivo = estado.sonidoActivo,
                            onVolver = { navController.popBackStack() },
                            onReproducir = { ruta, etiqueta -> viewModel.reproducir(ruta, etiqueta) },
                            onDetenerAudio = viewModel::detenerAudio,
                        )
                    }

                    composable(Rutas.BUSCAR) {
                        BuscarScreen(
                            lexicon = lexicon,
                            favoritos = estado.favoritos,
                            onVolver = { navController.popBackStack() },
                            onAbrirPalabra = { id -> navController.navigate(Rutas.palabra(id)) },
                            onAlternarFavorito = viewModel::alternarFavorito,
                        )
                    }

                    composable(Rutas.FAVORITOS) {
                        FavoritosScreen(
                            lexicon = lexicon,
                            favoritos = estado.favoritos,
                            onVolver = { navController.popBackStack() },
                            onAbrirPalabra = { id -> navController.navigate(Rutas.palabra(id)) },
                            onAlternarFavorito = viewModel::alternarFavorito,
                            onExplorar = {
                                navController.navigate(Rutas.INICIO) {
                                    popUpTo(Rutas.INICIO) { inclusive = true }
                                    launchSingleTop = true
                                }
                            },
                        )
                    }

                    composable(Rutas.AJUSTES) {
                        AjustesScreen(
                            estado = estado,
                            onVolver = { navController.popBackStack() },
                            onCambiarSonido = viewModel::cambiarSonido,
                            onReiniciarProgreso = viewModel::reiniciarProgreso,
                            onAbrirCreditos = { navController.navigate(Rutas.CREDITOS) },
                        )
                    }

                    composable(Rutas.CREDITOS) {
                        CreditosScreen(onVolver = { navController.popBackStack() })
                    }
                }
            }
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(16.dp),
        ) { datos ->
            Snackbar(
                snackbarData = datos,
                shape = RoundedCornerShape(16.dp),
            )
        }
    }
}

@Composable
private fun PantallaCargando() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .windowInsetsPadding(WindowInsets.safeDrawing),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        CircularProgressIndicator(
            color = MaterialTheme.colorScheme.primary,
            strokeWidth = 4.dp,
        )
        Spacer(Modifier.height(18.dp))
        Text(
            text = "Cargando diccionario…",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun PantallaError(detalle: String?, onReintentar: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Box(
            modifier = Modifier
                .size(84.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.errorContainer),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.Filled.Info,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.error,
                modifier = Modifier.size(40.dp),
            )
        }
        Spacer(Modifier.height(18.dp))
        Text(
            text = "No se pudo abrir el diccionario",
            style = MaterialTheme.typography.headlineSmall,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = "Revisa que la instalación esté completa e inténtalo de nuevo.",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
        if (!detalle.isNullOrBlank()) {
            Spacer(Modifier.height(10.dp))
            Text(
                text = "Detalle: $detalle",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
        }
        Spacer(Modifier.height(22.dp))
        Button(onClick = onReintentar) {
            Text("Reintentar")
        }
    }
}

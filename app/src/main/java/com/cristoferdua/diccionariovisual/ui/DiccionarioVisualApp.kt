package com.cristoferdua.diccionariovisual.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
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
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.cristoferdua.diccionariovisual.data.ModoTema
import com.cristoferdua.diccionariovisual.ui.components.BarraNavegacionInferior
import com.cristoferdua.diccionariovisual.ui.components.CieloAnimado
import com.cristoferdua.diccionariovisual.ui.components.DestinoNavegacion
import com.cristoferdua.diccionariovisual.ui.screens.AjustesScreen
import com.cristoferdua.diccionariovisual.ui.screens.BuscarScreen
import com.cristoferdua.diccionariovisual.ui.screens.CategoriaScreen
import com.cristoferdua.diccionariovisual.ui.screens.CreditosScreen
import com.cristoferdua.diccionariovisual.ui.screens.DiccionarioScreen
import com.cristoferdua.diccionariovisual.ui.screens.FavoritosScreen
import com.cristoferdua.diccionariovisual.ui.screens.InicioScreen
import com.cristoferdua.diccionariovisual.ui.screens.JuegoIntrusoScreen
import com.cristoferdua.diccionariovisual.ui.screens.JuegoMemoriaScreen
import com.cristoferdua.diccionariovisual.ui.screens.JuegoScreen
import com.cristoferdua.diccionariovisual.ui.screens.JuegoVisualScreen
import com.cristoferdua.diccionariovisual.ui.screens.JuegosScreen
import com.cristoferdua.diccionariovisual.ui.screens.PalabraScreen
import com.cristoferdua.diccionariovisual.ui.theme.esTemaOscuro

object Rutas {
    const val INICIO = "inicio"
    const val DICCIONARIO = "diccionario"
    const val JUEGOS = "juegos"
    const val AJUSTES = "ajustes"
    const val JUEGO = "juego"
    const val JUEGO_VISUAL = "juego_visual"
    const val JUEGO_MEMORIA = "juego_memoria"
    const val JUEGO_INTRUSO = "juego_intruso"
    const val BUSCAR = "buscar"
    const val FAVORITOS = "favoritos"
    const val CREDITOS = "creditos"

    const val CATEGORIA = "categoria/{categoriaId}"
    const val PALABRA = "palabra/{palabraId}"

    fun categoria(id: String): String = "categoria/$id"
    fun palabra(id: String): String = "palabra/$id"

    /** Rutas que muestran la barra inferior de navegación. */
    val PESTANAS = setOf(INICIO, DICCIONARIO, JUEGOS, AJUSTES)
}

private val DestinosInferiores = listOf(
    DestinoNavegacion(Rutas.INICIO, "Inicio", Icons.Filled.Home),
    DestinoNavegacion(Rutas.DICCIONARIO, "Diccionario", Icons.Filled.MenuBook),
    DestinoNavegacion(Rutas.JUEGOS, "Juegos", Icons.Filled.SportsEsports),
    DestinoNavegacion(Rutas.AJUSTES, "Ajustes", Icons.Filled.Settings),
)

@Composable
fun DiccionarioVisualApp(viewModel: AppViewModel) {
    val estado by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val navController = rememberNavController()
    val entradaActual by navController.currentBackStackEntryAsState()
    val rutaActual = entradaActual?.destination?.route
    val mostrarBarra = rutaActual in Rutas.PESTANAS
    val noche = esTemaOscuro(estado.modoTema)

    LaunchedEffect(estado.mensaje) {
        val texto = estado.mensaje ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(
            message = texto,
            duration = SnackbarDuration.Short,
        )
        viewModel.consumirMensaje()
    }

    fun navegarPestana(ruta: String) {
        navController.navigate(ruta) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        // Fondo animado global: sol y nubes de día, luna y estrellas de noche.
        CieloAnimado(
            noche = noche,
            modifier = Modifier.fillMaxSize(),
        )

        val lexicon = estado.lexicon
        when {
            estado.cargando -> PantallaCargando()

            estado.error != null || lexicon == null -> PantallaError(
                detalle = estado.error,
                onReintentar = viewModel::cargarContenido,
            )

            else -> {
                Box(modifier = Modifier.fillMaxSize()) {
                    NavHost(
                        navController = navController,
                        startDestination = Rutas.INICIO,
                        modifier = Modifier.fillMaxSize(),
                        enterTransition = {
                            fadeIn(animationSpec = tween(260)) +
                                slideInVertically(
                                    animationSpec = tween(320),
                                    initialOffsetY = { it / 28 },
                                )
                        },
                        exitTransition = {
                            fadeOut(animationSpec = tween(180))
                        },
                        popEnterTransition = {
                            fadeIn(animationSpec = tween(260))
                        },
                        popExitTransition = {
                            fadeOut(animationSpec = tween(180)) +
                                slideOutVertically(
                                    animationSpec = tween(220),
                                    targetOffsetY = { it / 28 },
                                )
                        },
                    ) {
                        composable(Rutas.INICIO) {
                            InicioScreen(
                                estado = estado,
                                onAbrirCategoria = { id -> navController.navigate(Rutas.categoria(id)) },
                                onAbrirDiccionario = { navegarPestana(Rutas.DICCIONARIO) },
                                onAbrirJuegos = { navegarPestana(Rutas.JUEGOS) },
                                onAbrirBuscar = { navController.navigate(Rutas.BUSCAR) },
                                onAbrirFavoritos = { navController.navigate(Rutas.FAVORITOS) },
                                onAlternarTema = {
                                    viewModel.cambiarTema(
                                        if (noche) ModoTema.CLARO else ModoTema.OSCURO,
                                    )
                                },
                            )
                        }

                        composable(Rutas.DICCIONARIO) {
                            DiccionarioScreen(
                                estado = estado,
                                onAbrirCategoria = { id -> navController.navigate(Rutas.categoria(id)) },
                                onAbrirBuscar = { navController.navigate(Rutas.BUSCAR) },
                                onAbrirFavoritos = { navController.navigate(Rutas.FAVORITOS) },
                            )
                        }

                        composable(Rutas.JUEGOS) {
                            JuegosScreen(
                                onAbrirEscucha = { navController.navigate(Rutas.JUEGO) },
                                onAbrirAdivina = { navController.navigate(Rutas.JUEGO_VISUAL) },
                                onAbrirMemoria = { navController.navigate(Rutas.JUEGO_MEMORIA) },
                                onAbrirIntruso = { navController.navigate(Rutas.JUEGO_INTRUSO) },
                            )
                        }

                        composable(Rutas.AJUSTES) {
                            AjustesScreen(
                                estado = estado,
                                onCambiarSonido = viewModel::cambiarSonido,
                                onCambiarTema = viewModel::cambiarTema,
                                onReiniciarProgreso = viewModel::reiniciarProgreso,
                                onAbrirCreditos = { navController.navigate(Rutas.CREDITOS) },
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

                        composable(Rutas.JUEGO_VISUAL) {
                            JuegoVisualScreen(
                                lexicon = lexicon,
                                sonidoActivo = estado.sonidoActivo,
                                onVolver = { navController.popBackStack() },
                                onReproducir = { ruta, etiqueta -> viewModel.reproducir(ruta, etiqueta) },
                                onDetenerAudio = viewModel::detenerAudio,
                            )
                        }

                        composable(Rutas.JUEGO_MEMORIA) {
                            JuegoMemoriaScreen(
                                lexicon = lexicon,
                                sonidoActivo = estado.sonidoActivo,
                                onVolver = { navController.popBackStack() },
                                onReproducir = { ruta, etiqueta -> viewModel.reproducir(ruta, etiqueta) },
                                onDetenerAudio = viewModel::detenerAudio,
                            )
                        }

                        composable(Rutas.JUEGO_INTRUSO) {
                            JuegoIntrusoScreen(
                                lexicon = lexicon,
                                onVolver = { navController.popBackStack() },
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
                                onExplorar = { navegarPestana(Rutas.DICCIONARIO) },
                            )
                        }

                        composable(Rutas.CREDITOS) {
                            CreditosScreen(onVolver = { navController.popBackStack() })
                        }
                    }

                    AnimatedVisibility(
                        visible = mostrarBarra,
                        enter = fadeIn(tween(220)) + slideInVertically(tween(280)) { it },
                        exit = fadeOut(tween(160)) + slideOutVertically(tween(220)) { it },
                        modifier = Modifier.align(Alignment.BottomCenter),
                    ) {
                        BarraNavegacionInferior(
                            actual = rutaActual,
                            destinos = DestinosInferiores,
                            onNavegar = { ruta -> navegarPestana(ruta) },
                        )
                    }
                }
            }
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(horizontal = 16.dp)
                .padding(bottom = if (mostrarBarra) 100.dp else 16.dp),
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
            .windowInsetsPadding(WindowInsets.safeDrawing),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Surface(
            shape = CircleShape,
            color = MaterialTheme.colorScheme.surface,
            shadowElevation = 4.dp,
        ) {
            Column(
                modifier = Modifier.padding(28.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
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
    }
}

@Composable
private fun PantallaError(detalle: String?, onReintentar: () -> Unit) {
    Surface(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(28.dp),
        shape = RoundedCornerShape(30.dp),
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
        shadowElevation = 4.dp,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Surface(
                modifier = Modifier.size(84.dp),
                shape = CircleShape,
                color = MaterialTheme.colorScheme.errorContainer,
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Filled.Info,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.error,
                        modifier = Modifier.size(40.dp),
                    )
                }
            }
            Spacer(Modifier.height(18.dp))
            Text(
                text = "No se pudo abrir el diccionario",
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface,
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
}

package com.cristoferdua.diccionariovisual.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.cristoferdua.diccionariovisual.data.Idioma
import com.cristoferdua.diccionariovisual.data.Lexicon
import com.cristoferdua.diccionariovisual.data.Palabra
import com.cristoferdua.diccionariovisual.data.audio
import com.cristoferdua.diccionariovisual.data.categoriaPorId
import com.cristoferdua.diccionariovisual.domain.MemoriaGenerator
import com.cristoferdua.diccionariovisual.ui.components.BarraSuperior
import com.cristoferdua.diccionariovisual.ui.components.ImagenAsset
import com.cristoferdua.diccionariovisual.ui.theme.colorDesdeHex
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private data class CartaMemoriaUi(
    val clave: String,
    val palabra: Palabra,
    val bocaArriba: Boolean = false,
    val emparejada: Boolean = false,
)

/**
 * Minijuego de memoria: 4 parejas de imágenes (8 cartas). Al encontrar una
 * pareja se reproduce su audio en español (si el sonido está activo).
 */
@Composable
fun JuegoMemoriaScreen(
    lexicon: Lexicon,
    sonidoActivo: Boolean,
    onVolver: () -> Unit,
    onReproducir: (rutaAudio: String, etiqueta: String) -> Unit,
    onDetenerAudio: () -> Unit,
) {
    val alcance = rememberCoroutineScope()
    var cartas by remember { mutableStateOf<List<CartaMemoriaUi>>(emptyList()) }
    var intentos by remember { mutableIntStateOf(0) }
    var parejas by remember { mutableIntStateOf(0) }
    var totalParejas by remember { mutableIntStateOf(4) }
    var bloqueado by remember { mutableStateOf(false) }
    var completado by remember { mutableStateOf(false) }
    var partidaId by remember { mutableIntStateOf(0) }

    fun nuevaPartida() {
        val seleccion = MemoriaGenerator.palabrasParaTablero(
            todas = lexicon.palabras,
            cantidadParejas = 4,
        ) ?: emptyList()
        partidaId += 1
        bloqueado = false
        completado = false
        intentos = 0
        parejas = 0
        totalParejas = seleccion.size
        cartas = seleccion.flatMap { palabra ->
            listOf(
                CartaMemoriaUi(clave = "${palabra.id}_a", palabra = palabra),
                CartaMemoriaUi(clave = "${palabra.id}_b", palabra = palabra),
            )
        }.shuffled()
    }

    LaunchedEffect(Unit) {
        nuevaPartida()
    }

    DisposableEffect(Unit) {
        onDispose { onDetenerAudio() }
    }

    fun girar(carta: CartaMemoriaUi) {
        if (bloqueado || completado || carta.bocaArriba || carta.emparejada) return
        val idActual = partidaId
        val abiertas = cartas.filter { it.bocaArriba && !it.emparejada }
        cartas = cartas.map { if (it.clave == carta.clave) it.copy(bocaArriba = true) else it }
        if (abiertas.size == 1) {
            val primera = abiertas.first()
            intentos += 1
            bloqueado = true
            if (primera.palabra.id == carta.palabra.id) {
                alcance.launch {
                    delay(280)
                    if (partidaId != idActual) return@launch
                    cartas = cartas.map {
                        if (it.palabra.id == carta.palabra.id) {
                            it.copy(emparejada = true, bocaArriba = true)
                        } else {
                            it
                        }
                    }
                    parejas += 1
                    bloqueado = false
                    if (sonidoActivo) {
                        onReproducir(
                            carta.palabra.audio(Idioma.ES),
                            "${carta.palabra.es} en español",
                        )
                    }
                    if (parejas >= totalParejas) {
                        delay(300)
                        if (partidaId == idActual) completado = true
                    }
                }
            } else {
                alcance.launch {
                    delay(850)
                    if (partidaId != idActual) return@launch
                    cartas = cartas.map {
                        if (it.bocaArriba && !it.emparejada) it.copy(bocaArriba = false) else it
                    }
                    bloqueado = false
                }
            }
        }
    }

    Scaffold(
        containerColor = Color.Transparent,
        topBar = { BarraSuperior(titulo = "Memoria", onVolver = onVolver) },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
                .padding(bottom = 28.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)),
                    shadowElevation = 1.dp,
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = Icons.Filled.AutoAwesome,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(Modifier.size(6.dp))
                        Text(
                            text = "Parejas: $parejas / $totalParejas",
                            style = MaterialTheme.typography.labelLarge,
                        )
                    }
                }
                Surface(
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.85f),
                ) {
                    Text(
                        text = "Intentos: $intentos",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    )
                }
            }

            Spacer(Modifier.height(10.dp))

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 2.dp,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)),
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.tertiaryContainer),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Filled.AutoAwesome,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onTertiaryContainer,
                            modifier = Modifier.size(24.dp),
                        )
                    }
                    Spacer(Modifier.size(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (completado) "¡Juego completado!" else "Encuentra las parejas",
                            style = MaterialTheme.typography.titleMedium,
                        )
                        Text(
                            text = if (completado) {
                                "Encontraste las $totalParejas parejas en $intentos intentos."
                            } else {
                                "Toca una carta, memoriza su imagen y busca su par."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }

            Spacer(Modifier.height(14.dp))

            if (cartas.isEmpty()) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(26.dp),
                    color = MaterialTheme.colorScheme.surface,
                    shadowElevation = 2.dp,
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Text("Juego no disponible", style = MaterialTheme.typography.titleLarge)
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "No hay suficientes palabras con imagen para formar las parejas. Revisa el contenido e inténtalo de nuevo.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            } else {
                BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                    val columnas = if (maxWidth < 400.dp) 2 else 4
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        cartas.chunked(columnas).forEach { fila ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                fila.forEach { carta ->
                                    val acento = colorDesdeHex(
                                        lexicon.categoriaPorId(carta.palabra.categoria)?.color ?: "#8B5CF6",
                                    )
                                    CartaMemoria(
                                        carta = carta,
                                        acento = acento,
                                        ancha = columnas == 2,
                                        onClick = { girar(carta) },
                                        modifier = Modifier.weight(1f),
                                    )
                                }
                                repeat(columnas - fila.size) {
                                    Spacer(Modifier.weight(1f))
                                }
                            }
                        }
                    }
                }
            }

            AnimatedVisibility(visible = completado) {
                Column {
                    Spacer(Modifier.height(16.dp))
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(28.dp),
                        color = MaterialTheme.colorScheme.primaryContainer,
                        shadowElevation = 2.dp,
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(60.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primary),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.AutoAwesome,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onPrimary,
                                    modifier = Modifier.size(32.dp),
                                )
                            }
                            Spacer(Modifier.height(10.dp))
                            Text(
                                text = "¡Excelente memoria!",
                                style = MaterialTheme.typography.headlineSmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                textAlign = TextAlign.Center,
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = "Encontraste las $totalParejas parejas en $intentos intentos.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f),
                                textAlign = TextAlign.Center,
                            )
                            Spacer(Modifier.height(14.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Button(
                                    onClick = { nuevaPartida() },
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp),
                                    shape = RoundedCornerShape(16.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Refresh,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp),
                                    )
                                    Spacer(Modifier.size(6.dp))
                                    Text("Otra vez")
                                }
                                OutlinedButton(
                                    onClick = onVolver,
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp),
                                    shape = RoundedCornerShape(16.dp),
                                ) {
                                    Text("Volver")
                                }
                            }
                        }
                    }
                }
            }

            if (!completado && cartas.isNotEmpty()) {
                Spacer(Modifier.height(16.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                ) {
                    OutlinedButton(
                        onClick = { nuevaPartida() },
                        enabled = !bloqueado,
                        shape = RoundedCornerShape(16.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Refresh,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(Modifier.size(6.dp))
                        Text("Mezclar cartas")
                    }
                }
            }
        }
    }
}

@Composable
private fun CartaMemoria(
    carta: CartaMemoriaUi,
    acento: Color,
    ancha: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val descubierta = carta.bocaArriba || carta.emparejada
    val base = modifier
        .aspectRatio(if (ancha) 1.08f else 0.8f)
        .clip(RoundedCornerShape(20.dp))
    val modificadorCarta = if (!descubierta) {
        base.semantics { contentDescription = "Carta boca abajo, toca para girar" }
    } else {
        base
    }

    Surface(
        modifier = modificadorCarta.clickable(
            enabled = !descubierta,
            onClickLabel = "Girar carta",
            onClick = onClick,
        ),
        shape = RoundedCornerShape(20.dp),
        color = if (descubierta) MaterialTheme.colorScheme.surface else Color.Transparent,
        border = BorderStroke(
            width = 2.dp,
            color = when {
                carta.emparejada -> MaterialTheme.colorScheme.primary
                descubierta -> acento.copy(alpha = 0.6f)
                else -> Color.Transparent
            },
        ),
        shadowElevation = if (descubierta) 3.dp else 2.dp,
    ) {
        Crossfade(
            targetState = descubierta,
            animationSpec = tween(durationMillis = 240),
            label = "voltear-carta",
        ) { arriba ->
            if (arriba) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = if (ancha) 10.dp else 5.dp, vertical = if (ancha) 10.dp else 6.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        contentAlignment = Alignment.Center,
                    ) {
                        ImagenAsset(
                            ruta = carta.palabra.imagen,
                            contentDescription = null,
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(if (ancha) 6.dp else 2.dp),
                        )
                    }
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = carta.palabra.es,
                        style = if (ancha) {
                            MaterialTheme.typography.titleMedium
                        } else {
                            MaterialTheme.typography.labelMedium
                        },
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Center,
                    )
                    if (ancha) {
                        Text(
                            text = carta.palabra.en,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            textAlign = TextAlign.Center,
                        )
                    }
                }
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.linearGradient(
                                listOf(Color(0xFF6366F1), Color(0xFF8B5CF6), Color(0xFFEC4899)),
                            ),
                        )
                        .padding(8.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Filled.AutoAwesome,
                        contentDescription = null,
                        tint = Color.White.copy(alpha = 0.9f),
                        modifier = Modifier.size(if (ancha) 36.dp else 24.dp),
                    )
                }
            }
        }
    }
}

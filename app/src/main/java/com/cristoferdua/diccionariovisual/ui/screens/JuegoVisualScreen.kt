package com.cristoferdua.diccionariovisual.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.cristoferdua.diccionariovisual.data.Idioma
import com.cristoferdua.diccionariovisual.data.Lexicon
import com.cristoferdua.diccionariovisual.data.Palabra
import com.cristoferdua.diccionariovisual.data.audio
import com.cristoferdua.diccionariovisual.data.texto
import com.cristoferdua.diccionariovisual.domain.RondaVisual
import com.cristoferdua.diccionariovisual.domain.VisualQuizGenerator
import com.cristoferdua.diccionariovisual.ui.components.BarraSuperior
import com.cristoferdua.diccionariovisual.ui.components.ImagenAsset

/**
 * Minijuego "Adivina la palabra": se muestra una imagen y el niño elige
 * la palabra correcta entre cuatro opciones (español o inglés).
 */
@Composable
fun JuegoVisualScreen(
    lexicon: Lexicon,
    sonidoActivo: Boolean,
    onVolver: () -> Unit,
    onReproducir: (rutaAudio: String, etiqueta: String) -> Unit,
    onDetenerAudio: () -> Unit,
) {
    val idiomasConTexto = remember(lexicon.palabras) {
        VisualQuizGenerator.idiomasJugables(lexicon.palabras)
    }
    var idiomaNombre by rememberSaveable {
        mutableStateOf((idiomasConTexto.firstOrNull() ?: Idioma.ES).name)
    }
    val idioma = Idioma.entries.firstOrNull { it.name == idiomaNombre && it in idiomasConTexto }
        ?: idiomasConTexto.firstOrNull()
        ?: Idioma.ES

    var ronda by remember { mutableStateOf<RondaVisual?>(null) }
    var objetivoAnterior by remember { mutableStateOf<String?>(null) }
    var elegidaId by remember { mutableStateOf<String?>(null) }
    var acertada by remember { mutableStateOf(false) }
    var aciertos by remember { mutableIntStateOf(0) }
    var rondaNumero by remember { mutableIntStateOf(0) }

    fun nuevaRonda() {
        val nueva = VisualQuizGenerator.generarRonda(
            todas = lexicon.palabras,
            idioma = idioma,
            evitarId = objetivoAnterior,
        )
        if (nueva != null) {
            objetivoAnterior = nueva.objetivo.id
            ronda = nueva
            elegidaId = null
            acertada = false
            rondaNumero += 1
        } else {
            ronda = null
        }
    }

    LaunchedEffect(idiomaNombre, idiomasConTexto) {
        aciertos = 0
        rondaNumero = 0
        objetivoAnterior = null
        ronda = null
        elegidaId = null
        acertada = false
        nuevaRonda()
    }

    DisposableEffect(Unit) {
        onDispose { onDetenerAudio() }
    }

    Scaffold(
        containerColor = Color.Transparent,
        topBar = { BarraSuperior(titulo = "Adivina la palabra", onVolver = onVolver) },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
                .padding(bottom = 28.dp),
        ) {
            Text(
                text = "Idioma de las palabras",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.85f),
            )
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Idioma.entries.forEach { opcion ->
                    ChipIdiomaVisual(
                        texto = opcion.nombre,
                        seleccionado = idioma == opcion,
                        habilitado = opcion in idiomasConTexto,
                        onClick = { idiomaNombre = opcion.name },
                    )
                }
            }
            if (Idioma.QU !in idiomasConTexto) {
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "El quechua se habilitará cuando el vocabulario esté validado.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.8f),
                )
            }
            Spacer(Modifier.height(16.dp))

            val actual = ronda
            if (actual == null) {
                TarjetaMensajeVisual(
                    titulo = "Juego no disponible",
                    detalle = "No hay suficientes palabras con imagen y texto para formar una ronda. Revisa el contenido e inténtalo de nuevo.",
                )
            } else {
                val escalaImagen by animateFloatAsState(
                    targetValue = if (acertada) 1.06f else 1f,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = Spring.StiffnessLow,
                    ),
                    label = "escala-imagen",
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "Ronda $rondaNumero",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.85f),
                    )
                    Text(
                        text = "Aciertos: $aciertos",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
                Spacer(Modifier.height(8.dp))

                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(28.dp),
                    color = MaterialTheme.colorScheme.surface,
                    shadowElevation = 3.dp,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(220.dp)
                                .clip(RoundedCornerShape(24.dp))
                                .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)),
                            contentAlignment = Alignment.Center,
                        ) {
                            ImagenAsset(
                                ruta = actual.objetivo.imagen,
                                contentDescription = "Imagen de la palabra a adivinar",
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(18.dp)
                                    .graphicsLayer {
                                        scaleX = escalaImagen
                                        scaleY = escalaImagen
                                    },
                            )
                        }
                        Spacer(Modifier.height(14.dp))
                        Text(
                            text = if (acertada) {
                                "¡Muy bien!"
                            } else if (idioma == Idioma.ES) {
                                "¿Qué palabra es?"
                            } else {
                                "¿Cómo se dice en inglés?"
                            },
                            style = MaterialTheme.typography.headlineSmall,
                            textAlign = TextAlign.Center,
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = if (acertada) {
                                "${actual.objetivo.texto(idioma)} · ${actual.objetivo.es} · ${actual.objetivo.en}"
                            } else {
                                "Mira la imagen y toca la palabra correcta."
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                        )
                    }
                }

                Spacer(Modifier.height(14.dp))

                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    actual.opciones.chunked(2).forEachIndexed { indiceFila, fila ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            fila.forEachIndexed { indiceColumna, opcion ->
                                val indice = indiceFila * 2 + indiceColumna
                                val esElegida = elegidaId == opcion.id
                                val esCorrecta = acertada && opcion.id == actual.objetivo.id
                                val esIncorrecta = !acertada && esElegida && opcion.id != actual.objetivo.id
                                val fondo by animateColorAsState(
                                    targetValue = when {
                                        esCorrecta -> MaterialTheme.colorScheme.primaryContainer
                                        esIncorrecta -> MaterialTheme.colorScheme.errorContainer
                                        else -> MaterialTheme.colorScheme.surface
                                    },
                                    animationSpec = tween(220),
                                    label = "fondo-opcion",
                                )
                                val borde by animateColorAsState(
                                    targetValue = when {
                                        esCorrecta -> MaterialTheme.colorScheme.primary
                                        esIncorrecta -> MaterialTheme.colorScheme.error
                                        else -> MaterialTheme.colorScheme.outlineVariant
                                    },
                                    animationSpec = tween(220),
                                    label = "borde-opcion",
                                )
                                Surface(
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(22.dp),
                                    color = fondo,
                                    border = BorderStroke(2.dp, borde),
                                    shadowElevation = if (esCorrecta) 3.dp else 1.dp,
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .heightIn(min = 76.dp)
                                            .clickable(enabled = !acertada) {
                                                if (!acertada) {
                                                    elegidaId = opcion.id
                                                    if (opcion.id == actual.objetivo.id) {
                                                        acertada = true
                                                        aciertos += 1
                                                        if (sonidoActivo) {
                                                            onReproducir(
                                                                opcion.audio(idioma),
                                                                "${opcion.texto(idioma)} en ${idioma.nombre.lowercase()}",
                                                            )
                                                        }
                                                    }
                                                }
                                            }
                                            .padding(horizontal = 12.dp, vertical = 16.dp),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Text(
                                            text = opcion.es.takeIf { idioma == Idioma.ES } ?: opcion.texto(idioma),
                                            style = MaterialTheme.typography.titleLarge,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            textAlign = TextAlign.Center,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                        if (esCorrecta) {
                                            InsigniaOpcionVisual(
                                                icono = Icons.Filled.Check,
                                                descripcion = "Correcto",
                                                colorFondo = MaterialTheme.colorScheme.primary,
                                                colorIcono = MaterialTheme.colorScheme.onPrimary,
                                                modifier = Modifier.align(Alignment.TopEnd),
                                            )
                                        } else if (esIncorrecta) {
                                            InsigniaOpcionVisual(
                                                icono = Icons.Filled.Close,
                                                descripcion = "Inténtalo de nuevo",
                                                colorFondo = MaterialTheme.colorScheme.error,
                                                colorIcono = MaterialTheme.colorScheme.onError,
                                                modifier = Modifier.align(Alignment.TopEnd),
                                            )
                                        }
                                    }
                                }
                            }
                            if (fila.size == 1) {
                                Spacer(Modifier.weight(1f))
                            }
                        }
                    }
                }

                if (elegidaId != null && !acertada) {
                    Spacer(Modifier.height(12.dp))
                    Text(
                        text = "Casi… esa no es. ¡Inténtalo otra vez!",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.error,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }

                if (acertada) {
                    Spacer(Modifier.height(16.dp))
                    Button(
                        onClick = { nuevaRonda() },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp),
                        shape = RoundedCornerShape(18.dp),
                    ) {
                        Text("Siguiente palabra")
                        Spacer(Modifier.width(6.dp))
                        Icon(
                            imageVector = Icons.Filled.ArrowForward,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ChipIdiomaVisual(
    texto: String,
    seleccionado: Boolean,
    habilitado: Boolean,
    onClick: () -> Unit,
) {
    val colorFondo = when {
        seleccionado -> MaterialTheme.colorScheme.primary
        habilitado -> MaterialTheme.colorScheme.surface
        else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
    }
    val colorTexto = when {
        seleccionado -> MaterialTheme.colorScheme.onPrimary
        habilitado -> MaterialTheme.colorScheme.onSurface
        else -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
    }
    Surface(
        shape = RoundedCornerShape(50),
        color = colorFondo,
        border = if (!seleccionado) {
            BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        } else {
            null
        },
    ) {
        Row(
            modifier = Modifier
                .clickable(enabled = habilitado, onClick = onClick)
                .heightIn(min = 48.dp)
                .padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (seleccionado) {
                Icon(
                    imageVector = Icons.Filled.Check,
                    contentDescription = null,
                    tint = colorTexto,
                    modifier = Modifier.size(16.dp),
                )
                Spacer(Modifier.width(4.dp))
            }
            Text(
                text = texto,
                style = MaterialTheme.typography.labelLarge,
                color = colorTexto,
            )
        }
    }
}

@Composable
private fun InsigniaOpcionVisual(
    icono: androidx.compose.ui.graphics.vector.ImageVector,
    descripcion: String,
    colorFondo: Color,
    colorIcono: Color,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .size(28.dp)
            .clip(CircleShape)
            .background(colorFondo),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icono,
            contentDescription = descripcion,
            tint = colorIcono,
            modifier = Modifier.size(17.dp),
        )
    }
}

@Composable
private fun TarjetaMensajeVisual(titulo: String, detalle: String) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(26.dp),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 2.dp,
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Text(text = titulo, style = MaterialTheme.typography.titleLarge)
            Spacer(Modifier.height(6.dp))
            Text(
                text = detalle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

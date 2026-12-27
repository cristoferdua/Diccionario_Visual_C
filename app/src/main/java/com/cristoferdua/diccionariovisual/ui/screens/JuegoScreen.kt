package com.cristoferdua.diccionariovisual.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.PlayArrow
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.cristoferdua.diccionariovisual.data.Idioma
import com.cristoferdua.diccionariovisual.data.Lexicon
import com.cristoferdua.diccionariovisual.data.audio
import com.cristoferdua.diccionariovisual.data.texto
import com.cristoferdua.diccionariovisual.domain.QuizGenerator
import com.cristoferdua.diccionariovisual.domain.RondaQuiz
import com.cristoferdua.diccionariovisual.ui.components.BarraSuperior
import com.cristoferdua.diccionariovisual.ui.components.ImagenAsset

@Composable
fun JuegoScreen(
    lexicon: Lexicon,
    sonidoActivo: Boolean,
    onVolver: () -> Unit,
    onReproducir: (rutaAudio: String, etiqueta: String) -> Unit,
    onDetenerAudio: () -> Unit,
) {
    val idiomasConAudio = remember(lexicon.palabras) {
        QuizGenerator.idiomasJugables(lexicon.palabras)
    }
    var idiomaNombre by rememberSaveable {
        mutableStateOf((idiomasConAudio.firstOrNull() ?: Idioma.ES).name)
    }
    val idioma = Idioma.entries.firstOrNull { it.name == idiomaNombre && it in idiomasConAudio }
        ?: idiomasConAudio.firstOrNull()
        ?: Idioma.ES

    var ronda by remember { mutableStateOf<RondaQuiz?>(null) }
    var objetivoAnterior by remember { mutableStateOf<String?>(null) }
    var elegidaId by remember { mutableStateOf<String?>(null) }
    var acertada by remember { mutableStateOf(false) }
    var aciertos by remember { mutableIntStateOf(0) }
    var rondaNumero by remember { mutableIntStateOf(0) }
    var rondaKey by remember { mutableIntStateOf(0) }

    fun nuevaRonda() {
        if (idiomasConAudio.isEmpty()) return
        val nueva = QuizGenerator.generarRonda(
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
            rondaKey += 1
        } else {
            ronda = null
        }
    }

    LaunchedEffect(idiomaNombre, idiomasConAudio) {
        aciertos = 0
        rondaNumero = 0
        objetivoAnterior = null
        ronda = null
        elegidaId = null
        acertada = false
        nuevaRonda()
    }

    // Lee en voz alta la palabra objetivo al comenzar cada ronda.
    LaunchedEffect(rondaKey) {
        val actual = ronda ?: return@LaunchedEffect
        if (sonidoActivo) {
            onReproducir(
                actual.objetivo.audio(idioma),
                "${actual.objetivo.texto(idioma)} en ${idioma.nombre.lowercase()}",
            )
        }
    }

    DisposableEffect(Unit) {
        onDispose { onDetenerAudio() }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = { BarraSuperior(titulo = "Escucha y encuentra", onVolver = onVolver) },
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
                text = "Idioma del audio",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Idioma.entries.forEach { opcion ->
                    ChipIdioma(
                        texto = opcion.nombre,
                        seleccionado = idioma == opcion,
                        habilitado = opcion in idiomasConAudio,
                        onClick = { idiomaNombre = opcion.name },
                    )
                }
            }
            if (Idioma.QU !in idiomasConAudio) {
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "El audio en quechua se habilitará cuando existan las grabaciones validadas.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Spacer(Modifier.height(16.dp))

            val actual = ronda
            if (actual == null) {
                TarjetaMensajeJuego(
                    titulo = "Juego no disponible",
                    detalle = "No hay suficientes palabras con audio para formar una ronda. Revisa el contenido e inténtalo de nuevo.",
                )
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "Ronda $rondaNumero",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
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
                    shape = MaterialTheme.shapes.large,
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text(
                            text = if (acertada) "¡Muy bien!" else "¿Qué palabra escuchaste?",
                            style = MaterialTheme.typography.headlineSmall,
                            textAlign = TextAlign.Center,
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = if (acertada) {
                                "${actual.objetivo.texto(idioma)} · ${actual.objetivo.es}"
                            } else {
                                "Toca el botón para escuchar y luego elige la imagen correcta."
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                        )
                        Spacer(Modifier.height(14.dp))
                        Button(
                            onClick = {
                                onReproducir(
                                    actual.objetivo.audio(idioma),
                                    "${actual.objetivo.texto(idioma)} en ${idioma.nombre.lowercase()}",
                                )
                            },
                            shape = RoundedCornerShape(50),
                            contentPadding = PaddingValues(horizontal = 22.dp, vertical = 14.dp),
                        ) {
                            Icon(Icons.Filled.PlayArrow, contentDescription = null)
                            Spacer(Modifier.size(8.dp))
                            Text("Escuchar de nuevo")
                        }
                    }
                }

                Spacer(Modifier.height(16.dp))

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
                                val colorBorde = when {
                                    esCorrecta -> MaterialTheme.colorScheme.primary
                                    esIncorrecta -> MaterialTheme.colorScheme.error
                                    else -> MaterialTheme.colorScheme.outlineVariant
                                }
                                val colorFondo = when {
                                    esCorrecta -> MaterialTheme.colorScheme.primaryContainer
                                    esIncorrecta -> MaterialTheme.colorScheme.errorContainer
                                    else -> MaterialTheme.colorScheme.surface
                                }
                                Surface(
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(24.dp),
                                    color = colorFondo,
                                    border = BorderStroke(2.dp, colorBorde),
                                    shadowElevation = if (esCorrecta) 2.dp else 0.dp,
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .aspectRatio(1f)
                                            .clickable(enabled = !acertada) {
                                                if (!acertada) {
                                                    elegidaId = opcion.id
                                                    if (opcion.id == actual.objetivo.id) {
                                                        acertada = true
                                                        aciertos += 1
                                                    }
                                                }
                                            }
                                            .padding(14.dp),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        ImagenAsset(
                                            ruta = opcion.imagen,
                                            contentDescription = "Opción ${indice + 1}",
                                            modifier = Modifier.fillMaxSize(),
                                        )
                                        if (esCorrecta) {
                                            InsigniaOpcion(
                                                icono = Icons.Filled.Check,
                                                descripcion = "Correcto",
                                                colorFondo = MaterialTheme.colorScheme.primary,
                                                colorIcono = MaterialTheme.colorScheme.onPrimary,
                                                modifier = Modifier.align(Alignment.TopEnd),
                                            )
                                        } else if (esIncorrecta) {
                                            InsigniaOpcion(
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
                        text = "Esa no es. Escucha otra vez e inténtalo.",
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
                    }
                }
            }
        }
    }
}

@Composable
private fun ChipIdioma(
    texto: String,
    seleccionado: Boolean,
    habilitado: Boolean,
    onClick: () -> Unit,
) {
    val colorFondo = when {
        seleccionado -> MaterialTheme.colorScheme.primary
        habilitado -> MaterialTheme.colorScheme.primaryContainer
        else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
    }
    val colorTexto = when {
        seleccionado -> MaterialTheme.colorScheme.onPrimary
        habilitado -> MaterialTheme.colorScheme.onPrimaryContainer
        else -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
    }
    Surface(
        shape = RoundedCornerShape(50),
        color = colorFondo,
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
                Spacer(Modifier.size(4.dp))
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
private fun InsigniaOpcion(
    icono: androidx.compose.ui.graphics.vector.ImageVector,
    descripcion: String,
    colorFondo: Color,
    colorIcono: Color,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .size(30.dp)
            .clip(CircleShape)
            .background(colorFondo),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icono,
            contentDescription = descripcion,
            tint = colorIcono,
            modifier = Modifier.size(18.dp),
        )
    }
}

@Composable
private fun TarjetaMensajeJuego(titulo: String, detalle: String) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 1.dp,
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

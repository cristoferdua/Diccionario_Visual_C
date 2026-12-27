package com.cristoferdua.diccionariovisual.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.cristoferdua.diccionariovisual.data.Idioma
import com.cristoferdua.diccionariovisual.data.Lexicon
import com.cristoferdua.diccionariovisual.data.altEfectivo
import com.cristoferdua.diccionariovisual.data.categoriaPorId
import com.cristoferdua.diccionariovisual.domain.IntrusoGenerator
import com.cristoferdua.diccionariovisual.domain.RondaIntruso
import com.cristoferdua.diccionariovisual.ui.components.BarraSuperior
import com.cristoferdua.diccionariovisual.ui.components.ImagenAsset

/**
 * Minijuego "El intruso": tres imágenes pertenecen a una categoría y una
 * cuarta es de otra categoría. El niño debe encontrar la que no encaja.
 */
@Composable
fun JuegoIntrusoScreen(
    lexicon: Lexicon,
    onVolver: () -> Unit,
) {
    var ronda by remember { mutableStateOf<RondaIntruso?>(null) }
    var intrusoAnterior by remember { mutableStateOf<String?>(null) }
    var elegidaId by remember { mutableStateOf<String?>(null) }
    var acertada by remember { mutableStateOf(false) }
    var aciertos by remember { mutableIntStateOf(0) }
    var rondaNumero by remember { mutableIntStateOf(0) }

    fun nuevaRonda() {
        val nueva = IntrusoGenerator.generarRonda(
            todas = lexicon.palabras,
            evitarId = intrusoAnterior,
        )
        if (nueva != null) {
            intrusoAnterior = nueva.intruso.id
            ronda = nueva
            elegidaId = null
            acertada = false
            rondaNumero += 1
        } else {
            ronda = null
        }
    }

    LaunchedEffect(Unit) {
        nuevaRonda()
    }

    Scaffold(
        containerColor = Color.Transparent,
        topBar = { BarraSuperior(titulo = "El intruso", onVolver = onVolver) },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
                .padding(bottom = 28.dp),
        ) {
            val actual = ronda
            if (actual == null) {
                TarjetaMensajeIntruso(
                    titulo = "Juego no disponible",
                    detalle = "No hay suficientes palabras con imagen para formar una ronda. Revisa el contenido e inténtalo de nuevo.",
                )
            } else {
                val nombreGrupo = lexicon.categoriaPorId(actual.categoriaGrupo)?.nombreEs ?: actual.categoriaGrupo
                val nombreIntruso = lexicon.categoriaPorId(actual.categoriaIntruso)?.nombreEs ?: actual.categoriaIntruso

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
                    shape = RoundedCornerShape(26.dp),
                    color = MaterialTheme.colorScheme.surface,
                    shadowElevation = 3.dp,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)),
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primaryContainer),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Category,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(26.dp),
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (acertada) "¡Muy bien!" else "¿Cuál no pertenece al grupo?",
                                style = MaterialTheme.typography.titleLarge,
                            )
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = if (acertada) {
                                    "«${actual.intruso.es}» es de $nombreIntruso; las demás son de $nombreGrupo."
                                } else {
                                    "Tres imágenes son de la misma categoría. ¡Encuentra la que sobra!"
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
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
                                val esCorrecta = acertada && opcion.id == actual.intruso.id
                                val esIncorrecta = !acertada && esElegida && opcion.id != actual.intruso.id
                                val fondo by animateColorAsState(
                                    targetValue = when {
                                        esCorrecta -> MaterialTheme.colorScheme.primaryContainer
                                        esIncorrecta -> MaterialTheme.colorScheme.errorContainer
                                        else -> MaterialTheme.colorScheme.surface
                                    },
                                    animationSpec = tween(220),
                                    label = "fondo-intruso",
                                )
                                val borde by animateColorAsState(
                                    targetValue = when {
                                        esCorrecta -> MaterialTheme.colorScheme.primary
                                        esIncorrecta -> MaterialTheme.colorScheme.error
                                        else -> MaterialTheme.colorScheme.outlineVariant
                                    },
                                    animationSpec = tween(220),
                                    label = "borde-intruso",
                                )
                                Surface(
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(24.dp),
                                    color = fondo,
                                    border = BorderStroke(2.dp, borde),
                                    shadowElevation = if (esCorrecta) 3.dp else 1.dp,
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .aspectRatio(0.95f)
                                            .clickable(enabled = !acertada) {
                                                if (!acertada) {
                                                    elegidaId = opcion.id
                                                    if (opcion.id == actual.intruso.id) {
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
                                            contentDescription = opcion.altEfectivo(Idioma.ES),
                                            modifier = Modifier.fillMaxSize(),
                                        )
                                        if (esCorrecta) {
                                            InsigniaIntruso(
                                                icono = Icons.Filled.Check,
                                                descripcion = "Correcto",
                                                colorFondo = MaterialTheme.colorScheme.primary,
                                                colorIcono = MaterialTheme.colorScheme.onPrimary,
                                                modifier = Modifier.align(Alignment.TopEnd),
                                            )
                                        } else if (esIncorrecta) {
                                            InsigniaIntruso(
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
                        text = "Esa sí pertenece al grupo. ¡Prueba con otra!",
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
                        Text("Siguiente ronda")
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
private fun InsigniaIntruso(
    icono: ImageVector,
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
private fun TarjetaMensajeIntruso(titulo: String, detalle: String) {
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

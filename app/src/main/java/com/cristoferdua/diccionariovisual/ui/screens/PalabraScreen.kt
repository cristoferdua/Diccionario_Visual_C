package com.cristoferdua.diccionariovisual.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cristoferdua.diccionariovisual.data.Idioma
import com.cristoferdua.diccionariovisual.data.Lexicon
import com.cristoferdua.diccionariovisual.data.Palabra
import com.cristoferdua.diccionariovisual.data.altEfectivo
import com.cristoferdua.diccionariovisual.data.audio
import com.cristoferdua.diccionariovisual.data.categoriaPorId
import com.cristoferdua.diccionariovisual.data.estaValidada
import com.cristoferdua.diccionariovisual.data.palabraPorId
import com.cristoferdua.diccionariovisual.data.palabrasDe
import com.cristoferdua.diccionariovisual.data.texto
import com.cristoferdua.diccionariovisual.ui.components.BarraSuperior
import com.cristoferdua.diccionariovisual.ui.components.BotonAudio
import com.cristoferdua.diccionariovisual.ui.components.ChipEstado
import com.cristoferdua.diccionariovisual.ui.components.EstadoVacio
import com.cristoferdua.diccionariovisual.ui.components.ImagenAsset
import com.cristoferdua.diccionariovisual.ui.theme.colorDesdeHex

@Composable
fun PalabraScreen(
    lexicon: Lexicon,
    palabraId: String,
    esFavorita: Boolean,
    onVolver: () -> Unit,
    onAlternarFavorito: () -> Unit,
    onMarcarVista: () -> Unit,
    onReproducir: (rutaAudio: String, etiqueta: String) -> Unit,
    onAbrirPalabra: (String) -> Unit,
    onDetenerAudio: () -> Unit,
) {
    val palabra = lexicon.palabraPorId(palabraId)

    LaunchedEffect(palabraId) {
        if (palabra != null) onMarcarVista()
    }
    DisposableEffect(palabraId) {
        onDispose { onDetenerAudio() }
    }

    Scaffold(
        containerColor = Color.Transparent,
        topBar = {
            BarraSuperior(
                titulo = palabra?.let { lexicon.categoriaPorId(it.categoria)?.nombreEs } ?: "Palabra",
                onVolver = onVolver,
                acciones = {
                    if (palabra != null) {
                        IconButton(onClick = onAlternarFavorito) {
                            Icon(
                                imageVector = if (esFavorita) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                                contentDescription = if (esFavorita) {
                                    "Quitar ${palabra.es} de favoritos"
                                } else {
                                    "Agregar ${palabra.es} a favoritos"
                                },
                                tint = if (esFavorita) {
                                    MaterialTheme.colorScheme.tertiary
                                } else {
                                    MaterialTheme.colorScheme.onBackground
                                },
                            )
                        }
                    }
                },
            )
        },
    ) { padding ->
        if (palabra == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.Center,
            ) {
                EstadoVacio(
                    icono = Icons.Filled.Info,
                    titulo = "Palabra no encontrada",
                    descripcion = "Esta entrada no está disponible en el contenido actual.",
                    textoBoton = "Volver",
                    onBoton = onVolver,
                )
            }
        } else {
            val categoria = lexicon.categoriaPorId(palabra.categoria)
            val acento = colorDesdeHex(categoria?.color ?: "#F59E0B")
            val palabrasCategoria = lexicon.palabrasDe(palabra.categoria)
            val indice = palabrasCategoria.indexOfFirst { it.id == palabra.id }
            val anterior = palabrasCategoria.getOrNull(indice - 1)
            val siguiente = palabrasCategoria.getOrNull(indice + 1)

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp)
                    .padding(bottom = 28.dp),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(260.dp)
                        .clip(RoundedCornerShape(32.dp))
                        .background(acento.copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center,
                ) {
                    ImagenAsset(
                        ruta = palabra.imagen,
                        contentDescription = palabra.altEfectivo(Idioma.ES),
                        modifier = Modifier.size(210.dp),
                    )
                }

                Spacer(Modifier.height(18.dp))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = palabra.es,
                            style = MaterialTheme.typography.headlineLarge,
                        )
                        Text(
                            text = "Palabra ${indice + 1} de ${palabrasCategoria.size}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    if (!palabra.estaValidada) {
                        ChipEstado(
                            texto = "En revisión",
                            colorFondo = MaterialTheme.colorScheme.secondaryContainer,
                            colorTexto = MaterialTheme.colorScheme.onSecondaryContainer,
                        )
                    }
                }

                if (!palabra.estaValidada) {
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = "Esta entrada es parte del piloto. El término y el audio en quechua deben ser validados por un hablante nativo antes de la versión final.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }

                Spacer(Modifier.height(18.dp))

                listOf(Idioma.ES, Idioma.QU, Idioma.EN).forEach { idioma ->
                    TarjetaIdioma(
                        idioma = idioma,
                        palabra = palabra,
                        onReproducir = onReproducir,
                    )
                    Spacer(Modifier.height(12.dp))
                }

                Spacer(Modifier.height(6.dp))

                Row(modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(
                        onClick = { anterior?.let { onAbrirPalabra(it.id) } },
                        enabled = anterior != null,
                        modifier = Modifier.weight(1f),
                    ) {
                        Text("Anterior")
                    }
                    Spacer(Modifier.size(12.dp))
                    Button(
                        onClick = { siguiente?.let { onAbrirPalabra(it.id) } },
                        enabled = siguiente != null,
                        modifier = Modifier.weight(1f),
                    ) {
                        Text("Siguiente")
                    }
                }
            }
        }
    }
}

@Composable
private fun TarjetaIdioma(
    idioma: Idioma,
    palabra: Palabra,
    onReproducir: (rutaAudio: String, etiqueta: String) -> Unit,
) {
    val texto = palabra.texto(idioma)
    val rutaAudio = palabra.audio(idioma)
    val tieneTexto = texto.isNotBlank()
    val tieneAudio = rutaAudio.isNotBlank()
    val disponible = tieneTexto && tieneAudio

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = if (disponible) {
            MaterialTheme.colorScheme.surface
        } else {
            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.75f)
        },
        shadowElevation = if (disponible) 1.dp else 0.dp,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = idioma.nombre.uppercase(),
                    style = MaterialTheme.typography.labelMedium,
                    color = if (disponible) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
                    letterSpacing = 1.sp,
                )
                Spacer(Modifier.height(4.dp))
                if (tieneTexto) {
                    Text(
                        text = texto,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                    )
                    if (!tieneAudio) {
                        Text(
                            text = "Audio pendiente de grabación",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                } else {
                    Text(
                        text = "Pendiente de validación",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        text = if (idioma == Idioma.QU) {
                            "Se incorporará con un hablante nativo de quechua."
                        } else {
                            "Aún no disponible en esta versión piloto."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            Spacer(Modifier.size(12.dp))
            BotonAudio(
                habilitado = disponible,
                onClick = {
                    onReproducir(
                        rutaAudio,
                        "${palabra.es} en ${idioma.nombre.lowercase()}",
                    )
                },
                descripcion = if (disponible) {
                    "Escuchar ${palabra.es} en ${idioma.nombre.lowercase()}"
                } else {
                    "Audio en ${idioma.nombre.lowercase()} no disponible"
                },
            )
        }
    }
}

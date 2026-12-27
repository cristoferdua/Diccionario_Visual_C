package com.cristoferdua.diccionariovisual.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.cristoferdua.diccionariovisual.data.Categoria
import com.cristoferdua.diccionariovisual.data.estaValidada
import com.cristoferdua.diccionariovisual.data.palabrasDe
import com.cristoferdua.diccionariovisual.ui.AppUiState
import com.cristoferdua.diccionariovisual.ui.components.ImagenAsset
import com.cristoferdua.diccionariovisual.ui.theme.colorDesdeHex
import com.cristoferdua.diccionariovisual.ui.theme.esTemaOscuro

/**
 * Pantalla de inicio tipo "home": saludo, tarjeta principal, accesos rápidos,
 * progreso, carrusel de categorías y acceso a los juegos.
 */
@Composable
fun InicioScreen(
    estado: AppUiState,
    onAbrirCategoria: (String) -> Unit,
    onAbrirDiccionario: () -> Unit,
    onAbrirJuegos: () -> Unit,
    onAbrirBuscar: () -> Unit,
    onAbrirFavoritos: () -> Unit,
    onAlternarTema: () -> Unit,
) {
    val lexicon = estado.lexicon ?: return
    val total = lexicon.palabras.size
    val exploradas = lexicon.palabras.count { it.id in estado.vistas }
    val pendientes = lexicon.palabras.count { !it.estaValidada }
    val noche = esTemaOscuro(estado.modoTema)
    val progreso by animateFloatAsState(
        targetValue = if (total > 0) exploradas.toFloat() / total else 0f,
        animationSpec = tween(durationMillis = 900, easing = FastOutSlowInEasing),
        label = "progreso-home",
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp)
            .padding(top = 8.dp, bottom = 108.dp),
    ) {
        // Encabezado de marca.
        Row(verticalAlignment = Alignment.CenterVertically) {
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 3.dp,
            ) {
                Box(
                    modifier = Modifier.size(50.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    ImagenAsset(
                        ruta = if (noche) "images/nat_002.svg" else "images/nat_001.svg",
                        contentDescription = null,
                        modifier = Modifier.size(34.dp),
                    )
                }
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Diccionario Visual",
                    style = MaterialTheme.typography.titleLarge,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = "Español · Quechua · Inglés",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 2.dp,
            ) {
                IconButton(onClick = onAlternarTema) {
                    Icon(
                        imageVector = if (noche) Icons.Filled.LightMode else Icons.Filled.DarkMode,
                        contentDescription = if (noche) {
                            "Cambiar a modo día"
                        } else {
                            "Cambiar a modo noche"
                        },
                        tint = MaterialTheme.colorScheme.onSurface,
                    )
                }
            }
        }

        Spacer(Modifier.height(20.dp))

        Text(
            text = if (noche) "Buenas noches, explorador" else "¡Hola, explorador!",
            style = MaterialTheme.typography.headlineLarge,
            color = MaterialTheme.colorScheme.onBackground,
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = when {
                exploradas == 0 -> "¿Listo para descubrir palabras nuevas?"
                exploradas >= total -> "¡Increíble! Ya exploraste todas las palabras."
                else -> "Has explorado $exploradas de $total palabras. ¡Sigue descubriendo!"
            },
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.85f),
        )

        Spacer(Modifier.height(18.dp))

        // Tarjeta principal.
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(30.dp),
            color = MaterialTheme.colorScheme.surface,
            shadowElevation = 4.dp,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)),
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Aprende palabras nuevas",
                            style = MaterialTheme.typography.titleLarge,
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "Mira, escucha y juega con $total palabras en ${lexicon.categorias.size} categorías.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    BurbujasFlotantes()
                }
                Spacer(Modifier.height(16.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(
                        onClick = onAbrirDiccionario,
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp),
                        shape = RoundedCornerShape(16.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp),
                    ) {
                        Icon(Icons.Filled.MenuBook, contentDescription = null, modifier = Modifier.size(19.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Explorar")
                    }
                    FilledTonalButton(
                        onClick = onAbrirJuegos,
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp),
                        shape = RoundedCornerShape(16.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp),
                    ) {
                        Icon(Icons.Filled.SportsEsports, contentDescription = null, modifier = Modifier.size(19.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Jugar")
                    }
                }
            }
        }

        Spacer(Modifier.height(14.dp))

        // Accesos rápidos.
        Row(
            modifier = Modifier.height(IntrinsicSize.Min),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            TarjetaAccionRapida(
                icono = Icons.Filled.Search,
                titulo = "Buscar",
                detalle = "En español o inglés",
                color = MaterialTheme.colorScheme.primary,
                onClick = onAbrirBuscar,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
            )
            TarjetaAccionRapida(
                icono = if (estado.favoritos.isEmpty()) Icons.Filled.FavoriteBorder else Icons.Filled.Favorite,
                titulo = "Favoritos",
                detalle = if (estado.favoritos.isEmpty()) {
                    "Tus palabras guardadas"
                } else {
                    "${estado.favoritos.size} palabras guardadas"
                },
                color = MaterialTheme.colorScheme.tertiary,
                onClick = onAbrirFavoritos,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
            )
        }

        Spacer(Modifier.height(14.dp))

        // Progreso local.
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(26.dp),
            color = MaterialTheme.colorScheme.surface,
            shadowElevation = 2.dp,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primaryContainer),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Filled.AutoAwesome,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                    Spacer(Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Tu avance", style = MaterialTheme.typography.titleMedium)
                        Text(
                            text = "Palabras exploradas",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Text(
                        text = "$exploradas / $total",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
                Spacer(Modifier.height(12.dp))
                LinearProgressIndicator(
                    progress = { progreso },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(10.dp)
                        .clip(RoundedCornerShape(50)),
                    color = MaterialTheme.colorScheme.primary,
                    trackColor = MaterialTheme.colorScheme.primaryContainer,
                )
                Spacer(Modifier.height(10.dp))
                Text(
                    text = "Favoritas: ${estado.favoritos.size} · Te faltan ${(total - exploradas).coerceAtLeast(0)} palabras",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        Spacer(Modifier.height(22.dp))

        // Carrusel de categorías.
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text("Explora por categorías", style = MaterialTheme.typography.titleLarge)
                Text(
                    text = "${lexicon.categorias.size} mundos por descubrir",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            TextButton(onClick = onAbrirDiccionario) {
                Text("Ver todas")
                Spacer(Modifier.width(2.dp))
                Icon(
                    imageVector = Icons.Filled.ArrowForward,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                )
            }
        }
        Spacer(Modifier.height(2.dp))
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(end = 4.dp),
        ) {
            items(lexicon.categorias, key = { it.id }) { categoria ->
                val palabrasCategoria = lexicon.palabrasDe(categoria.id)
                TarjetaCategoriaCarrusel(
                    categoria = categoria,
                    total = palabrasCategoria.size,
                    exploradas = palabrasCategoria.count { it.id in estado.vistas },
                    onClick = { onAbrirCategoria(categoria.id) },
                )
            }
        }

        Spacer(Modifier.height(22.dp))

        // Banner de juegos.
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(28.dp),
            color = Color.Transparent,
            shadowElevation = 4.dp,
        ) {
            Row(
                modifier = Modifier
                    .background(
                        Brush.linearGradient(
                            listOf(Color(0xFF7C3AED), Color(0xFF4F46E5), Color(0xFF0EA5E9)),
                        ),
                    )
                    .clickable(onClick = onAbrirJuegos)
                    .padding(18.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "¿Jugamos?",
                        style = MaterialTheme.typography.titleLarge,
                        color = Color.White,
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "4 minijuegos para escuchar, leer y recordar palabras.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White.copy(alpha = 0.92f),
                    )
                    Spacer(Modifier.height(10.dp))
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = Color.White.copy(alpha = 0.2f),
                    ) {
                        Text(
                            text = "Ir a juegos",
                            style = MaterialTheme.typography.labelLarge,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        )
                    }
                }
                Spacer(Modifier.width(10.dp))
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.2f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Filled.SportsEsports,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(36.dp),
                    )
                }
            }
        }

        if (pendientes > 0) {
            Spacer(Modifier.height(16.dp))
            Text(
                text = "Versión piloto: $pendientes de $total palabras aún no tienen el quechua validado. Se incorporará con grabaciones de hablantes nativos.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun BurbujasFlotantes() {
    val transicion = rememberInfiniteTransition(label = "burbujas")
    val flotaA by transicion.animateFloat(
        initialValue = -5f,
        targetValue = 5f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4_200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "flota-sol",
    )
    val flotaB by transicion.animateFloat(
        initialValue = 4f,
        targetValue = -4f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 5_200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "flota-luna",
    )
    val flotaC by transicion.animateFloat(
        initialValue = -3f,
        targetValue = 4f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3_600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "flota-estrella",
    )

    Box(modifier = Modifier.size(width = 104.dp, height = 96.dp)) {
        BurbujaPalabra(
            ruta = "images/nat_001.svg",
            tamano = 58.dp,
            acento = Color(0xFFF59E0B),
            modifier = Modifier
                .align(Alignment.TopStart)
                .offset(y = flotaA.dp),
        )
        BurbujaPalabra(
            ruta = "images/nat_002.svg",
            tamano = 46.dp,
            acento = Color(0xFF6366F1),
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .offset(y = flotaB.dp),
        )
        BurbujaPalabra(
            ruta = "images/nat_003.svg",
            tamano = 38.dp,
            acento = Color(0xFFEAB308),
            modifier = Modifier
                .align(Alignment.TopEnd)
                .offset(y = flotaC.dp),
        )
    }
}

@Composable
private fun BurbujaPalabra(
    ruta: String,
    tamano: Dp,
    acento: Color,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.size(tamano),
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 3.dp,
        border = BorderStroke(1.dp, acento.copy(alpha = 0.35f)),
    ) {
        Box(
            modifier = Modifier.padding(tamano * 0.18f),
            contentAlignment = Alignment.Center,
        ) {
            ImagenAsset(
                ruta = ruta,
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
            )
        }
    }
}

@Composable
private fun TarjetaAccionRapida(
    icono: ImageVector,
    titulo: String,
    detalle: String,
    color: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 2.dp,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onClick)
                .padding(14.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(color.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icono,
                    contentDescription = null,
                    tint = color,
                    modifier = Modifier.size(22.dp),
                )
            }
            Spacer(Modifier.height(10.dp))
            Text(
                text = titulo,
                style = MaterialTheme.typography.titleMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = detalle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun TarjetaCategoriaCarrusel(
    categoria: Categoria,
    total: Int,
    exploradas: Int,
    onClick: () -> Unit,
) {
    val acento = colorDesdeHex(categoria.color)
    val progreso by animateFloatAsState(
        targetValue = if (total > 0) exploradas.toFloat() / total else 0f,
        animationSpec = tween(durationMillis = 700),
        label = "progreso-categoria",
    )
    Surface(
        modifier = Modifier.width(148.dp),
        shape = RoundedCornerShape(26.dp),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 2.dp,
        border = BorderStroke(1.dp, acento.copy(alpha = 0.24f)),
    ) {
        Column(
            modifier = Modifier
                .clickable(onClick = onClick)
                .padding(14.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(acento.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center,
            ) {
                ImagenAsset(
                    ruta = categoria.icono,
                    contentDescription = null,
                    modifier = Modifier.size(34.dp),
                )
            }
            Spacer(Modifier.height(10.dp))
            Text(
                text = categoria.nombreEs,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                maxLines = 2,
                minLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "$exploradas de $total exploradas",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(6.dp))
            LinearProgressIndicator(
                progress = { progreso },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(50)),
                color = acento,
                trackColor = acento.copy(alpha = 0.16f),
            )
        }
    }
}

package com.cristoferdua.diccionariovisual.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.cristoferdua.diccionariovisual.data.Categoria
import com.cristoferdua.diccionariovisual.data.estaValidada
import com.cristoferdua.diccionariovisual.data.palabrasDe
import com.cristoferdua.diccionariovisual.ui.AppUiState
import com.cristoferdua.diccionariovisual.ui.components.ImagenAsset
import com.cristoferdua.diccionariovisual.ui.components.TarjetaPalabraCuadricula
import com.cristoferdua.diccionariovisual.ui.theme.colorDesdeHex

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InicioScreen(
    estado: AppUiState,
    onAbrirCategoria: (String) -> Unit,
    onAbrirJuego: () -> Unit,
    onAbrirBuscar: () -> Unit,
    onAbrirFavoritos: () -> Unit,
    onAbrirAjustes: () -> Unit,
) {
    val lexicon = estado.lexicon ?: return
    val total = lexicon.palabras.size
    val exploradas = lexicon.palabras.count { it.id in estado.vistas }
    val pendientes = lexicon.palabras.count { !it.estaValidada }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Diccionario Visual",
                            style = MaterialTheme.typography.titleLarge,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = "Español · Quechua · Inglés",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                },
                actions = {
                    IconButton(onClick = onAbrirBuscar) {
                        Icon(Icons.Filled.Search, contentDescription = "Buscar palabras")
                    }
                    IconButton(onClick = onAbrirFavoritos) {
                        Icon(Icons.Filled.Favorite, contentDescription = "Favoritos")
                    }
                    IconButton(onClick = onAbrirAjustes) {
                        Icon(Icons.Filled.Settings, contentDescription = "Ajustes")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    scrolledContainerColor = MaterialTheme.colorScheme.background,
                    titleContentColor = MaterialTheme.colorScheme.onBackground,
                    actionIconContentColor = MaterialTheme.colorScheme.onBackground,
                ),
            )
        },
    ) { padding ->
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 28.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                Column {
                    TarjetaJuego(onClick = onAbrirJuego)
                    Spacer(Modifier.height(14.dp))
                    TarjetaProgreso(exploradas = exploradas, total = total)
                    Spacer(Modifier.height(22.dp))
                    Text(
                        text = "Explora por categorías",
                        style = MaterialTheme.typography.titleLarge,
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "Toca una categoría para descubrir palabras con imágenes y sonido.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(Modifier.height(6.dp))
                }
            }

            items(lexicon.categorias, key = { it.id }) { categoria ->
                val cantidad = lexicon.palabrasDe(categoria.id).size
                TarjetaCategoria(
                    categoria = categoria,
                    cantidadPalabras = cantidad,
                    onClick = { onAbrirCategoria(categoria.id) },
                )
            }

            if (pendientes > 0) {
                item(span = { GridItemSpan(maxLineSpan) }) {
                    Text(
                        text = "Versión piloto: $pendientes de $total palabras aún no tienen el quechua validado. El audio en quechua se añadirá con grabaciones de hablantes nativos.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 10.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun TarjetaJuego(onClick: () -> Unit) {
    val forma = MaterialTheme.shapes.extraLarge
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = forma,
        color = MaterialTheme.colorScheme.secondary,
        shadowElevation = 2.dp,
    ) {
        Row(
            modifier = Modifier
                .background(
                    Brush.horizontalGradient(
                        listOf(Color(0xFFF97316), Color(0xFFEA580C), Color(0xFFDB2777)),
                    ),
                )
                .clickable(onClick = onClick)
                .padding(20.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Escucha y encuentra",
                    style = MaterialTheme.typography.headlineSmall,
                    color = Color.White,
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Juego de sonidos y palabras",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White.copy(alpha = 0.92f),
                )
            }
            Spacer(Modifier.size(12.dp))
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.22f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Filled.PlayArrow,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(36.dp),
                )
            }
        }
    }
}

@Composable
private fun TarjetaProgreso(exploradas: Int, total: Int) {
    val progreso = if (total > 0) exploradas.toFloat() / total else 0f
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 1.dp,
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Tu avance",
                    style = MaterialTheme.typography.titleMedium,
                )
                Text(
                    text = "$exploradas de $total palabras",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
            Spacer(Modifier.height(10.dp))
            LinearProgressIndicator(
                progress = { progreso },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(10.dp)
                    .clip(RoundedCornerShape(50)),
                color = MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.primaryContainer,
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = "Palabras exploradas",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun TarjetaCategoria(
    categoria: Categoria,
    cantidadPalabras: Int,
    onClick: () -> Unit,
) {
    val acento = colorDesdeHex(categoria.color)
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 1.dp,
    ) {
        Column(
            modifier = Modifier
                .clickable(onClick = onClick)
                .padding(14.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(CircleShape)
                    .background(acento.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center,
            ) {
                ImagenAsset(
                    ruta = categoria.icono,
                    contentDescription = null,
                    modifier = Modifier.size(42.dp),
                )
            }
            Spacer(Modifier.height(10.dp))
            Text(
                text = categoria.nombreEs,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                minLines = 2,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = "$cantidadPalabras palabras",
                style = MaterialTheme.typography.labelMedium,
                color = acento.copy(alpha = 0.95f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

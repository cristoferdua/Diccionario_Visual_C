package com.cristoferdua.diccionariovisual.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.cristoferdua.diccionariovisual.data.Lexicon
import com.cristoferdua.diccionariovisual.data.categoriaPorId
import com.cristoferdua.diccionariovisual.data.palabrasDe
import com.cristoferdua.diccionariovisual.ui.components.BarraSuperior
import com.cristoferdua.diccionariovisual.ui.components.EstadoVacio
import com.cristoferdua.diccionariovisual.ui.components.ImagenAsset
import com.cristoferdua.diccionariovisual.ui.components.TarjetaPalabraCuadricula
import com.cristoferdua.diccionariovisual.ui.theme.colorDesdeHex

@Composable
fun CategoriaScreen(
    lexicon: Lexicon,
    categoriaId: String,
    onVolver: () -> Unit,
    onAbrirPalabra: (String) -> Unit,
) {
    val categoria = lexicon.categoriaPorId(categoriaId)
    val palabras = remember(lexicon, categoriaId) { lexicon.palabrasDe(categoriaId) }

    Scaffold(
        containerColor = Color.Transparent,
        topBar = {
            BarraSuperior(
                titulo = categoria?.nombreEs ?: "Categoría",
                onVolver = onVolver,
            )
        },
    ) { padding ->
        if (categoria == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.Center,
            ) {
                EstadoVacio(
                    icono = Icons.Filled.Info,
                    titulo = "Categoría no encontrada",
                    descripcion = "Esta categoría no está disponible en el contenido actual.",
                    textoBoton = "Volver",
                    onBoton = onVolver,
                )
            }
        } else {
            val acento = colorDesdeHex(categoria.color)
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
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(60.dp)
                                .clip(RoundedCornerShape(20.dp))
                                .background(acento.copy(alpha = 0.16f)),
                            contentAlignment = Alignment.Center,
                        ) {
                            ImagenAsset(
                                ruta = categoria.icono,
                                contentDescription = null,
                                modifier = Modifier.size(40.dp),
                            )
                        }
                        Spacer(Modifier.size(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = categoria.nombreEn.ifBlank { categoria.nombreEs },
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = "${palabras.size} palabras · Toca una para escucharla",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }

                items(palabras, key = { it.id }) { palabra ->
                    TarjetaPalabraCuadricula(
                        palabra = palabra,
                        colorAcento = acento,
                        onClick = { onAbrirPalabra(palabra.id) },
                    )
                }
            }
        }
    }
}

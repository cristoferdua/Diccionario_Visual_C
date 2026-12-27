package com.cristoferdua.diccionariovisual.ui.screens

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.cristoferdua.diccionariovisual.data.Lexicon
import com.cristoferdua.diccionariovisual.data.categoriaPorId
import com.cristoferdua.diccionariovisual.ui.components.BarraSuperior
import com.cristoferdua.diccionariovisual.ui.components.EstadoVacio
import com.cristoferdua.diccionariovisual.ui.components.FilaPalabra
import com.cristoferdua.diccionariovisual.ui.theme.colorDesdeHex

@Composable
fun FavoritosScreen(
    lexicon: Lexicon,
    favoritos: Set<String>,
    onVolver: () -> Unit,
    onAbrirPalabra: (String) -> Unit,
    onAlternarFavorito: (String) -> Unit,
    onExplorar: () -> Unit,
) {
    val favoritas = remember(lexicon.palabras, favoritos) {
        lexicon.palabras.filter { it.id in favoritos }
    }

    Scaffold(
        containerColor = Color.Transparent,
        topBar = { BarraSuperior(titulo = "Favoritos", onVolver = onVolver) },
    ) { padding ->
        if (favoritas.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.Center,
            ) {
                EstadoVacio(
                    icono = Icons.Filled.FavoriteBorder,
                    titulo = "Todavía no tienes favoritos",
                    descripcion = "Cuando una palabra te guste, toca el corazón para guardarla aquí.",
                    textoBoton = "Explorar palabras",
                    onBoton = onExplorar,
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 28.dp),
            ) {
                item {
                    Text(
                        text = if (favoritas.size == 1) {
                            "1 palabra guardada"
                        } else {
                            "${favoritas.size} palabras guardadas"
                        },
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(Modifier.height(10.dp))
                }
                items(favoritas, key = { it.id }) { palabra ->
                    val acento = colorDesdeHex(
                        lexicon.categoriaPorId(palabra.categoria)?.color ?: "#F59E0B",
                    )
                    FilaPalabra(
                        palabra = palabra,
                        colorAcento = acento,
                        onClick = { onAbrirPalabra(palabra.id) },
                        esFavorita = true,
                        onAlternarFavorito = { onAlternarFavorito(palabra.id) },
                        modifier = Modifier.padding(bottom = 10.dp),
                    )
                }
            }
        }
    }
}

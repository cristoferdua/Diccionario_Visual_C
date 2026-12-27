package com.cristoferdua.diccionariovisual.ui.screens

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.unit.dp
import com.cristoferdua.diccionariovisual.data.Lexicon
import com.cristoferdua.diccionariovisual.data.categoriaPorId
import com.cristoferdua.diccionariovisual.domain.Buscador
import com.cristoferdua.diccionariovisual.ui.components.BarraSuperior
import com.cristoferdua.diccionariovisual.ui.components.EstadoVacio
import com.cristoferdua.diccionariovisual.ui.components.FilaPalabra
import com.cristoferdua.diccionariovisual.ui.theme.colorDesdeHex

@Composable
fun BuscarScreen(
    lexicon: Lexicon,
    favoritos: Set<String>,
    onVolver: () -> Unit,
    onAbrirPalabra: (String) -> Unit,
    onAlternarFavorito: (String) -> Unit,
) {
    var consulta by rememberSaveable { mutableStateOf("") }
    val resultados = remember(consulta, lexicon) { Buscador.buscar(lexicon.palabras, consulta) }
    val focusManager = LocalFocusManager.current

    Scaffold(
        containerColor = Color.Transparent,
        topBar = { BarraSuperior(titulo = "Buscar", onVolver = onVolver) },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp),
        ) {
            OutlinedTextField(
                value = consulta,
                onValueChange = { consulta = it },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                shape = RoundedCornerShape(22.dp),
                placeholder = { Text("Perro, dog, …") },
                leadingIcon = {
                    Icon(Icons.Filled.Search, contentDescription = null)
                },
                trailingIcon = {
                    if (consulta.isNotEmpty()) {
                        IconButton(onClick = { consulta = "" }) {
                            Icon(Icons.Filled.Close, contentDescription = "Limpiar búsqueda")
                        }
                    }
                },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = MaterialTheme.colorScheme.surface,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                    cursorColor = MaterialTheme.colorScheme.primary,
                ),
            )
            Spacer(Modifier.height(12.dp))

            when {
                consulta.isBlank() -> {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        contentAlignment = Alignment.Center,
                    ) {
                        EstadoVacio(
                            icono = Icons.Filled.Search,
                            titulo = "¿Qué palabra buscas?",
                            descripcion = "Escribe en español o inglés. La búsqueda en quechua se activará cuando se valide el vocabulario.",
                        )
                    }
                }

                resultados.isEmpty() -> {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        contentAlignment = Alignment.Center,
                    ) {
                        EstadoVacio(
                            icono = Icons.Filled.Search,
                            titulo = "Sin resultados",
                            descripcion = "No encontramos \"${consulta.trim()}\". Prueba con otra palabra o revisa la ortografía.",
                        )
                    }
                }

                else -> {
                    val contador = if (resultados.size == 1) {
                        "1 palabra encontrada"
                    } else {
                        "${resultados.size} palabras encontradas"
                    }
                    Text(
                        text = contador,
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(vertical = 4.dp),
                    )
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(top = 4.dp, bottom = 28.dp),
                    ) {
                        items(resultados, key = { it.id }) { palabra ->
                            val acento = colorDesdeHex(
                                lexicon.categoriaPorId(palabra.categoria)?.color ?: "#F59E0B",
                            )
                            FilaPalabra(
                                palabra = palabra,
                                colorAcento = acento,
                                onClick = {
                                    focusManager.clearFocus()
                                    onAbrirPalabra(palabra.id)
                                },
                                esFavorita = palabra.id in favoritos,
                                onAlternarFavorito = { onAlternarFavorito(palabra.id) },
                                modifier = Modifier.padding(bottom = 10.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}

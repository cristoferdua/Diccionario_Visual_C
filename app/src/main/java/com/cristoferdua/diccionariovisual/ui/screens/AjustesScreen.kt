package com.cristoferdua.diccionariovisual.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.cristoferdua.diccionariovisual.data.estaValidada
import com.cristoferdua.diccionariovisual.ui.AppUiState
import com.cristoferdua.diccionariovisual.ui.components.BarraSuperior
import com.cristoferdua.diccionariovisual.ui.components.TarjetaInfo

@Composable
fun AjustesScreen(
    estado: AppUiState,
    onVolver: () -> Unit,
    onCambiarSonido: (Boolean) -> Unit,
    onReiniciarProgreso: () -> Unit,
    onAbrirCreditos: () -> Unit,
) {
    val lexicon = estado.lexicon ?: return
    val total = lexicon.palabras.size
    val validadas = remember(lexicon) { lexicon.palabras.count { it.estaValidada } }
    var mostrarConfirmacion by remember { mutableStateOf(false) }

    if (mostrarConfirmacion) {
        AlertDialog(
            onDismissRequest = { mostrarConfirmacion = false },
            title = { Text("¿Reiniciar progreso?") },
            text = {
                Text("Se borrarán las palabras exploradas y los favoritos guardados en este dispositivo. Esta acción no se puede deshacer.")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        mostrarConfirmacion = false
                        onReiniciarProgreso()
                    },
                ) {
                    Text("Reiniciar", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { mostrarConfirmacion = false }) {
                    Text("Cancelar")
                }
            },
        )
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = { BarraSuperior(titulo = "Ajustes", onVolver = onVolver) },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
                .padding(top = 8.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            TarjetaInfo(titulo = "Sonido") {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Audio activado",
                            style = MaterialTheme.typography.titleMedium,
                        )
                        Text(
                            text = "Si lo desactivas, se silencian los botones de escuchar.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Spacer(Modifier.size(12.dp))
                    Switch(
                        checked = estado.sonidoActivo,
                        onCheckedChange = onCambiarSonido,
                    )
                }
            }

            TarjetaInfo(titulo = "Tu progreso") {
                Text(
                    text = "${estado.vistas.size} de $total palabras exploradas",
                    style = MaterialTheme.typography.bodyLarge,
                )
                Text(
                    text = "${estado.favoritos.size} palabras en favoritos",
                    style = MaterialTheme.typography.bodyLarge,
                )
                Spacer(Modifier.size(10.dp))
                OutlinedButton(
                    onClick = { mostrarConfirmacion = true },
                    enabled = estado.vistas.isNotEmpty() || estado.favoritos.isNotEmpty(),
                ) {
                    Text("Reiniciar progreso")
                }
            }

            TarjetaInfo(titulo = "Contenido") {
                Text(
                    text = "$total palabras en ${lexicon.categorias.size} categorías.",
                    style = MaterialTheme.typography.bodyLarge,
                )
                Spacer(Modifier.size(4.dp))
                Text(
                    text = "Entradas validadas: $validadas de $total.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.size(4.dp))
                Text(
                    text = "Versión piloto: el vocabulario y el audio en quechua están pendientes de validación con un hablante nativo. Los audios en español e inglés son sintéticos y temporales.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.size(6.dp))
                TextButton(onClick = onAbrirCreditos) {
                    Text("Créditos y licencias")
                }
            }

            TarjetaInfo(titulo = "Privacidad") {
                Text(
                    text = "La app funciona sin internet, sin cuentas, sin anuncios y sin recopilar datos personales. El progreso y los favoritos se guardan solo en este dispositivo. No se solicita el permiso de internet.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            Text(
                text = "Diccionario Visual · versión ${lexicon.version}",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp),
            )
        }
    }
}

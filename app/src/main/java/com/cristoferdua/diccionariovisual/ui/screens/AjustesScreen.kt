package com.cristoferdua.diccionariovisual.ui.screens

import androidx.compose.animation.animateColorAsState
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.cristoferdua.diccionariovisual.data.ModoTema
import com.cristoferdua.diccionariovisual.data.estaValidada
import com.cristoferdua.diccionariovisual.ui.AppUiState

/** Pestaña "Ajustes": apariencia (día/noche), sonido, progreso, contenido y privacidad. */
@Composable
fun AjustesScreen(
    estado: AppUiState,
    onCambiarSonido: (Boolean) -> Unit,
    onCambiarTema: (ModoTema) -> Unit,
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

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp)
            .padding(top = 8.dp, bottom = 108.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Text(
            text = "Ajustes",
            style = MaterialTheme.typography.headlineLarge,
            color = MaterialTheme.colorScheme.onBackground,
        )
        Text(
            text = "Personaliza tu diccionario y revisa tu progreso.",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.85f),
        )

        // Apariencia: cielo de día o de noche.
        TarjetaAjuste(titulo = "Apariencia", subtitulo = "Elige cómo se ve el cielo") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                ModoTema.entries.forEach { modo ->
                    SelectorTema(
                        modo = modo,
                        seleccionado = estado.modoTema == modo,
                        onClick = { onCambiarTema(modo) },
                        modifier = Modifier.weight(1f),
                    )
                }
            }
            Spacer(Modifier.height(10.dp))
            Text(
                text = when (estado.modoTema) {
                    ModoTema.CLARO -> "Modo día: sol, nubes y cielo celeste."
                    ModoTema.OSCURO -> "Modo noche: luna, estrellas y estrellas fugaces."
                    ModoTema.SISTEMA -> "Automático: sigue el tema de tu dispositivo."
                },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        // Sonido.
        TarjetaAjuste(titulo = "Sonido", subtitulo = "Voces y efectos de la app") {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Filled.VolumeUp,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(22.dp),
                    )
                }
                Spacer(Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (estado.sonidoActivo) "Audio activado" else "Audio desactivado",
                        style = MaterialTheme.typography.titleMedium,
                    )
                    Text(
                        text = "Si lo desactivas, se silencian los botones de escuchar y los juegos.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Spacer(Modifier.width(8.dp))
                Switch(
                    checked = estado.sonidoActivo,
                    onCheckedChange = onCambiarSonido,
                )
            }
        }

        // Progreso local.
        TarjetaAjuste(titulo = "Tu progreso", subtitulo = "Se guarda solo en este dispositivo") {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                DatoProgreso(
                    valor = "${estado.vistas.size}",
                    etiqueta = "Exploradas",
                    modifier = Modifier.weight(1f),
                )
                DatoProgreso(
                    valor = "${estado.favoritos.size}",
                    etiqueta = "Favoritas",
                    modifier = Modifier.weight(1f),
                )
                DatoProgreso(
                    valor = "${(total - estado.vistas.size).coerceAtLeast(0)}",
                    etiqueta = "Por descubrir",
                    modifier = Modifier.weight(1f),
                )
            }
            Spacer(Modifier.height(12.dp))
            OutlinedButton(
                onClick = { mostrarConfirmacion = true },
                enabled = estado.vistas.isNotEmpty() || estado.favoritos.isNotEmpty(),
                shape = RoundedCornerShape(16.dp),
            ) {
                Icon(
                    imageVector = Icons.Filled.Refresh,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(Modifier.width(6.dp))
                Text("Reiniciar progreso")
            }
        }

        // Contenido.
        TarjetaAjuste(titulo = "Contenido", subtitulo = "Versión piloto en construcción") {
            Text(
                text = "$total palabras en ${lexicon.categorias.size} categorías.",
                style = MaterialTheme.typography.bodyMedium,
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "Entradas validadas: $validadas de $total.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = "El vocabulario y el audio en quechua están pendientes de validación con un hablante nativo. Los audios en español e inglés son sintéticos y temporales.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(8.dp))
            Surface(
                onClick = onAbrirCreditos,
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = Icons.Filled.Info,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "Créditos y licencias",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.weight(1f),
                    )
                    Icon(
                        imageVector = Icons.Filled.ArrowForward,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
        }

        // Privacidad.
        TarjetaAjuste(titulo = "Privacidad", subtitulo = "Pensada para niños y familias") {
            Text(
                text = "La app funciona sin internet, sin cuentas, sin anuncios y sin recopilar datos personales. El progreso y los favoritos se guardan solo en este dispositivo. No se solicita el permiso de internet.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        Text(
            text = "Diccionario Visual · versión ${lexicon.version}",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.8f),
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 4.dp),
        )
    }
}

@Composable
private fun TarjetaAjuste(
    titulo: String,
    subtitulo: String,
    contenido: @Composable () -> Unit,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(26.dp),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 2.dp,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = titulo,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = subtitulo,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(12.dp))
            contenido()
        }
    }
}

@Composable
private fun SelectorTema(
    modo: ModoTema,
    seleccionado: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val fondo by animateColorAsState(
        targetValue = if (seleccionado) {
            MaterialTheme.colorScheme.primary
        } else {
            MaterialTheme.colorScheme.surfaceVariant
        },
        label = "fondo-tema",
    )
    val tinte by animateColorAsState(
        targetValue = if (seleccionado) {
            MaterialTheme.colorScheme.onPrimary
        } else {
            MaterialTheme.colorScheme.onSurfaceVariant
        },
        label = "tinte-tema",
    )
    val icono: ImageVector = when (modo) {
        ModoTema.SISTEMA -> Icons.Filled.AutoAwesome
        ModoTema.CLARO -> Icons.Filled.LightMode
        ModoTema.OSCURO -> Icons.Filled.DarkMode
    }
    Column(
        modifier = modifier
            .height(64.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(fondo)
            .clickable(role = Role.RadioButton, onClick = onClick)
            .semantics { this.selected = seleccionado },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Icon(
            imageVector = icono,
            contentDescription = null,
            tint = tinte,
            modifier = Modifier.size(20.dp),
        )
        Spacer(Modifier.height(3.dp))
        Text(
            text = modo.etiqueta,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = if (seleccionado) FontWeight.Bold else FontWeight.Medium,
            color = tinte,
            maxLines = 1,
        )
    }
}

@Composable
private fun DatoProgreso(
    valor: String,
    etiqueta: String,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
    ) {
        Column(
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = valor,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.primary,
            )
            Text(
                text = etiqueta,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                maxLines = 1,
            )
        }
    }
}

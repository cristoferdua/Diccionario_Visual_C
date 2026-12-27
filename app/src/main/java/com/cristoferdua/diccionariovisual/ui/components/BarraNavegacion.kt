package com.cristoferdua.diccionariovisual.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

data class DestinoNavegacion(
    val ruta: String,
    val etiqueta: String,
    val icono: ImageVector,
)

/** Barra inferior flotante y translúcida con animación de selección. */
@Composable
fun BarraNavegacionInferior(
    actual: String?,
    destinos: List<DestinoNavegacion>,
    onNavegar: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 12.dp, vertical = 8.dp),
        shape = RoundedCornerShape(28.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 2.dp,
        shadowElevation = 10.dp,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            destinos.forEach { destino ->
                val seleccionado = actual == destino.ruta
                val interaccion = remember { MutableInteractionSource() }
                val escala by animateFloatAsState(
                    targetValue = if (seleccionado) 1f else 0.94f,
                    animationSpec = spring(dampingRatio = 0.55f, stiffness = 420f),
                    label = "escala-nav",
                )
                val fondo by animateColorAsState(
                    targetValue = if (seleccionado) {
                        MaterialTheme.colorScheme.primaryContainer
                    } else {
                        Color.Transparent
                    },
                    label = "fondo-nav",
                )
                val tinte by animateColorAsState(
                    targetValue = if (seleccionado) {
                        MaterialTheme.colorScheme.onPrimaryContainer
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
                    label = "tinte-nav",
                )
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(60.dp)
                        .graphicsLayer {
                            scaleX = escala
                            scaleY = escala
                        }
                        .clip(RoundedCornerShape(22.dp))
                        .background(fondo)
                        .clickable(
                            interactionSource = interaccion,
                            indication = null,
                            role = Role.Tab,
                            onClick = { if (!seleccionado) onNavegar(destino.ruta) },
                        )
                        .semantics { this.selected = seleccionado },
                    contentAlignment = Alignment.Center,
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                    ) {
                        Icon(
                            imageVector = destino.icono,
                            contentDescription = null,
                            tint = tinte,
                            modifier = Modifier.size(24.dp),
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = destino.etiqueta,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = if (seleccionado) FontWeight.Bold else FontWeight.Medium,
                            color = tinte,
                            maxLines = 1,
                        )
                    }
                }
            }
        }
    }
}

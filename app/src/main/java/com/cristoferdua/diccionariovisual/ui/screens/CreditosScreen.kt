package com.cristoferdua.diccionariovisual.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.cristoferdua.diccionariovisual.ui.components.BarraSuperior
import com.cristoferdua.diccionariovisual.ui.components.TarjetaInfo

@Composable
fun CreditosScreen(onVolver: () -> Unit) {
    Scaffold(
        containerColor = Color.Transparent,
        topBar = { BarraSuperior(titulo = "Créditos y licencias", onVolver = onVolver) },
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
            Text(
                text = "Diccionario Visual Trilingüe",
                style = MaterialTheme.typography.headlineSmall,
            )
            Text(
                text = "Aplicación Android offline para explorar palabras en español, quechua e inglés.",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            TarjetaInfo(titulo = "Proyecto") {
                SelectionContainer {
                    Column {
                        Text(
                            text = "Repositorio: https://github.com/cristoferdua/Diccionario_Visual_C",
                            style = MaterialTheme.typography.bodyMedium,
                        )
                        Spacer(Modifier.size(4.dp))
                        Text(
                            text = "El plan maestro y las decisiones del proyecto están en el archivo PLAN.md del repositorio.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }

            TarjetaInfo(titulo = "Imágenes") {
                Text(
                    text = "Ilustraciones: Twemoji, © Twitter, Inc. y colaboradores, licencia CC-BY 4.0 (https://creativecommons.org/licenses/by/4.0/). Se usan sin modificaciones como imágenes provisionales del piloto.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            TarjetaInfo(titulo = "Audio") {
                Text(
                    text = "Español e inglés: voces sintéticas del sistema (Microsoft Helena y Microsoft Zira, SAPI). Son grabaciones temporales de piloto y deben reemplazarse por locución humana autorizada.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.size(6.dp))
                Text(
                    text = "Quechua: pendiente de grabación y validación por un hablante nativo.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            TarjetaInfo(titulo = "Software") {
                Text(
                    text = "Kotlin, Jetpack Compose, AndroidX, Media3 y Coil, bajo licencia Apache 2.0. kotlinx.serialization, bajo licencia Apache 2.0.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            TarjetaInfo(titulo = "Privacidad") {
                Text(
                    text = "La app funciona sin internet, sin anuncios, sin cuentas y sin recopilar datos personales. Todo el contenido y el progreso permanecen en el dispositivo.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            Text(
                text = "Versión 0.1.0-piloto · 2026",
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

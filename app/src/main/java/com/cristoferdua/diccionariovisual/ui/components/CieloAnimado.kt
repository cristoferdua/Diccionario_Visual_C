package com.cristoferdua.diccionariovisual.ui.components

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

/**
 * Fondo animado del diccionario:
 * - Día (tema claro): sol con rayos que giran, halo que late y nubes que atraviesan el cielo.
 * - Noche (tema oscuro): luna creciente con resplandor, estrellas titilando y estrellas fugaces.
 *
 * Se dibuja con Canvas y animaciones de Compose; no usa internet ni recursos externos.
 */
@Composable
fun CieloAnimado(
    noche: Boolean,
    modifier: Modifier = Modifier,
) {
    Crossfade(
        targetState = noche,
        modifier = modifier,
        animationSpec = tween(durationMillis = 900),
        label = "cielo-dia-noche",
    ) { esNoche ->
        if (esNoche) CieloNocturno() else CieloDiurno()
    }
}

@Composable
private fun CieloDiurno() {
    val transicion = rememberInfiniteTransition(label = "cielo-dia")
    val giroSol by transicion.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 120_000, easing = LinearEasing),
        ),
        label = "giro-sol",
    )
    val latido by transicion.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 5_000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "latido-sol",
    )
    val nubeA by transicion.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 85_000, easing = LinearEasing),
        ),
        label = "nube-a",
    )
    val nubeB by transicion.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 130_000, easing = LinearEasing),
        ),
        label = "nube-b",
    )
    val nubeC by transicion.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 195_000, easing = LinearEasing),
        ),
        label = "nube-c",
    )

    Canvas(modifier = Modifier.fillMaxSize()) {
        val ancho = size.width
        val alto = size.height

        // Cielo de día: azul luminoso arriba, celeste al centro y un cálido horizonte.
        drawRect(
            brush = Brush.verticalGradient(
                0f to Color(0xFF3FA9F5),
                0.32f to Color(0xFF78C8FF),
                0.66f to Color(0xFFC3E8FF),
                1f to Color(0xFFFFF2D5),
            ),
            size = size,
        )
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(Color.Transparent, Color(0x55FFE9B8)),
                startY = alto * 0.55f,
                endY = alto,
            ),
            topLeft = Offset(0f, alto * 0.55f),
            size = Size(ancho, alto * 0.45f),
        )

        // Sol con halo y rayos.
        val centroSol = Offset(ancho * 0.80f, alto * 0.115f)
        val radioSol = 44.dp.toPx()
        val radioHalo = radioSol * (3.2f + latido * 0.35f)
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color(0x77FFF2B0),
                    Color(0x33FFE9A0),
                    Color(0x10FFE9A0),
                    Color.Transparent,
                ),
                center = centroSol,
                radius = radioHalo,
            ),
            radius = radioHalo,
            center = centroSol,
        )
        rotate(degrees = giroSol, pivot = centroSol) {
            val cantidadRayos = 12
            repeat(cantidadRayos) { indice ->
                val angulo = (indice * 360.0 / cantidadRayos) * PI / 180.0
                val dx = cos(angulo).toFloat()
                val dy = sin(angulo).toFloat()
                val inicio = Offset(
                    centroSol.x + dx * radioSol * 1.28f,
                    centroSol.y + dy * radioSol * 1.28f,
                )
                val fin = Offset(
                    centroSol.x + dx * radioSol * 1.62f,
                    centroSol.y + dy * radioSol * 1.62f,
                )
                drawLine(
                    color = Color(0xFFFFE38A),
                    start = inicio,
                    end = fin,
                    strokeWidth = 5.dp.toPx(),
                    cap = StrokeCap.Round,
                )
            }
        }
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFFFFF9D6), Color(0xFFFFD43B), Color(0xFFFFB703)),
                center = Offset(centroSol.x - radioSol * 0.25f, centroSol.y - radioSol * 0.25f),
                radius = radioSol * 1.35f,
            ),
            radius = radioSol,
            center = centroSol,
        )

        // Nubes a distintas alturas y velocidades.
        dibujarNube(
            progreso = nubeA,
            desfase = 0.08f,
            centroY = alto * 0.27f,
            escala = ancho / 390f * 0.85f,
            color = Color.White,
            alpha = 0.88f,
            anchoPantalla = ancho,
        )
        dibujarNube(
            progreso = nubeB,
            desfase = 0.52f,
            centroY = alto * 0.46f,
            escala = ancho / 390f * 1.10f,
            color = Color.White,
            alpha = 0.72f,
            anchoPantalla = ancho,
        )
        dibujarNube(
            progreso = nubeC,
            desfase = 0.80f,
            centroY = alto * 0.66f,
            escala = ancho / 390f * 0.70f,
            color = Color.White,
            alpha = 0.55f,
            anchoPantalla = ancho,
        )
    }
}

@Composable
private fun CieloNocturno() {
    val transicion = rememberInfiniteTransition(label = "cielo-noche")
    val centelleo by transicion.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 6_000, easing = LinearEasing),
        ),
        label = "centelleo",
    )
    val faseLuna by transicion.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 9_000, easing = LinearEasing),
        ),
        label = "fase-luna",
    )
    val estrellaFugaz by transicion.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 13_000, easing = LinearEasing),
        ),
        label = "estrella-fugaz",
    )
    val nubeA by transicion.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 120_000, easing = LinearEasing),
        ),
        label = "nube-noche-a",
    )
    val nubeB by transicion.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 180_000, easing = LinearEasing),
        ),
        label = "nube-noche-b",
    )

    val estrellas = remember { generarEstrellas() }

    Canvas(modifier = Modifier.fillMaxSize()) {
        val ancho = size.width
        val alto = size.height

        // Cielo nocturno profundo con un leve resplandor violeta en el horizonte.
        drawRect(
            brush = Brush.verticalGradient(
                0f to Color(0xFF050A1F),
                0.30f to Color(0xFF0A1236),
                0.62f to Color(0xFF161E4E),
                1f to Color(0xFF352A63),
            ),
            size = size,
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0x335B6CFF), Color(0x165B6CFF), Color.Transparent),
                center = Offset(ancho * 0.18f, alto * 0.92f),
                radius = ancho * 0.85f,
            ),
            radius = ancho * 0.85f,
            center = Offset(ancho * 0.18f, alto * 0.92f),
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0x2E9D7BFF), Color.Transparent),
                center = Offset(ancho * 0.88f, alto * 0.88f),
                radius = ancho * 0.7f,
            ),
            radius = ancho * 0.7f,
            center = Offset(ancho * 0.88f, alto * 0.88f),
        )

        // Estrellas que titilan.
        estrellas.forEachIndexed { indice, estrella ->
            val pulso = 0.5f + 0.5f * sin(((centelleo + estrella.fase) * 2f * PI).toDouble()).toFloat()
            val alfa = estrella.alfa * (0.35f + 0.65f * pulso)
            val centro = Offset(estrella.x * ancho, estrella.y * alto * 0.9f)
            val radio = estrella.radioDp.dp.toPx()
            val colorEstrella = if (indice % 5 == 0) Color(0xFFFFF1B8) else Color.White

            if (estrella.radioDp >= 2.15f) {
                val largo = radio * 3.1f
                val alfaBrillo = alfa * 0.75f
                drawLine(
                    color = colorEstrella.copy(alpha = alfaBrillo),
                    start = Offset(centro.x - largo, centro.y),
                    end = Offset(centro.x + largo, centro.y),
                    strokeWidth = 1.1.dp.toPx(),
                    cap = StrokeCap.Round,
                )
                drawLine(
                    color = colorEstrella.copy(alpha = alfaBrillo),
                    start = Offset(centro.x, centro.y - largo),
                    end = Offset(centro.x, centro.y + largo),
                    strokeWidth = 1.1.dp.toPx(),
                    cap = StrokeCap.Round,
                )
            }
            drawCircle(
                color = colorEstrella.copy(alpha = alfa),
                radius = radio,
                center = centro,
            )
        }

        // Estrella fugaz que cruza cada cierto tiempo.
        val tFugaz = estrellaFugaz
        if (tFugaz in 0.02f..0.24f) {
            val avance = (tFugaz - 0.02f) / 0.22f
            val inicio = Offset(ancho * 0.08f, alto * 0.06f)
            val fin = Offset(ancho * 0.58f, alto * 0.30f)
            val cabeza = Offset(
                inicio.x + (fin.x - inicio.x) * avance,
                inicio.y + (fin.y - inicio.y) * avance,
            )
            val cola = Offset(
                cabeza.x - (fin.x - inicio.x) * 0.18f,
                cabeza.y - (fin.y - inicio.y) * 0.18f,
            )
            val alfaFugaz = sin(avance * PI).toFloat().coerceIn(0f, 1f)
            drawLine(
                brush = Brush.linearGradient(
                    colors = listOf(Color.Transparent, Color.White.copy(alpha = 0.85f * alfaFugaz)),
                    start = cola,
                    end = cabeza,
                ),
                start = cola,
                end = cabeza,
                strokeWidth = 2.6.dp.toPx(),
                cap = StrokeCap.Round,
            )
            drawCircle(
                color = Color.White.copy(alpha = alfaFugaz),
                radius = 2.4.dp.toPx(),
                center = cabeza,
            )
        }

        // Nubes nocturnas muy suaves.
        dibujarNube(
            progreso = nubeA,
            desfase = 0.22f,
            centroY = alto * 0.36f,
            escala = ancho / 390f * 1.15f,
            color = Color(0xFF9FB4FF),
            alpha = 0.11f,
            anchoPantalla = ancho,
        )
        dibujarNube(
            progreso = nubeB,
            desfase = 0.68f,
            centroY = alto * 0.67f,
            escala = ancho / 390f * 0.85f,
            color = Color(0xFFB9A8FF),
            alpha = 0.09f,
            anchoPantalla = ancho,
        )

        // Luna creciente con resplandor y flotación mínima.
        val radioLuna = 46.dp.toPx()
        val flotacion = sin(faseLuna * 2.0 * PI).toFloat() * 4.dp.toPx()
        val centroLuna = Offset(ancho * 0.80f, alto * 0.115f + flotacion)
        val radioHaloLuna = radioLuna * (2.9f + 0.25f * sin(faseLuna * 2.0 * PI).toFloat())
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color(0x55FFF2B0),
                    Color(0x24FFF2B0),
                    Color(0x0AFFF2B0),
                    Color.Transparent,
                ),
                center = centroLuna,
                radius = radioHaloLuna,
            ),
            radius = radioHaloLuna,
            center = centroLuna,
        )
        val luna = Path().apply {
            fillType = PathFillType.EvenOdd
            addOval(
                Rect(
                    left = centroLuna.x - radioLuna,
                    top = centroLuna.y - radioLuna,
                    right = centroLuna.x + radioLuna,
                    bottom = centroLuna.y + radioLuna,
                ),
            )
            val corteCentro = Offset(
                centroLuna.x + radioLuna * 0.44f,
                centroLuna.y - radioLuna * 0.22f,
            )
            val corteRadio = radioLuna * 0.88f
            addOval(
                Rect(
                    left = corteCentro.x - corteRadio,
                    top = corteCentro.y - corteRadio,
                    right = corteCentro.x + corteRadio,
                    bottom = corteCentro.y + corteRadio,
                ),
            )
        }
        drawPath(
            path = luna,
            brush = Brush.linearGradient(
                colors = listOf(Color(0xFFFFFDEB), Color(0xFFFDE68A)),
                start = Offset(centroLuna.x - radioLuna, centroLuna.y - radioLuna),
                end = Offset(centroLuna.x + radioLuna, centroLuna.y + radioLuna),
            ),
        )
    }
}

private data class Estrella(
    val x: Float,
    val y: Float,
    val radioDp: Float,
    val fase: Float,
    val alfa: Float,
)

private fun generarEstrellas(): List<Estrella> {
    val random = Random(2026)
    return List(90) {
        Estrella(
            x = random.nextFloat(),
            y = random.nextFloat(),
            radioDp = 0.75f + random.nextFloat() * 1.85f,
            fase = random.nextFloat(),
            alfa = 0.55f + random.nextFloat() * 0.45f,
        )
    }
}

private fun DrawScope.dibujarNube(
    progreso: Float,
    desfase: Float,
    centroY: Float,
    escala: Float,
    color: Color,
    alpha: Float,
    anchoPantalla: Float,
) {
    val ancho = 150f * escala
    val alto = 46f * escala
    val recorrido = anchoPantalla + ancho * 2.4f
    val x = ((progreso + desfase) % 1f) * recorrido - ancho * 1.2f
    val baseY = centroY

    // Base alargada de la nube.
    drawRoundRect(
        color = color.copy(alpha = alpha * 0.94f),
        topLeft = Offset(x - ancho * 0.46f, baseY - alto * 0.06f),
        size = Size(ancho * 0.92f, alto * 0.42f),
        cornerRadius = CornerRadius(alto * 0.21f, alto * 0.21f),
    )
    // Copos redondeados.
    drawCircle(
        color = color.copy(alpha = alpha * 0.92f),
        radius = alto * 0.36f,
        center = Offset(x - ancho * 0.30f, baseY - alto * 0.02f),
    )
    drawCircle(
        color = color.copy(alpha = alpha),
        radius = alto * 0.50f,
        center = Offset(x - ancho * 0.10f, baseY - alto * 0.24f),
    )
    drawCircle(
        color = color.copy(alpha = alpha),
        radius = alto * 0.40f,
        center = Offset(x + ancho * 0.12f, baseY - alto * 0.16f),
    )
    drawCircle(
        color = color.copy(alpha = alpha * 0.9f),
        radius = alto * 0.29f,
        center = Offset(x + ancho * 0.30f, baseY - alto * 0.01f),
    )
}

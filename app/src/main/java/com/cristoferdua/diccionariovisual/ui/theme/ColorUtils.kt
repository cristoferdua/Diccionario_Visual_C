package com.cristoferdua.diccionariovisual.ui.theme

import androidx.compose.ui.graphics.Color

fun colorDesdeHex(hex: String, respaldo: Color = Color(0xFFF59E0B)): Color = try {
    Color(android.graphics.Color.parseColor(hex))
} catch (_: Exception) {
    respaldo
}

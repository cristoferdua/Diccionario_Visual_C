package com.cristoferdua.diccionariovisual.data

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json

class ContentRepository(private val context: Context) {

    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
    }

    suspend fun cargar(): Result<Lexicon> = withContext(Dispatchers.IO) {
        runCatching {
            val crudo = context.assets.open("lexicon.json")
                .bufferedReader(Charsets.UTF_8)
                .use { it.readText() }
            val lexicon = json.decodeFromString<Lexicon>(crudo)
            require(lexicon.palabras.isNotEmpty()) {
                "El archivo de contenido no contiene palabras."
            }
            require(lexicon.categorias.isNotEmpty()) {
                "El archivo de contenido no contiene categorías."
            }
            lexicon
        }
    }
}

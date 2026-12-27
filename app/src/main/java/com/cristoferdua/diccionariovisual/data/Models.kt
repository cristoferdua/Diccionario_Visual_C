package com.cristoferdua.diccionariovisual.data

import kotlinx.serialization.Serializable

@Serializable
data class Lexicon(
    val version: String = "",
    val actualizado: String = "",
    val categorias: List<Categoria> = emptyList(),
    val palabras: List<Palabra> = emptyList(),
)

@Serializable
data class Categoria(
    val id: String,
    val nombreEs: String,
    val nombreEn: String = "",
    val nombreQu: String = "",
    val icono: String = "",
    val color: String = "#F59E0B",
)

@Serializable
data class Palabra(
    val id: String,
    val categoria: String,
    val es: String,
    val en: String = "",
    val qu: String = "",
    val variedadQuechua: String = "",
    val imagen: String = "",
    val audio: AudioSet = AudioSet(),
    val alt: AltSet = AltSet(),
    val estado: String = "borrador",
    val licenciaImagen: String = "",
    val licenciaAudio: String = "",
    val validadoPor: String = "",
    val fechaValidacion: String = "",
    val observaciones: String = "",
)

@Serializable
data class AudioSet(
    val es: String = "",
    val en: String = "",
    val qu: String = "",
)

@Serializable
data class AltSet(
    val es: String = "",
    val en: String = "",
    val qu: String = "",
)

enum class ModoTema(val clave: String, val etiqueta: String) {
    SISTEMA("sistema", "Automático"),
    CLARO("claro", "Día"),
    OSCURO("oscuro", "Noche");

    companion object {
        fun desdeClave(clave: String?): ModoTema =
            entries.firstOrNull { it.clave == clave } ?: SISTEMA
    }
}

enum class Idioma(val etiqueta: String, val nombre: String) {
    ES("ES", "Español"),
    QU("QU", "Quechua"),
    EN("EN", "Inglés");

    val clave: String get() = name.lowercase()
}

fun Palabra.texto(idioma: Idioma): String = when (idioma) {
    Idioma.ES -> es
    Idioma.QU -> qu
    Idioma.EN -> en
}

fun Palabra.audio(idioma: Idioma): String = when (idioma) {
    Idioma.ES -> audio.es
    Idioma.QU -> audio.qu
    Idioma.EN -> audio.en
}

fun Palabra.alt(idioma: Idioma): String = when (idioma) {
    Idioma.ES -> alt.es
    Idioma.QU -> alt.qu
    Idioma.EN -> alt.en
}

/** Texto alternativo para accesibilidad; si falta, usa la propia palabra. */
fun Palabra.altEfectivo(idioma: Idioma): String = alt(idioma).ifBlank { texto(idioma) }

/** Una entrada solo se considera validada cuando está aprobada y tiene quechua. */
val Palabra.estaValidada: Boolean
    get() = estado == "aprobado" && texto(Idioma.QU).isNotBlank()

fun Lexicon.categoriaPorId(id: String): Categoria? = categorias.firstOrNull { it.id == id }

fun Lexicon.palabrasDe(categoriaId: String): List<Palabra> =
    palabras.filter { it.categoria == categoriaId }

fun Lexicon.palabraPorId(id: String): Palabra? = palabras.firstOrNull { it.id == id }

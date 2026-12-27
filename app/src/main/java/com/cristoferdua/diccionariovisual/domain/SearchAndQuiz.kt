package com.cristoferdua.diccionariovisual.domain

import com.cristoferdua.diccionariovisual.data.Idioma
import com.cristoferdua.diccionariovisual.data.Palabra
import com.cristoferdua.diccionariovisual.data.audio
import com.cristoferdua.diccionariovisual.data.texto
import java.text.Normalizer
import java.util.Locale
import kotlin.random.Random

/** Búsqueda local tolerante a mayúsculas, tildes y diacríticos. */
object Buscador {

    private val marcas = Regex("\\p{Mn}+")

    fun normalizar(texto: String): String =
        Normalizer.normalize(texto.trim().lowercase(Locale.ROOT), Normalizer.Form.NFD)
            .replace(marcas, "")

    fun buscar(palabras: List<Palabra>, consulta: String): List<Palabra> {
        val q = normalizar(consulta)
        if (q.isEmpty()) return emptyList()
        val empiezan = ArrayList<Palabra>()
        val contienen = ArrayList<Palabra>()
        for (palabra in palabras) {
            val campos = listOf(palabra.es, palabra.en, palabra.qu)
            when {
                campos.any { normalizar(it).startsWith(q) } -> empiezan.add(palabra)
                campos.any { normalizar(it).contains(q) } -> contienen.add(palabra)
            }
        }
        return empiezan + contienen
    }
}

data class RondaQuiz(val objetivo: Palabra, val opciones: List<Palabra>)

/** Genera rondas de "escucha y encuentra" usando solo contenido con audio. */
object QuizGenerator {

    fun jugables(
        todas: List<Palabra>,
        idioma: Idioma,
        categoriaId: String? = null,
    ): List<Palabra> = todas.filter { palabra ->
        palabra.es.isNotBlank() &&
            palabra.imagen.isNotBlank() &&
            palabra.texto(idioma).isNotBlank() &&
            palabra.audio(idioma).isNotBlank() &&
            (categoriaId == null || palabra.categoria == categoriaId)
    }

    fun idiomasDisponibles(todas: List<Palabra>): List<Idioma> =
        Idioma.entries.filter { idioma ->
            jugables(todas, idioma).isNotEmpty()
        }

    fun idiomasJugables(
        todas: List<Palabra>,
        minimoOpciones: Int = 4,
    ): List<Idioma> =
        Idioma.entries.filter { idioma ->
            jugables(todas, idioma).size >= minimoOpciones
        }

    fun generarRonda(
        todas: List<Palabra>,
        idioma: Idioma,
        categoriaId: String? = null,
        objetivoId: String? = null,
        evitarId: String? = null,
        cantidadOpciones: Int = 4,
        random: Random = Random.Default,
    ): RondaQuiz? {
        if (cantidadOpciones < 2) return null
        val jugables = jugables(todas, idioma, categoriaId)
        if (jugables.size < cantidadOpciones) return null

        val candidatos = cuandoNoRepetir(jugables, evitarId, objetivoId)
        val objetivo = objetivoId?.let { id -> jugables.firstOrNull { it.id == id } }
            ?: candidatos.random(random)

        val mismoGrupo = jugables
            .filter { it.categoria == objetivo.categoria && it.id != objetivo.id }
            .shuffled(random)
        val otros = jugables
            .filter { it.categoria != objetivo.categoria && it.id != objetivo.id }
            .shuffled(random)
        val distractores = (mismoGrupo + otros)
            .distinctBy { it.id }
            .take(cantidadOpciones - 1)
        if (distractores.size < cantidadOpciones - 1) return null

        return RondaQuiz(
            objetivo = objetivo,
            opciones = (distractores + objetivo).shuffled(random),
        )
    }

    private fun cuandoNoRepetir(
        jugables: List<Palabra>,
        evitarId: String?,
        objetivoId: String?,
    ): List<Palabra> {
        if (objetivoId != null) return jugables
        val sinAnterior = jugables.filter { it.id != evitarId }
        return sinAnterior.ifEmpty { jugables }
    }
}

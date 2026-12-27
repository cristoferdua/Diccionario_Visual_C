package com.cristoferdua.diccionariovisual.domain

import com.cristoferdua.diccionariovisual.data.Idioma
import com.cristoferdua.diccionariovisual.data.Palabra
import com.cristoferdua.diccionariovisual.data.texto
import kotlin.random.Random

/** Ronda de "Adivina la palabra": una imagen y cuatro palabras para elegir. */
data class RondaVisual(
    val objetivo: Palabra,
    val opciones: List<Palabra>,
)

/** Ronda de "El intruso": tres imágenes de una categoría y una de otra. */
data class RondaIntruso(
    val intruso: Palabra,
    val opciones: List<Palabra>,
    val categoriaGrupo: String,
    val categoriaIntruso: String,
)

/**
 * Genera rondas de "Adivina la palabra" (imagen -> palabra).
 * No necesita audio; solo texto e imagen en el idioma elegido.
 */
object VisualQuizGenerator {

    fun jugables(
        todas: List<Palabra>,
        idioma: Idioma,
        categoriaId: String? = null,
    ): List<Palabra> = todas.filter { palabra ->
        palabra.es.isNotBlank() &&
            palabra.imagen.isNotBlank() &&
            palabra.texto(idioma).isNotBlank() &&
            (categoriaId == null || palabra.categoria == categoriaId)
    }

    fun idiomasJugables(
        todas: List<Palabra>,
        minimoOpciones: Int = 4,
    ): List<Idioma> = Idioma.entries.filter { idioma ->
        jugables(todas, idioma).size >= minimoOpciones
    }

    fun generarRonda(
        todas: List<Palabra>,
        idioma: Idioma,
        categoriaId: String? = null,
        evitarId: String? = null,
        cantidadOpciones: Int = 4,
        random: Random = Random.Default,
    ): RondaVisual? {
        if (cantidadOpciones < 2) return null
        val jugables = jugables(todas, idioma, categoriaId)
        if (jugables.size < cantidadOpciones) return null

        val sinAnterior = jugables.filter { it.id != evitarId }
        val candidatos = sinAnterior.ifEmpty { jugables }
        val objetivo = candidatos.random(random)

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

        return RondaVisual(
            objetivo = objetivo,
            opciones = (distractores + objetivo).shuffled(random),
        )
    }
}

/**
 * Genera rondas de "El intruso": elige una categoría con al menos 3 palabras,
 * toma 3 de ellas y una palabra de otra categoría como intrusa.
 */
object IntrusoGenerator {

    fun generarRonda(
        todas: List<Palabra>,
        evitarId: String? = null,
        random: Random = Random.Default,
    ): RondaIntruso? {
        val disponibles = todas.filter { it.imagen.isNotBlank() && it.es.isNotBlank() }
        val porCategoria = disponibles.groupBy { it.categoria }
        val gruposPosibles = porCategoria.filterValues { it.size >= 3 }
        if (gruposPosibles.size < 2) return null

        val todosLosPares = buildList {
            for ((grupoId, _) in gruposPosibles) {
                for ((otraId, palabrasOtra) in porCategoria) {
                    if (otraId == grupoId) continue
                    for (palabra in palabrasOtra) {
                        add(grupoId to palabra)
                    }
                }
            }
        }
        if (todosLosPares.isEmpty()) return null

        val sinAnterior = todosLosPares.filter { it.second.id != evitarId }
        val (categoriaGrupo, intruso) = (sinAnterior.ifEmpty { todosLosPares }).random(random)

        val grupo = porCategoria.getValue(categoriaGrupo)
            .filter { it.id != intruso.id }
            .shuffled(random)
            .take(3)
        if (grupo.size < 3) return null

        return RondaIntruso(
            intruso = intruso,
            opciones = (grupo + intruso).shuffled(random),
            categoriaGrupo = categoriaGrupo,
            categoriaIntruso = intruso.categoria,
        )
    }
}

/** Selecciona palabras para el tablero de parejas del juego de memoria. */
object MemoriaGenerator {

    fun palabrasParaTablero(
        todas: List<Palabra>,
        cantidadParejas: Int = 4,
        random: Random = Random.Default,
    ): List<Palabra>? {
        if (cantidadParejas < 2) return null
        val disponibles = todas.filter {
            it.imagen.isNotBlank() && it.es.isNotBlank() && it.en.isNotBlank()
        }
        if (disponibles.size < cantidadParejas) return null

        val grupos = disponibles.groupBy { it.categoria }
        val categoriasConSuficientes = grupos.values.filter { it.size >= cantidadParejas }
        val base = if (categoriasConSuficientes.isNotEmpty()) {
            categoriasConSuficientes.random(random)
        } else {
            disponibles
        }
        if (base.size < cantidadParejas) return null

        return base.shuffled(random).take(cantidadParejas)
    }
}

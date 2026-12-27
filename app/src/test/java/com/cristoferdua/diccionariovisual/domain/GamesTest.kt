package com.cristoferdua.diccionariovisual.domain

import com.cristoferdua.diccionariovisual.data.Idioma
import com.cristoferdua.diccionariovisual.data.Palabra
import kotlin.random.Random
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class VisualQuizGeneratorTest {

    private fun palabra(
        id: String,
        categoria: String,
        es: String,
        en: String = "en-$id",
        imagen: String = "images/$id.svg",
    ) = Palabra(
        id = id,
        categoria = categoria,
        es = es,
        en = en,
        imagen = imagen,
    )

    private val palabras = buildList {
        listOf("perro", "gato", "vaca", "pato", "pez").forEachIndexed { indice, es ->
            add(palabra("a${indice + 1}", "animales", es))
        }
        listOf("pan", "queso", "uva", "pera").forEachIndexed { indice, es ->
            add(palabra("b${indice + 1}", "alimentos", es))
        }
    }

    @Test
    fun soloHabilitaIdiomasConTextoEnLasPalabras() {
        val disponibles = VisualQuizGenerator.idiomasJugables(palabras)
        assertEquals(listOf(Idioma.ES, Idioma.EN), disponibles)
        assertFalse(Idioma.QU in disponibles)
    }

    @Test
    fun rondaTieneCuatroOpcionesUnicasEIncluyeElObjetivo() {
        val ronda = VisualQuizGenerator.generarRonda(
            todas = palabras,
            idioma = Idioma.ES,
            random = Random(42),
        )
        assertNotNull(ronda)
        val r = ronda!!
        assertEquals(4, r.opciones.size)
        assertEquals(4, r.opciones.map { it.id }.toSet().size)
        assertTrue(r.objetivo in r.opciones)
        assertTrue(r.opciones.all { it.textoTest(Idioma.ES).isNotBlank() })
    }

    @Test
    fun evitaRepetirElObjetivoAnteriorCuandoHayAlternativas() {
        repeat(10) { semilla ->
            val ronda = VisualQuizGenerator.generarRonda(
                todas = palabras,
                idioma = Idioma.ES,
                evitarId = "a1",
                random = Random(semilla),
            )
            assertNotNull(ronda)
            assertTrue(ronda!!.objetivo.id != "a1")
        }
    }

    @Test
    fun respetaLaCategoriaCuandoSeFiltra() {
        val ronda = VisualQuizGenerator.generarRonda(
            todas = palabras,
            idioma = Idioma.ES,
            categoriaId = "animales",
            random = Random(7),
        )
        assertNotNull(ronda)
        assertTrue(ronda!!.opciones.all { it.categoria == "animales" })
    }

    @Test
    fun devuelveNullSiNoHaySuficientesPalabrasConImagenYTexto() {
        val pocas = palabras.take(3)
        assertNull(VisualQuizGenerator.generarRonda(pocas, Idioma.ES, random = Random(1)))

        val sinImagen = palabras.map { it.copy(imagen = "") }
        assertNull(VisualQuizGenerator.generarRonda(sinImagen, Idioma.ES, random = Random(1)))
    }

    @Test
    fun enQuechuaSinTextoNoGeneraRonda() {
        assertNull(VisualQuizGenerator.generarRonda(palabras, Idioma.QU, random = Random(1)))
    }
}

class IntrusoGeneratorTest {

    private fun palabra(id: String, categoria: String) = Palabra(
        id = id,
        categoria = categoria,
        es = "palabra-$id",
        en = "word-$id",
        imagen = "images/$id.svg",
    )

    private val palabras = buildList {
        listOf("a1", "a2", "a3", "a4", "a5").forEach { add(palabra(it, "animales")) }
        listOf("b1", "b2", "b3", "b4", "b5").forEach { add(palabra(it, "alimentos")) }
        listOf("c1", "c2", "c3", "c4", "c5").forEach { add(palabra(it, "naturaleza")) }
    }

    @Test
    fun rondaTieneTresDelMismoGrupoYUnIntrusoDeOtraCategoria() {
        repeat(20) { semilla ->
            val ronda = IntrusoGenerator.generarRonda(palabras, random = Random(semilla))
            assertNotNull(ronda)
            val r = ronda!!
            assertEquals(4, r.opciones.size)
            assertEquals(4, r.opciones.map { it.id }.toSet().size)
            assertTrue(r.intruso in r.opciones)
            assertEquals(3, r.opciones.count { it.categoria == r.categoriaGrupo })
            assertEquals(1, r.opciones.count { it.categoria != r.categoriaGrupo })
            assertTrue(r.categoriaIntruso != r.categoriaGrupo)
            assertTrue(r.intruso.categoria == r.categoriaIntruso)
        }
    }

    @Test
    fun evitaRepetirElIntrusoAnteriorCuandoHayAlternativas() {
        repeat(15) { semilla ->
            val ronda = IntrusoGenerator.generarRonda(
                todas = palabras,
                evitarId = "a1",
                random = Random(semilla),
            )
            assertNotNull(ronda)
            assertTrue(ronda!!.intruso.id != "a1")
        }
    }

    @Test
    fun devuelveNullSiNoHayDosCategoriasConTresPalabras() {
        val incompleto = listOf(
            palabra("a1", "animales"),
            palabra("a2", "animales"),
            palabra("a3", "animales"),
            palabra("b1", "alimentos"),
            palabra("b2", "alimentos"),
        )
        assertNull(IntrusoGenerator.generarRonda(incompleto, random = Random(1)))
    }
}

class MemoriaGeneratorTest {

    private fun palabra(id: String, categoria: String, imagen: String = "images/$id.svg") = Palabra(
        id = id,
        categoria = categoria,
        es = "palabra-$id",
        en = "word-$id",
        imagen = imagen,
    )

    @Test
    fun tableroTieneCuatroPalabrasDistintasConImagen() {
        val palabras = buildList {
            listOf("a1", "a2", "a3", "a4", "a5").forEach { add(palabra(it, "animales")) }
            listOf("b1", "b2", "b3", "b4", "b5").forEach { add(palabra(it, "alimentos")) }
        }
        repeat(15) { semilla ->
            val seleccion = MemoriaGenerator.palabrasParaTablero(
                todas = palabras,
                cantidadParejas = 4,
                random = Random(semilla),
            )
            assertNotNull(seleccion)
            val s = seleccion!!
            assertEquals(4, s.size)
            assertEquals(4, s.map { it.id }.toSet().size)
            assertTrue(s.all { it.imagen.isNotBlank() })
        }
    }

    @Test
    fun tableroEvitaPalabrasSinImagen() {
        val palabras = listOf(
            palabra("a1", "animales", imagen = ""),
            palabra("a2", "animales"),
            palabra("a3", "animales"),
            palabra("b1", "alimentos"),
            palabra("b2", "alimentos"),
        )
        val seleccion = MemoriaGenerator.palabrasParaTablero(
            todas = palabras,
            cantidadParejas = 4,
            random = Random(3),
        )
        assertNotNull(seleccion)
        assertFalse(seleccion!!.any { it.id == "a1" })
    }

    @Test
    fun devuelveNullSiNoHaySuficientesPalabras() {
        val pocas = listOf(
            palabra("a1", "animales"),
            palabra("a2", "animales"),
            palabra("a3", "animales"),
        )
        assertNull(MemoriaGenerator.palabrasParaTablero(pocas, cantidadParejas = 4, random = Random(1)))
    }
}

private fun Palabra.textoTest(idioma: Idioma): String = when (idioma) {
    Idioma.ES -> es
    Idioma.QU -> qu
    Idioma.EN -> en
}

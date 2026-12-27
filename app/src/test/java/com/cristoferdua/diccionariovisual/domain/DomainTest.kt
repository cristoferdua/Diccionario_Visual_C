package com.cristoferdua.diccionariovisual.domain

import com.cristoferdua.diccionariovisual.data.AltSet
import com.cristoferdua.diccionariovisual.data.AudioSet
import com.cristoferdua.diccionariovisual.data.Idioma
import com.cristoferdua.diccionariovisual.data.Palabra
import kotlin.random.Random
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class BuscadorTest {

    private val palabras = listOf(
        Palabra(id = "1", categoria = "alimentos", es = "maíz", en = "corn", qu = "sara"),
        Palabra(id = "2", categoria = "animales", es = "perro", en = "dog"),
        Palabra(id = "3", categoria = "naturaleza", es = "sol", en = "sun"),
        Palabra(id = "4", categoria = "naturaleza", es = "girasol", en = "sunflower"),
        Palabra(id = "5", categoria = "casa", es = "casa", en = "house", qu = "wasi"),
    )

    @Test
    fun normalizarQuitaTildesMayusculasYEspacios() {
        assertEquals("maiz", Buscador.normalizar("  MAÍZ "))
        assertEquals("nino", Buscador.normalizar("niño"))
    }

    @Test
    fun buscarIgnoraTildesYMayusculas() {
        val resultados = Buscador.buscar(palabras, "MAIZ")
        assertEquals(listOf("1"), resultados.map { it.id })
    }

    @Test
    fun buscarFuncionaEnInglesYQuechua() {
        assertEquals(listOf("2"), Buscador.buscar(palabras, "dog").map { it.id })
        assertEquals(listOf("5"), Buscador.buscar(palabras, "wasi").map { it.id })
    }

    @Test
    fun buscarPriorizaPalabrasQueEmpiezanConLaConsulta() {
        val resultados = Buscador.buscar(palabras, "sol")
        assertEquals(listOf("3", "4"), resultados.map { it.id })
    }

    @Test
    fun consultaVaciaNoDevuelveResultados() {
        assertTrue(Buscador.buscar(palabras, "   ").isEmpty())
        assertTrue(Buscador.buscar(palabras, "inexistente").isEmpty())
    }
}

class QuizGeneratorTest {

    private fun palabra(
        id: String,
        categoria: String,
        es: String,
        en: String,
        audioEs: String = "audio/${id}_es.wav",
        audioEn: String = "audio/${id}_en.wav",
    ) = Palabra(
        id = id,
        categoria = categoria,
        es = es,
        en = en,
        imagen = "images/$id.svg",
        audio = AudioSet(es = audioEs, en = audioEn, qu = ""),
        alt = AltSet(es = "Imagen de $es", en = "Picture of $en"),
    )

    private val palabras = buildList {
        listOf("a1" to "perro", "a2" to "gato", "a3" to "vaca", "a4" to "pato", "a5" to "pez")
            .forEach { (id, es) -> add(palabra(id, "animales", es, "animal-$id")) }
        listOf("b1" to "pan", "b2" to "queso", "b3" to "uva", "b4" to "pan2")
            .forEach { (id, es) -> add(palabra(id, "alimentos", es, "food-$id")) }
    }

    @Test
    fun soloHabilitaIdiomasConTextoYAudio() {
        val disponibles = QuizGenerator.idiomasJugables(palabras)
        assertEquals(listOf(Idioma.ES, Idioma.EN), disponibles)
        assertFalse(Idioma.QU in disponibles)
    }

    @Test
    fun noJuegaPalabrasSinAudio() {
        val sinAudio = palabras + palabra("x1", "casa", "casa", "house", audioEs = "", audioEn = "")
        assertFalse(sinAudio.any { it.id == "x1" && it in QuizGenerator.jugables(sinAudio, Idioma.ES) })
    }

    @Test
    fun rondaTieneCuatroOpcionesUnicasYUsaDistractoresDeLaMismaCategoria() {
        val ronda = QuizGenerator.generarRonda(
            todas = palabras,
            idioma = Idioma.ES,
            objetivoId = "a1",
            random = Random(42),
        )
        assertNotNull(ronda)
        val r = ronda!!
        assertEquals("a1", r.objetivo.id)
        assertEquals(4, r.opciones.size)
        assertEquals(4, r.opciones.map { it.id }.toSet().size)
        assertTrue(r.objetivo in r.opciones)
        assertTrue(r.opciones.all { it.categoria == "animales" })
    }

    @Test
    fun evitaRepetirElObjetivoAnteriorCuandoHayAlternativas() {
        repeat(10) { semilla ->
            val ronda = QuizGenerator.generarRonda(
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
    fun devuelveNullSiNoHaySuficientesPalabrasJugables() {
        val pocas = palabras.take(3)
        assertNull(QuizGenerator.generarRonda(pocas, Idioma.ES, random = Random(1)))
    }

    @Test
    fun conIdiomaQuechuaSinAudioNoGeneraRonda() {
        assertNull(QuizGenerator.generarRonda(palabras, Idioma.QU, random = Random(1)))
    }
}

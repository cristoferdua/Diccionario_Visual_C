package com.cristoferdua.diccionariovisual.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import java.io.IOException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "diccionario_prefs")

class PreferencesRepository(private val context: Context) {

    private object Claves {
        val FAVORITOS = stringSetPreferencesKey("favoritos")
        val VISTAS = stringSetPreferencesKey("vistas")
        val SONIDO = booleanPreferencesKey("sonido_activo")
        val TEMA = stringPreferencesKey("modo_tema")
    }

    private val datos: Flow<Preferences> = context.dataStore.data.catch { error ->
        if (error is IOException) emit(emptyPreferences()) else throw error
    }

    val favoritos: Flow<Set<String>> = datos.map { it[Claves.FAVORITOS] ?: emptySet() }
    val vistas: Flow<Set<String>> = datos.map { it[Claves.VISTAS] ?: emptySet() }
    val sonidoActivo: Flow<Boolean> = datos.map { it[Claves.SONIDO] ?: true }
    val modoTema: Flow<ModoTema> = datos.map { ModoTema.desdeClave(it[Claves.TEMA]) }

    suspend fun alternarFavorito(id: String) {
        context.dataStore.edit { prefs ->
            val actuales = prefs[Claves.FAVORITOS] ?: emptySet()
            prefs[Claves.FAVORITOS] = if (id in actuales) actuales - id else actuales + id
        }
    }

    suspend fun marcarVista(id: String) {
        context.dataStore.edit { prefs ->
            val actuales = prefs[Claves.VISTAS] ?: emptySet()
            if (id !in actuales) prefs[Claves.VISTAS] = actuales + id
        }
    }

    suspend fun cambiarSonido(activo: Boolean) {
        context.dataStore.edit { prefs -> prefs[Claves.SONIDO] = activo }
    }

    suspend fun cambiarTema(modo: ModoTema) {
        context.dataStore.edit { prefs -> prefs[Claves.TEMA] = modo.clave }
    }

    suspend fun reiniciarProgreso() {
        context.dataStore.edit { prefs ->
            prefs.remove(Claves.VISTAS)
            prefs.remove(Claves.FAVORITOS)
        }
    }
}

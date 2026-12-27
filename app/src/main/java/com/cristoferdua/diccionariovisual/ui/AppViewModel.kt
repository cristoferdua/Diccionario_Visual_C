package com.cristoferdua.diccionariovisual.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.cristoferdua.diccionariovisual.audio.AudioPlayer
import com.cristoferdua.diccionariovisual.data.ContentRepository
import com.cristoferdua.diccionariovisual.data.Lexicon
import com.cristoferdua.diccionariovisual.data.ModoTema
import com.cristoferdua.diccionariovisual.data.PreferencesRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface EstadoContenido {
    data object Cargando : EstadoContenido
    data class Error(val detalle: String) : EstadoContenido
    data class Listo(val lexicon: Lexicon) : EstadoContenido
}

data class AppUiState(
    val cargando: Boolean = true,
    val error: String? = null,
    val lexicon: Lexicon? = null,
    val favoritos: Set<String> = emptySet(),
    val vistas: Set<String> = emptySet(),
    val sonidoActivo: Boolean = true,
    val modoTema: ModoTema = ModoTema.SISTEMA,
    val mensaje: String? = null,
)

private data class PreferenciasUi(
    val favoritos: Set<String> = emptySet(),
    val vistas: Set<String> = emptySet(),
    val sonidoActivo: Boolean = true,
    val modoTema: ModoTema = ModoTema.SISTEMA,
)

class AppViewModel(application: Application) : AndroidViewModel(application) {

    private val repositorioContenido = ContentRepository(application)
    private val preferencias = PreferencesRepository(application)
    private val reproductor = AudioPlayer(application)

    private val estadoContenido = MutableStateFlow<EstadoContenido>(EstadoContenido.Cargando)
    private val mensaje = MutableStateFlow<String?>(null)

    private val preferenciasUi: Flow<PreferenciasUi> = combine(
        preferencias.favoritos,
        preferencias.vistas,
        preferencias.sonidoActivo,
        preferencias.modoTema,
    ) { favoritos, vistas, sonido, tema ->
        PreferenciasUi(
            favoritos = favoritos,
            vistas = vistas,
            sonidoActivo = sonido,
            modoTema = tema,
        )
    }

    val uiState: StateFlow<AppUiState> = combine(
        estadoContenido,
        preferenciasUi,
        mensaje,
    ) { contenido, prefs, textoMensaje ->
        when (contenido) {
            EstadoContenido.Cargando -> AppUiState(
                cargando = true,
                favoritos = prefs.favoritos,
                vistas = prefs.vistas,
                sonidoActivo = prefs.sonidoActivo,
                modoTema = prefs.modoTema,
                mensaje = textoMensaje,
            )

            is EstadoContenido.Error -> AppUiState(
                cargando = false,
                error = contenido.detalle,
                favoritos = prefs.favoritos,
                vistas = prefs.vistas,
                sonidoActivo = prefs.sonidoActivo,
                modoTema = prefs.modoTema,
                mensaje = textoMensaje,
            )

            is EstadoContenido.Listo -> AppUiState(
                cargando = false,
                lexicon = contenido.lexicon,
                favoritos = prefs.favoritos,
                vistas = prefs.vistas,
                sonidoActivo = prefs.sonidoActivo,
                modoTema = prefs.modoTema,
                mensaje = textoMensaje,
            )
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = AppUiState(),
    )

    init {
        cargarContenido()
        viewModelScope.launch {
            reproductor.eventos.collect { mensaje.value = it }
        }
    }

    fun cargarContenido() {
        viewModelScope.launch {
            estadoContenido.value = EstadoContenido.Cargando
            repositorioContenido.cargar()
                .onSuccess { estadoContenido.value = EstadoContenido.Listo(it) }
                .onFailure {
                    estadoContenido.value = EstadoContenido.Error(
                        it.message ?: "No se pudo leer el archivo de contenido.",
                    )
                }
        }
    }

    fun alternarFavorito(id: String) {
        viewModelScope.launch { preferencias.alternarFavorito(id) }
    }

    fun marcarVista(id: String) {
        viewModelScope.launch { preferencias.marcarVista(id) }
    }

    fun cambiarSonido(activo: Boolean) {
        if (!activo) reproductor.detener()
        viewModelScope.launch { preferencias.cambiarSonido(activo) }
    }

    fun cambiarTema(modo: ModoTema) {
        viewModelScope.launch { preferencias.cambiarTema(modo) }
    }

    fun reiniciarProgreso() {
        viewModelScope.launch {
            preferencias.reiniciarProgreso()
            mensaje.value = "Progreso reiniciado."
        }
    }

    fun reproducir(rutaAudio: String?, etiqueta: String) {
        if (rutaAudio.isNullOrBlank()) {
            mensaje.value = "El audio de $etiqueta aún no está disponible."
            return
        }
        if (!uiState.value.sonidoActivo) {
            mensaje.value = "El sonido está desactivado. Actívalo en Ajustes."
            return
        }
        reproductor.reproducir(rutaAudio, etiqueta)
    }

    fun detenerAudio() {
        reproductor.detener()
    }

    fun notificar(texto: String) {
        mensaje.value = texto
    }

    fun consumirMensaje() {
        mensaje.value = null
    }

    override fun onCleared() {
        reproductor.liberar()
        super.onCleared()
    }
}

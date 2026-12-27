package com.cristoferdua.diccionariovisual.audio

import android.content.Context
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow

/**
 * Controlador de audio local. Reproduce archivos WAV empaquetados en assets/
 * (URI asset:///audio/archivo.wav) y nunca descarga contenido.
 */
class AudioPlayer(context: Context) {

    private val _eventos = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val eventos: SharedFlow<String> = _eventos

    private var etiquetaActual: String = ""

    private val player: ExoPlayer = ExoPlayer.Builder(context).build().apply {
        setAudioAttributes(
            AudioAttributes.Builder()
                .setContentType(C.AUDIO_CONTENT_TYPE_SPEECH)
                .setUsage(C.USAGE_MEDIA)
                .build(),
            true,
        )
        addListener(object : Player.Listener {
            override fun onPlayerError(error: PlaybackException) {
                _eventos.tryEmit("No se pudo reproducir el audio de $etiquetaActual.")
            }
        })
    }

    fun reproducir(rutaAsset: String, etiqueta: String) {
        val ruta = rutaAsset.trimStart('/')
        etiquetaActual = etiqueta
        try {
            player.stop()
            player.clearMediaItems()
            player.setMediaItem(MediaItem.fromUri("asset:///$ruta"))
            player.prepare()
            player.play()
        } catch (_: Exception) {
            _eventos.tryEmit("No se pudo reproducir el audio de $etiqueta.")
        }
    }

    fun detener() {
        player.stop()
    }

    fun liberar() {
        player.release()
    }
}

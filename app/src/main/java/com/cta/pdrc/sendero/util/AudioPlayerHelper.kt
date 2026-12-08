package com.cta.pdrc.sendero.util

import android.media.AudioAttributes
import android.media.MediaPlayer

class AudioPlayerHelper {

    private var mediaPlayer: MediaPlayer? = null
    private var currentSource: String? = null
    private var isPrepared = false

    fun play(
        source: String,
        onPrepared: (durationMs: Int) -> Unit,
        onCompleted: () -> Unit,
        onError: (String) -> Unit
    ) {
        if (currentSource == source && mediaPlayer != null && isPrepared) {
            mediaPlayer?.start()
            return
        }

        stop()
        currentSource = source

        val player = MediaPlayer().apply {
            setAudioAttributes(
                AudioAttributes.Builder()
                    .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .build()
            )
            setOnPreparedListener { mp ->
                isPrepared = true
                onPrepared(mp.duration.coerceAtLeast(0))
                mp.start()
            }
            setOnCompletionListener {
                onCompleted()
            }
            setOnErrorListener { _, _, _ ->
                stop()
                onError("No se pudo reproducir el audio.")
                true
            }
        }

        mediaPlayer = player

        try {
            player.setDataSource(source)
            player.prepareAsync()
        } catch (_: Exception) {
            stop()
            onError("No se pudo cargar el audio.")
        }
    }

    fun pause() {
        if (isPrepared && mediaPlayer?.isPlaying == true) {
            mediaPlayer?.pause()
        }
    }

    fun isPlaying(): Boolean = try {
        isPrepared && mediaPlayer?.isPlaying == true
    } catch (_: Exception) {
        false
    }

    fun getCurrentPositionMs(): Int = try {
        if (isPrepared) mediaPlayer?.currentPosition ?: 0 else 0
    } catch (_: Exception) {
        0
    }

    fun getDurationMs(): Int = try {
        if (isPrepared) mediaPlayer?.duration ?: 0 else 0
    } catch (_: Exception) {
        0
    }

    fun stop() {
        mediaPlayer?.let {
            try {
                if (it.isPlaying) it.stop()
            } catch (_: Exception) {
            }
            try {
                it.reset()
                it.release()
            } catch (_: Exception) {
            }
        }
        mediaPlayer = null
        currentSource = null
        isPrepared = false
    }
}

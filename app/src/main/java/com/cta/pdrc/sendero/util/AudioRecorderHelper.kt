package com.cta.pdrc.sendero.util

import android.content.Context
import android.media.MediaRecorder
import android.os.Build
import java.io.File

class AudioRecorderHelper(private val context: Context) {

    private var recorder: MediaRecorder? = null
    private var outputFile: File? = null

    fun startRecording(): File {
        release()
        val audioDir = File(context.cacheDir, "audio").apply { mkdirs() }
        val file = File(audioDir, "nota_${System.currentTimeMillis()}.m4a")
        outputFile = file

        val mediaRecorder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            MediaRecorder(context)
        } else {
            @Suppress("DEPRECATION")
            MediaRecorder()
        }

        mediaRecorder.apply {
            setAudioSource(MediaRecorder.AudioSource.MIC)
            setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
            setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
            setAudioEncodingBitRate(96_000)
            setAudioSamplingRate(44_100)
            setMaxDuration(15_500)
            setOutputFile(file.absolutePath)
            prepare()
            start()
        }

        recorder = mediaRecorder
        return file
    }

    fun stopRecording(): File? {
        val currentRecorder = recorder ?: return null
        val file = outputFile
        return try {
            currentRecorder.stop()
            currentRecorder.reset()
            currentRecorder.release()
            recorder = null
            if (file != null && file.exists() && file.length() > 0L) file else null
        } catch (_: RuntimeException) {
            try {
                currentRecorder.reset()
                currentRecorder.release()
            } catch (_: Exception) {
            }
            recorder = null
            file?.delete()
            null
        }
    }

    fun release() {
        recorder?.let {
            try {
                it.stop()
            } catch (_: Exception) {
            }
            try {
                it.reset()
                it.release()
            } catch (_: Exception) {
            }
        }
        recorder = null
    }
}

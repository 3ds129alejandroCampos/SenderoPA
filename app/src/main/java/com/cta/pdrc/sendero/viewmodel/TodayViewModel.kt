package com.cta.pdrc.sendero.viewmodel

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.cta.pdrc.sendero.data.model.Feeling
import com.cta.pdrc.sendero.data.repository.ApiResult
import com.cta.pdrc.sendero.data.repository.SenderoRepository
import com.cta.pdrc.sendero.util.AudioPlayerHelper
import com.cta.pdrc.sendero.util.AudioRecorderHelper
import com.cta.pdrc.sendero.util.ImageUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

data class TodayUiState(
    val isRecording: Boolean = false,
    val elapsedMillis: Long = 0L,
    val maxSeconds: Int = 15,
    val recordedAudioFile: File? = null,
    val recordedSeconds: Int = 0,
    val isPreviewPlaying: Boolean = false,
    val previewProgress: Float = 0f,
    val selectedFeeling: Feeling = Feeling.ALEGRE,
    val photoFile: File? = null,
    val isUploading: Boolean = false,
    val errorMessage: String? = null,
    val successMessage: String? = null
) {
    val displaySeconds: Int
        get() = if (isRecording) (elapsedMillis / 1000L).toInt() else recordedSeconds

    val progress: Float
        get() = when {
            isRecording -> (elapsedMillis / (maxSeconds * 1000f)).coerceIn(0f, 1f)
            isPreviewPlaying -> previewProgress
            recordedAudioFile != null -> (recordedSeconds / maxSeconds.toFloat()).coerceIn(0f, 1f)
            else -> 0f
        }
}

class TodayViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = SenderoRepository()
    private val audioRecorder = AudioRecorderHelper(application)
    private val audioPlayer = AudioPlayerHelper()

    private val _uiState = MutableStateFlow(TodayUiState())
    val uiState: StateFlow<TodayUiState> = _uiState.asStateFlow()

    private var timerJob: Job? = null
    private var previewJob: Job? = null

    fun toggleRecording() {
        if (_uiState.value.isRecording) {
            stopRecording()
        } else {
            startRecording()
        }
    }

    private fun startRecording() {
        stopPreview()
        try {
            audioRecorder.startRecording()
            val startTime = System.currentTimeMillis()
            _uiState.update {
                it.copy(
                    isRecording = true,
                    elapsedMillis = 0L,
                    recordedAudioFile = null,
                    recordedSeconds = 0,
                    errorMessage = null,
                    successMessage = null
                )
            }

            timerJob?.cancel()
            timerJob = viewModelScope.launch {
                val maxMillis = _uiState.value.maxSeconds * 1000L
                while (true) {
                    val elapsed = System.currentTimeMillis() - startTime
                    if (elapsed >= maxMillis) {
                        _uiState.update { it.copy(elapsedMillis = maxMillis) }
                        stopRecording()
                        break
                    }
                    _uiState.update { it.copy(elapsedMillis = elapsed) }
                    delay(100L)
                }
            }
        } catch (_: Exception) {
            _uiState.update {
                it.copy(
                    isRecording = false,
                    errorMessage = "No se pudo iniciar la grabación. Verifica el permiso del micrófono."
                )
            }
        }
    }

    fun stopRecording() {
        if (!_uiState.value.isRecording) return
        timerJob?.cancel()
        timerJob = null
        val elapsedSeconds = ((_uiState.value.elapsedMillis + 500L) / 1000L)
            .toInt()
            .coerceIn(1, _uiState.value.maxSeconds)
        val file = audioRecorder.stopRecording()

        if (file == null) {
            _uiState.update {
                it.copy(
                    isRecording = false,
                    elapsedMillis = 0L,
                    recordedAudioFile = null,
                    recordedSeconds = 0,
                    errorMessage = "La grabación fue demasiado corta. Intenta hablar al menos 1 segundo."
                )
            }
        } else {
            _uiState.update {
                it.copy(
                    isRecording = false,
                    recordedAudioFile = file,
                    recordedSeconds = elapsedSeconds,
                    errorMessage = null
                )
            }
        }
    }

    fun togglePreview() {
        val file = _uiState.value.recordedAudioFile ?: return
        if (_uiState.value.isRecording) return

        if (_uiState.value.isPreviewPlaying) {
            stopPreview()
        } else {
            audioPlayer.play(
                source = file.absolutePath,
                onPrepared = {
                    _uiState.update { it.copy(isPreviewPlaying = true, previewProgress = 0f) }
                    startPreviewTicker()
                },
                onCompleted = {
                    stopPreview()
                },
                onError = { msg ->
                    stopPreview()
                    _uiState.update { it.copy(errorMessage = msg) }
                }
            )
        }
    }

    private fun startPreviewTicker() {
        previewJob?.cancel()
        previewJob = viewModelScope.launch {
            while (audioPlayer.isPlaying()) {
                val duration = audioPlayer.getDurationMs().coerceAtLeast(1)
                val pos = audioPlayer.getCurrentPositionMs()
                _uiState.update {
                    it.copy(previewProgress = (pos.toFloat() / duration).coerceIn(0f, 1f))
                }
                delay(100L)
            }
        }
    }

    private fun stopPreview() {
        previewJob?.cancel()
        previewJob = null
        audioPlayer.stop()
        _uiState.update { it.copy(isPreviewPlaying = false, previewProgress = 0f) }
    }

    fun selectFeeling(feeling: Feeling) {
        _uiState.update { it.copy(selectedFeeling = feeling, errorMessage = null) }
    }

    fun setPhotoFromUri(uri: Uri) {
        viewModelScope.launch {
            val file = withContext(Dispatchers.IO) {
                ImageUtils.prepareUploadImage(getApplication(), uri)
            }
            if (file != null) {
                _uiState.update { it.copy(photoFile = file, errorMessage = null) }
            } else {
                _uiState.update { it.copy(errorMessage = "No se pudo procesar la foto seleccionada.") }
            }
        }
    }

    fun removePhoto() {
        _uiState.update { it.copy(photoFile = null) }
    }

    fun saveDay(userId: String, onSaved: () -> Unit) {
        val state = _uiState.value
        if (state.isRecording) {
            stopRecording()
        }
        stopPreview()

        val audioFile = _uiState.value.recordedAudioFile
        if (audioFile == null || !audioFile.exists()) {
            _uiState.update {
                it.copy(errorMessage = "Graba primero tu nota de voz para guardar tu día.")
            }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isUploading = true, errorMessage = null, successMessage = null) }
            when (
                val result = repository.createRegister(
                    userId = userId,
                    feeling = _uiState.value.selectedFeeling,
                    audioFile = audioFile,
                    imageFile = _uiState.value.photoFile
                )
            ) {
                is ApiResult.Success -> {
                    _uiState.update {
                        TodayUiState(
                            selectedFeeling = it.selectedFeeling,
                            successMessage = "¡Tu día se guardó con éxito!"
                        )
                    }
                    onSaved()
                }

                is ApiResult.Error -> {
                    _uiState.update {
                        it.copy(isUploading = false, errorMessage = result.message)
                    }
                }
            }
        }
    }

    fun clearMessages() {
        _uiState.update { it.copy(errorMessage = null, successMessage = null) }
    }

    override fun onCleared() {
        super.onCleared()
        timerJob?.cancel()
        previewJob?.cancel()
        audioRecorder.release()
        audioPlayer.stop()
    }
}

package com.cta.pdrc.sendero.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cta.pdrc.sendero.data.model.RegisterResponse
import com.cta.pdrc.sendero.data.repository.ApiResult
import com.cta.pdrc.sendero.data.repository.SenderoRepository
import com.cta.pdrc.sendero.util.AudioPlayerHelper
import com.cta.pdrc.sendero.util.DateUtils
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class CalendarUiState(
    val registers: List<RegisterResponse> = emptyList(),
    val registersByDate: Map<String, RegisterResponse> = emptyMap(),
    val selectedDate: String = DateUtils.todayIsoDate(),
    val selectedRegister: RegisterResponse? = null,
    val totalDays: Int = 0,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val isPlaying: Boolean = false,
    val isBuffering: Boolean = false,
    val currentSeconds: Int = 0,
    val totalSeconds: Int = 0,
    val playbackProgress: Float = 0f
)

class CalendarViewModel : ViewModel() {

    private val repository = SenderoRepository()
    private val audioPlayer = AudioPlayerHelper()

    private val _uiState = MutableStateFlow(CalendarUiState())
    val uiState: StateFlow<CalendarUiState> = _uiState.asStateFlow()

    private var playbackTickerJob: Job? = null

    fun loadRegisters(userId: String) {
        stopPlayback()
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            when (val result = repository.getRegistersByUser(userId)) {
                is ApiResult.Success -> {
                    val list = result.data
                    val byDate = linkedMapOf<String, RegisterResponse>()
                    // List is sorted desc by date; keep most recent entry per day
                    for (item in list) {
                        val key = item.createdAt.take(10)
                        if (!byDate.containsKey(key)) {
                            byDate[key] = item
                        }
                    }

                    val currentSelected = _uiState.value.selectedDate
                    val resolvedDate = when {
                        byDate.containsKey(currentSelected) -> currentSelected
                        list.isNotEmpty() -> list.first().createdAt.take(10)
                        else -> DateUtils.todayIsoDate()
                    }

                    _uiState.update {
                        it.copy(
                            registers = list,
                            registersByDate = byDate,
                            selectedDate = resolvedDate,
                            selectedRegister = byDate[resolvedDate],
                            totalDays = byDate.size,
                            isLoading = false,
                            errorMessage = null
                        )
                    }
                }

                is ApiResult.Error -> {
                    _uiState.update {
                        it.copy(isLoading = false, errorMessage = result.message)
                    }
                }
            }
        }
    }

    fun selectDate(isoDate: String) {
        stopPlayback()
        _uiState.update { state ->
            state.copy(
                selectedDate = isoDate,
                selectedRegister = state.registersByDate[isoDate],
                errorMessage = null
            )
        }
    }

    fun togglePlaySelectedAudio() {
        val register = _uiState.value.selectedRegister ?: return
        val audioUrl = register.audio
        if (audioUrl.isBlank()) return

        if (_uiState.value.isPlaying) {
            audioPlayer.pause()
            playbackTickerJob?.cancel()
            _uiState.update { it.copy(isPlaying = false, isBuffering = false) }
            return
        }

        _uiState.update { it.copy(isBuffering = true, errorMessage = null) }
        audioPlayer.play(
            source = audioUrl,
            onPrepared = { durationMs ->
                val totalSec = ((durationMs + 500) / 1000).coerceAtLeast(1)
                _uiState.update {
                    it.copy(
                        isPlaying = true,
                        isBuffering = false,
                        totalSeconds = totalSec
                    )
                }
                startPlaybackTicker()
            },
            onCompleted = {
                playbackTickerJob?.cancel()
                _uiState.update {
                    it.copy(
                        isPlaying = false,
                        isBuffering = false,
                        currentSeconds = 0,
                        playbackProgress = 0f
                    )
                }
            },
            onError = { msg ->
                stopPlayback()
                _uiState.update { it.copy(errorMessage = msg) }
            }
        )

        // If already prepared and resumed immediately
        if (audioPlayer.isPlaying()) {
            val totalSec = ((audioPlayer.getDurationMs() + 500) / 1000).coerceAtLeast(1)
            _uiState.update {
                it.copy(isPlaying = true, isBuffering = false, totalSeconds = totalSec)
            }
            startPlaybackTicker()
        }
    }

    private fun startPlaybackTicker() {
        playbackTickerJob?.cancel()
        playbackTickerJob = viewModelScope.launch {
            while (audioPlayer.isPlaying()) {
                val duration = audioPlayer.getDurationMs().coerceAtLeast(1)
                val pos = audioPlayer.getCurrentPositionMs()
                _uiState.update {
                    it.copy(
                        currentSeconds = (pos / 1000).coerceAtLeast(0),
                        totalSeconds = ((duration + 500) / 1000).coerceAtLeast(1),
                        playbackProgress = (pos.toFloat() / duration).coerceIn(0f, 1f)
                    )
                }
                delay(150L)
            }
        }
    }

    fun stopPlayback() {
        playbackTickerJob?.cancel()
        playbackTickerJob = null
        audioPlayer.stop()
        _uiState.update {
            it.copy(
                isPlaying = false,
                isBuffering = false,
                currentSeconds = 0,
                totalSeconds = 0,
                playbackProgress = 0f
            )
        }
    }

    override fun onCleared() {
        super.onCleared()
        stopPlayback()
    }
}

package com.focusboard.app.viewmodel

import android.app.Application
import android.os.SystemClock
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.focusboard.app.FocusBoardApp
import com.focusboard.app.data.FocusSessionEntity
import com.focusboard.app.util.Celebration
import com.focusboard.app.util.Celebrations
import com.focusboard.app.util.Dates
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

/**
 * Pomodoro timer. Ticks on SystemClock.elapsedRealtime() so it stays accurate,
 * and keeps running while you browse other tabs (the ViewModel survives navigation).
 */
class FocusViewModel(app: Application) : AndroidViewModel(app) {

    enum class Mode { FOCUS, BREAK }

    data class TimerState(
        val mode: Mode = Mode.FOCUS,
        val totalSeconds: Int = DEFAULT_FOCUS_MINUTES * 60,
        val remainingSeconds: Int = DEFAULT_FOCUS_MINUTES * 60,
        val isRunning: Boolean = false
    )

    val focusOptions = listOf(15, 25, 45, 50)
    val breakOptions = listOf(5, 10, 15)

    private val _state = MutableStateFlow(TimerState())
    val state: StateFlow<TimerState> = _state.asStateFlow()

    private val selectedFocusMin = MutableStateFlow(DEFAULT_FOCUS_MINUTES)
    private val selectedBreakMin = MutableStateFlow(5)

    val focusMinutes: StateFlow<Int> = selectedFocusMin.asStateFlow()
    val breakMinutes: StateFlow<Int> = selectedBreakMin.asStateFlow()

    val sessionsToday: StateFlow<List<FocusSessionEntity>> =
        focusDaoSafe().observeSince(Dates.startOfTodayMillis())
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _celebration = MutableStateFlow<Celebration?>(null)
    val celebration: StateFlow<Celebration?> = _celebration.asStateFlow()

    private var endElapsedRealtime = 0L
    private var ticker: Job? = null

    fun dismissCelebration() {
        _celebration.value = null
    }

    fun start() {
        if (_state.value.isRunning) return
        beginTicker()
    }

    fun pause() {
        if (!_state.value.isRunning) return
        val remainingMs = endElapsedRealtime - SystemClock.elapsedRealtime()
        val secs = (remainingMs / 1000L).toInt().coerceIn(0, _state.value.totalSeconds)
        ticker?.cancel()
        _state.update { it.copy(isRunning = false, remainingSeconds = secs) }
    }

    fun reset() {
        ticker?.cancel()
        val mode = _state.value.mode
        val mins = if (mode == Mode.FOCUS) selectedFocusMin.value else selectedBreakMin.value
        _state.value = TimerState(
            mode = mode,
            totalSeconds = mins * 60,
            remainingSeconds = mins * 60,
            isRunning = false
        )
    }

    /** Jump to the next phase without logging a session. */
    fun skip() {
        ticker?.cancel()
        val mode = _state.value.mode
        if (mode == Mode.FOCUS) {
            applyMode(Mode.BREAK, autoStart = true)
        } else {
            applyMode(Mode.FOCUS, autoStart = false)
        }
    }

    fun setFocusMinutes(min: Int) {
        if (_state.value.isRunning || _state.value.mode != Mode.FOCUS) return
        selectedFocusMin.value = min
        _state.update { it.copy(totalSeconds = min * 60, remainingSeconds = min * 60) }
    }

    fun setBreakMinutes(min: Int) {
        if (_state.value.isRunning || _state.value.mode != Mode.BREAK) return
        selectedBreakMin.value = min
        _state.update { it.copy(totalSeconds = min * 60, remainingSeconds = min * 60) }
    }

    private fun focusDaoSafe() = (getApplication() as FocusBoardApp).database.focusDao()

    private fun beginTicker() {
        val remaining = _state.value.remainingSeconds
        endElapsedRealtime = SystemClock.elapsedRealtime() + remaining * 1000L
        _state.update { it.copy(isRunning = true) }
        ticker?.cancel()
        ticker = viewModelScope.launch {
            while (isActive) {
                delay(250)
                if (!_state.value.isRunning) break
                val remainingMs = endElapsedRealtime - SystemClock.elapsedRealtime()
                val secs = (remainingMs / 1000L).toInt()
                if (secs <= 0) {
                    onPhaseFinished()
                    break
                } else {
                    _state.update { it.copy(remainingSeconds = secs) }
                }
            }
        }
    }

    private fun applyMode(mode: Mode, autoStart: Boolean) {
        val mins = if (mode == Mode.FOCUS) selectedFocusMin.value else selectedBreakMin.value
        _state.value = TimerState(
            mode = mode,
            totalSeconds = mins * 60,
            remainingSeconds = mins * 60,
            isRunning = false
        )
        if (autoStart) beginTicker()
    }

    private suspend fun onPhaseFinished() {
        val mode = _state.value.mode
        if (mode == Mode.FOCUS) {
            val minutes = _state.value.totalSeconds / 60
            focusDaoSafe().insert(
                FocusSessionEntity(
                    startedAt = System.currentTimeMillis() - _state.value.totalSeconds * 1000L,
                    durationMinutes = minutes,
                    completed = true,
                    label = "Focus"
                )
            )
            _celebration.value = Celebrations.focusSessionDone(minutes)
            applyMode(Mode.BREAK, autoStart = true)
        } else {
            applyMode(Mode.FOCUS, autoStart = false)
        }
    }

    override fun onCleared() {
        ticker?.cancel()
        super.onCleared()
    }

    companion object {
        const val DEFAULT_FOCUS_MINUTES = 25
    }
}

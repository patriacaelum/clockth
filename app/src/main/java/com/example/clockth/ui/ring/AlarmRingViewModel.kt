package com.example.clockth.ui.ring

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.clockth.alarm.AlarmRingingService
import com.example.clockth.data.AlarmRepository
import com.example.clockth.data.FireKind
import com.example.clockth.domain.MathChallenge
import com.example.clockth.domain.MathDifficulty
import com.example.clockth.domain.MathQuestion
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class AlarmRingViewModel(
    private val repository: AlarmRepository,
    private val challenge: MathChallenge = MathChallenge(),
) : ViewModel() {
    private val _question = MutableStateFlow(MathQuestion("", 0))
    val question: StateFlow<MathQuestion> = _question.asStateFlow()

    private val _input = MutableStateFlow("")
    val input: StateFlow<String> = _input.asStateFlow()

    private val _wrong = MutableStateFlow(false)
    val wrong: StateFlow<Boolean> = _wrong.asStateFlow()

    private var busy = false
    private var difficulty = MathDifficulty.MEDIUM

    fun prepareForNext(level: MathDifficulty) {
        busy = false
        difficulty = level
        _wrong.value = false
        _input.value = ""
        _question.value = challenge.next(level)
    }

    fun onDigit(digit: Int) {
        if (busy || _input.value.length >= 6) return
        _wrong.value = false
        _input.value += digit.toString()
    }

    fun onBackspace() {
        if (busy) return
        _input.value = _input.value.dropLast(1)
    }

    fun submit(alarmId: Long, kind: FireKind) {
        if (busy) return
        val typed = _input.value.toIntOrNull()
        if (typed == _question.value.answer) {
            dismiss(alarmId, kind)
        } else {
            _wrong.value = true
            _input.value = ""
            _question.value = challenge.next(difficulty)
        }
    }

    fun dismiss(alarmId: Long, kind: FireKind) {
        end(alarmId) { repository.dismiss(alarmId, kind) }
    }

    fun snooze(alarmId: Long) {
        end(alarmId) { repository.snooze(alarmId) }
    }

    private fun end(alarmId: Long, action: suspend () -> Unit) {
        if (busy) return
        if (!AlarmRingingService.tryBeginEnd(alarmId)) return
        busy = true
        viewModelScope.launch {
            try {
                action()
            } finally {
                AlarmRingingService.finishEnd(alarmId)
            }
        }
    }

    companion object {
        fun factory(repository: AlarmRepository): ViewModelProvider.Factory {
            return object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return AlarmRingViewModel(repository) as T
                }
            }
        }
    }
}

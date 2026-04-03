package com.example.quizapp.ui.quiz

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.quizapp.data.Question
import com.example.quizapp.data.QuizResult
import com.example.quizapp.data.SampleQuestions
import com.example.quizapp.data.room.QuizRepository
import com.example.quizapp.mvi.BaseMviViewModel
import com.example.quizapp.mvi.UiEffect
import com.example.quizapp.mvi.UiIntent
import com.example.quizapp.mvi.UiState
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

// ── Contract ──────────────────────────────────────────────────────────────────

enum class QuizPhase { PLAYING, ANSWERED, FINISHED }

data class QuizState(
    val questions: List<Question> = emptyList(),
    val currentIndex: Int = 0,
    val selectedOption: Int? = null,
    val score: Int = 0,
    val phase: QuizPhase = QuizPhase.PLAYING,
    val startTimeMs: Long = 0L,
    val finishedResult: QuizResult? = null
) : UiState {
    val currentQuestion: Question? get() = questions.getOrNull(currentIndex)
    val progress: Float get() = if (questions.isEmpty()) 0f
    else (currentIndex + 1).toFloat() / questions.size
}

sealed class QuizIntent : UiIntent {
    object StartQuiz : QuizIntent()
    data class SelectOption(val index: Int) : QuizIntent()
    object NextQuestion : QuizIntent()
    object RestartQuiz : QuizIntent()
}

sealed class QuizEffect : UiEffect {
    data class QuizDone(val result: QuizResult) : QuizEffect()
}

// ── ViewModel ─────────────────────────────────────────────────────────────────

class QuizViewModel(
    private val repository: QuizRepository
) : BaseMviViewModel<QuizState, QuizIntent, QuizEffect>(QuizState()) {

    override suspend fun handleIntent(intent: QuizIntent) {
        when (intent) {
            QuizIntent.StartQuiz, QuizIntent.RestartQuiz -> {
                setState {
                    copy(
                        questions     = SampleQuestions.shuffled(),
                        currentIndex  = 0,
                        selectedOption = null,
                        score         = 0,
                        phase         = QuizPhase.PLAYING,
                        startTimeMs   = System.currentTimeMillis(),
                        finishedResult = null
                    )
                }
            }

            is QuizIntent.SelectOption -> {
                val current = state.value
                if (current.phase != QuizPhase.PLAYING) return
                val correct = current.currentQuestion?.correctIndex == intent.index
                setState {
                    copy(
                        selectedOption = intent.index,
                        score = if (correct) score + 10 else score,
                        phase = QuizPhase.ANSWERED
                    )
                }
            }

            QuizIntent.NextQuestion -> {
                val current = state.value
                if (current.phase != QuizPhase.ANSWERED) return
                val isLast = current.currentIndex >= current.questions.size - 1
                if (isLast) {
                    val elapsed = ((System.currentTimeMillis() - current.startTimeMs) / 1000).toInt()
                    val date = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale("id")).format(Date())
                    val result = QuizResult(
                        score           = current.score,
                        total           = current.questions.size,
                        durationSeconds = elapsed,
                        dateLabel       = date
                    )
                    // Simpan ke Room — otomatis persist ke disk
                    viewModelScope.launch { repository.insert(result) }
                    setState { copy(phase = QuizPhase.FINISHED, finishedResult = result) }
                    sendEffect(QuizEffect.QuizDone(result))
                } else {
                    setState {
                        copy(
                            currentIndex   = currentIndex + 1,
                            selectedOption = null,
                            phase          = QuizPhase.PLAYING
                        )
                    }
                }
            }
        }
    }

    class Factory(private val repository: QuizRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T =
            QuizViewModel(repository) as T
    }
}
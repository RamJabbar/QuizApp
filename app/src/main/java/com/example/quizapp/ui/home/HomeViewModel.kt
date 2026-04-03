package com.example.quizapp.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.quizapp.data.QuizResult
import com.example.quizapp.data.room.QuizRepository
import com.example.quizapp.mvi.BaseMviViewModel
import com.example.quizapp.mvi.UiEffect
import com.example.quizapp.mvi.UiIntent
import com.example.quizapp.mvi.UiState
import kotlinx.coroutines.launch

// ── Contract ──────────────────────────────────────────────────────────────────

data class HomeState(
    val totalQuiz: Int = 0,
    val bestScore: Int = 0,
    val avgScore: Int = 0,
    val lastResult: QuizResult? = null
) : UiState

sealed class HomeIntent : UiIntent {
    object StartQuiz : HomeIntent()
}

sealed class HomeEffect : UiEffect {
    object NavigateToQuiz : HomeEffect()
}

// ── ViewModel ─────────────────────────────────────────────────────────────────

class HomeViewModel(
    private val repository: QuizRepository
) : BaseMviViewModel<HomeState, HomeIntent, HomeEffect>(HomeState()) {

    init {
        // Observe Room — state Home langsung update tiap ada result baru masuk
        viewModelScope.launch {
            repository.allResults.collect { list ->
                setState {
                    copy(
                        totalQuiz  = list.size,
                        bestScore  = list.maxOfOrNull { it.score } ?: 0,
                        avgScore   = if (list.isEmpty()) 0 else list.sumOf { it.score } / list.size,
                        lastResult = list.firstOrNull()
                    )
                }
            }
        }
    }

    override suspend fun handleIntent(intent: HomeIntent) {
        when (intent) {
            HomeIntent.StartQuiz -> sendEffect(HomeEffect.NavigateToQuiz)
        }
    }

    class Factory(private val repository: QuizRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T =
            HomeViewModel(repository) as T
    }
}
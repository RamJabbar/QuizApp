package com.example.quizapp.ui.history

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

data class HistoryState(
    val results: List<QuizResult> = emptyList(),
    val isLoading: Boolean = true
) : UiState

sealed class HistoryIntent : UiIntent {
    data class DeleteResult(val id: Long) : HistoryIntent()
    object ClearAll : HistoryIntent()
}

sealed class HistoryEffect : UiEffect

// ── ViewModel ─────────────────────────────────────────────────────────────────

class HistoryViewModel(
    private val repository: QuizRepository
) : BaseMviViewModel<HistoryState, HistoryIntent, HistoryEffect>(HistoryState()) {

    init {
        // Observe Flow dari Room — tiap ada perubahan DB, state langsung update
        viewModelScope.launch {
            repository.allResults.collect { results ->
                setState { copy(results = results, isLoading = false) }
            }
        }
    }

    override suspend fun handleIntent(intent: HistoryIntent) {
        when (intent) {
            is HistoryIntent.DeleteResult -> repository.deleteById(intent.id)
            HistoryIntent.ClearAll        -> repository.deleteAll()
        }
    }

    // Factory supaya bisa inject Repository ke ViewModel
    class Factory(private val repository: QuizRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T =
            HistoryViewModel(repository) as T
    }
}
package com.example.quizapp.data.room

import com.example.quizapp.data.QuizResult
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class QuizRepository(private val dao: QuizResultDao) {

    // Flow list QuizResult — tiap ada perubahan di DB, UI otomatis recompose
    val allResults: Flow<List<QuizResult>> = dao.getAllResults().map { entities ->
        entities.map { it.toDomain() }
    }

    suspend fun insert(result: QuizResult) {
        dao.insert(result.toEntity())
    }

    suspend fun deleteById(id: Long) {
        dao.deleteById(id)
    }

    suspend fun deleteAll() {
        dao.deleteAll()
    }

    // ── Mapper ────────────────────────────────────────────────────────────────

    private fun QuizResultEntity.toDomain() = QuizResult(
        id              = id,
        score           = score,
        total           = total,
        durationSeconds = durationSeconds,
        dateLabel       = dateLabel
    )

    private fun QuizResult.toEntity() = QuizResultEntity(
        id              = id,
        score           = score,
        total           = total,
        durationSeconds = durationSeconds,
        dateLabel       = dateLabel
    )
}
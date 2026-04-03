package com.example.quizapp.data.room

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "quiz_results")
data class QuizResultEntity(
    @PrimaryKey
    val id: Long = System.currentTimeMillis(),
    val score: Int,
    val total: Int,
    val durationSeconds: Int,
    val dateLabel: String
)
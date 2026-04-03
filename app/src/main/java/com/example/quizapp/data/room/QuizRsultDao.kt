package com.example.quizapp.data.room

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface QuizResultDao {

    // Ambil semua hasil quiz, urut terbaru di atas — return Flow supaya UI auto-update
    @Query("SELECT * FROM quiz_results ORDER BY id DESC")
    fun getAllResults(): Flow<List<QuizResultEntity>>

    // Simpan satu hasil quiz baru
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(result: QuizResultEntity)

    // Hapus satu hasil berdasarkan id
    @Query("DELETE FROM quiz_results WHERE id = :id")
    suspend fun deleteById(id: Long)

    // Hapus semua riwayat
    @Query("DELETE FROM quiz_results")
    suspend fun deleteAll()
}
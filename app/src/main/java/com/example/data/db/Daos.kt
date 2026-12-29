package com.example.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface ScoreRecordDao {
    @Query("SELECT * FROM game_scores ORDER BY score DESC, playedAtMillis DESC LIMIT 50")
    fun observeTopScores(): Flow<List<ScoreRecordEntity>>

    @Query("SELECT COALESCE(MAX(score), 0) FROM game_scores")
    fun observeBestScore(): Flow<Int>

    @Query("SELECT COALESCE(MAX(levelReached), 0) FROM game_scores")
    fun observeBestLevel(): Flow<Int>

    @Query("SELECT COALESCE(SUM(enemiesDestroyed), 0) FROM game_scores")
    fun observeTotalEnemies(): Flow<Int>

    @Query("SELECT COALESCE(SUM(xemMedalsCollected), 0) FROM game_scores")
    fun observeTotalMedals(): Flow<Int>

    @Query("SELECT COUNT(*) FROM game_scores WHERE cleared = 1")
    fun observeClearedCount(): Flow<Int>

    @Insert
    suspend fun insert(record: ScoreRecordEntity)
}

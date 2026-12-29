package com.example.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "game_scores")
data class ScoreRecordEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val score: Int,
    val levelReached: Int,
    val cleared: Boolean,
    val enemiesDestroyed: Int,
    val xemMedalsCollected: Int,
    val planeCode: String = "XEM-01",
    val playedAtMillis: Long = System.currentTimeMillis()
)

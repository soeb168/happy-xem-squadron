package com.example.data

import com.example.data.db.ScoreRecordDao
import com.example.data.db.ScoreRecordEntity
import kotlinx.coroutines.flow.Flow

class SkyWingRepository(
    private val scoreDao: ScoreRecordDao,
    private val settingsStore: SettingsStore
) {
    val settings = settingsStore.settings
    val topScores: Flow<List<ScoreRecordEntity>> = scoreDao.observeTopScores()
    val bestScore: Flow<Int> = scoreDao.observeBestScore()
    val bestLevel: Flow<Int> = scoreDao.observeBestLevel()
    val totalEnemiesDestroyed: Flow<Int> = scoreDao.observeTotalEnemies()
    val totalMedals: Flow<Int> = scoreDao.observeTotalMedals()
    val clearedCount: Flow<Int> = scoreDao.observeClearedCount()

    fun setSelectedPlane(planeId: String) = settingsStore.setSelectedPlane(planeId)
    fun setSoundEnabled(enabled: Boolean) = settingsStore.setSoundEnabled(enabled)
    fun setHapticsEnabled(enabled: Boolean) = settingsStore.setHapticsEnabled(enabled)

    suspend fun recordGameScore(
        score: Int,
        levelReached: Int,
        cleared: Boolean,
        enemiesDestroyed: Int,
        xemMedalsCollected: Int,
        planeCode: String
    ) {
        scoreDao.insert(
            ScoreRecordEntity(
                score = score,
                levelReached = levelReached,
                cleared = cleared,
                enemiesDestroyed = enemiesDestroyed,
                xemMedalsCollected = xemMedalsCollected,
                planeCode = planeCode
            )
        )
    }
}

package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppSettings
import com.example.data.SettingsStore
import com.example.data.SkyWingRepository
import com.example.data.db.AppDatabase
import com.example.data.db.ScoreRecordEntity
import com.example.game.HERO_PLANES
import com.example.game.HeroPlaneSpec
import com.example.game.findHeroPlane
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class SkyWingUiState(
    val settings: AppSettings = AppSettings(),
    val selectedPlane: HeroPlaneSpec = HERO_PLANES.first(),
    val scores: List<ScoreRecordEntity> = emptyList(),
    val bestScore: Int = 0,
    val bestLevel: Int = 0,
    val totalEnemiesDestroyed: Int = 0,
    val totalMedals: Int = 0,
    val clearedCount: Int = 0,
    val toastMessage: String? = null
)

private data class ScoreAgg(
    val scores: List<ScoreRecordEntity>,
    val bestScore: Int,
    val bestLevel: Int,
    val totalEnemies: Int,
    val totalMedals: Int,
    val clearedCount: Int
)

class SkyWingViewModel(application: Application) : AndroidViewModel(application) {
    private val db = AppDatabase.getInstance(application)
    private val repository = SkyWingRepository(
        scoreDao = db.scoreRecordDao(),
        settingsStore = SettingsStore(application)
    )

    private val toastMessage = MutableStateFlow<String?>(null)

    private val scoreAgg = combine(
        repository.topScores,
        repository.bestScore,
        repository.bestLevel,
        repository.totalEnemiesDestroyed,
        repository.totalMedals,
        repository.clearedCount
    ) { arr ->
        @Suppress("UNCHECKED_CAST")
        ScoreAgg(
            scores = arr[0] as List<ScoreRecordEntity>,
            bestScore = arr[1] as Int,
            bestLevel = arr[2] as Int,
            totalEnemies = arr[3] as Int,
            totalMedals = arr[4] as Int,
            clearedCount = arr[5] as Int
        )
    }

    val uiState: StateFlow<SkyWingUiState> = combine(
        repository.settings,
        scoreAgg,
        toastMessage
    ) { settings, s, toast ->
        val candidate = findHeroPlane(settings.selectedPlaneId)
        val unlockedPlane = if (s.bestScore >= candidate.unlockBestScore) candidate else HERO_PLANES.first()
        SkyWingUiState(
            settings = settings,
            selectedPlane = unlockedPlane,
            scores = s.scores,
            bestScore = s.bestScore,
            bestLevel = s.bestLevel,
            totalEnemiesDestroyed = s.totalEnemies,
            totalMedals = s.totalMedals,
            clearedCount = s.clearedCount,
            toastMessage = toast
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = SkyWingUiState()
    )

    fun selectPlane(plane: HeroPlaneSpec) {
        if (uiState.value.bestScore < plane.unlockBestScore) {
            toastMessage.value = "Reach ${plane.unlockBestScore} best score to unlock ${plane.code}"
            return
        }
        repository.setSelectedPlane(plane.id)
        toastMessage.value = "${plane.code} ${plane.name} ready for launch"
    }

    fun setSoundEnabled(enabled: Boolean) = repository.setSoundEnabled(enabled)
    fun setHapticsEnabled(enabled: Boolean) = repository.setHapticsEnabled(enabled)

    fun onGameFinished(
        score: Int,
        levelReached: Int,
        cleared: Boolean,
        enemiesDestroyed: Int,
        xemMedals: Int,
        planeCode: String
    ) {
        viewModelScope.launch {
            val prevBest = uiState.value.bestScore
            repository.recordGameScore(
                score = score,
                levelReached = levelReached,
                cleared = cleared,
                enemiesDestroyed = enemiesDestroyed,
                xemMedalsCollected = xemMedals,
                planeCode = planeCode
            )
            val newlyUnlocked = HERO_PLANES.firstOrNull {
                prevBest < it.unlockBestScore && score >= it.unlockBestScore
            }
            if (newlyUnlocked != null) {
                toastMessage.value = "Unlocked ${newlyUnlocked.code} ${newlyUnlocked.name} in Armada!"
            }
        }
    }

    fun clearToast() {
        toastMessage.value = null
    }
}

package com.example.ui.screens

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.game.ArcadeSoundEngine
import com.example.game.EnemyType
import com.example.game.GameCanvasRenderer
import com.example.game.GameEngine
import com.example.game.GamePhase
import com.example.game.HeroPlaneSpec
import com.example.ui.theme.AbyssNavy
import com.example.ui.theme.CarrierSlate
import com.example.ui.theme.HullWhite
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.MutedSteel
import com.example.ui.theme.SonarCyan
import com.example.ui.theme.WarningCoral
import com.example.ui.theme.XemGold
import com.example.ui.theme.XemGoldBright
import kotlin.math.roundToInt

@Composable
fun GameScreen(
    heroSpec: HeroPlaneSpec,
    soundEngine: ArcadeSoundEngine,
    soundEnabled: Boolean,
    hapticsEnabled: Boolean,
    onGameFinished: (score: Int, levelReached: Int, cleared: Boolean, enemiesDestroyed: Int, xemMedals: Int, planeCode: String) -> Unit,
    onExitToHangar: () -> Unit,
    onOpenArmada: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val currentHaptics by rememberUpdatedState(hapticsEnabled)
    val currentOnFinished by rememberUpdatedState(onGameFinished)

    LaunchedEffect(soundEnabled) {
        soundEngine.enabled = soundEnabled
    }

    val engine = remember(heroSpec.id) {
        GameEngine(
            heroSpec = heroSpec,
            onGameFinished = { score, lvl, cleared, kills, medals, code ->
                currentOnFinished(score, lvl, cleared, kills, medals, code)
            },
            onSoundEvent = { trigger ->
                when (trigger) {
                    GameEngine.SoundTrigger.SHOT -> soundEngine.playShot()
                    GameEngine.SoundTrigger.EXPLODE -> soundEngine.playExplosion(false)
                    GameEngine.SoundTrigger.EXPLODE_HEAVY -> soundEngine.playExplosion(true)
                    GameEngine.SoundTrigger.POWERUP -> soundEngine.playPowerUp()
                    GameEngine.SoundTrigger.EMP -> soundEngine.playEmpLoop()
                    GameEngine.SoundTrigger.LEVEL_UP -> soundEngine.playLevelUpReward()
                    GameEngine.SoundTrigger.HIT -> soundEngine.playPlayerHit()
                }
            },
            onHapticEvent = { heavy ->
                if (currentHaptics) triggerHaptic(context, heavy)
            }
        )
    }

    var snapshot by remember { mutableStateOf(engine.current) }

    BackHandler {
        when (snapshot.phase) {
            GamePhase.PLAYING -> snapshot = engine.setPaused(true)
            GamePhase.PAUSED, GamePhase.GAME_OVER, GamePhase.VICTORY -> onExitToHangar()
        }
    }

    LaunchedEffect(snapshot.phase) {
        if (snapshot.phase != GamePhase.PLAYING) return@LaunchedEffect
        var lastFrameNanos = 0L
        while (true) {
            val frameNanos = withFrameNanos { it }
            if (lastFrameNanos == 0L) {
                lastFrameNanos = frameNanos
                continue
            }
            val dt = (frameNanos - lastFrameNanos) / 1_000_000_000f
            lastFrameNanos = frameNanos
            snapshot = engine.step(dt)
            if (snapshot.phase != GamePhase.PLAYING) break
        }
    }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(AbyssNavy)
    ) {
        val density = LocalDensity.current
        val widthPx = with(density) { maxWidth.toPx() }.coerceAtLeast(1f)
        val heightPx = with(density) { maxHeight.toPx() }.coerceAtLeast(1f)

        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(Unit) {
                    detectDragGestures { change, dragAmount ->
                        change.consume()
                        engine.movePlayerByDelta(
                            dxNorm = dragAmount.x / widthPx,
                            dyNorm = dragAmount.y / heightPx
                        )
                    }
                }
        ) {
            GameCanvasRenderer.drawWorld(this, snapshot)
        }

        // Crisp ticker labels directly above enemies
        snapshot.enemies.forEach { enemy ->
            val labelOffsetY = when (enemy.type) {
                EnemyType.BOSS -> (enemy.radius * 1.15f)
                EnemyType.MINI_BOSS -> (enemy.radius * 1.25f)
                else -> (enemy.radius * 1.35f)
            }
            val px = (enemy.x * widthPx).roundToInt() - 32
            val py = ((enemy.y - labelOffsetY) * heightPx).roundToInt().coerceAtLeast(0)
            val col = when (enemy.type) {
                EnemyType.BOSS -> XemGoldBright
                EnemyType.MINI_BOSS -> Color(0xFF818CF8)
                EnemyType.GUNSHIP -> Color(0xFFD8B4FE)
                else -> HullWhite.copy(alpha = 0.88f)
            }
            Text(
                text = enemy.ticker,
                fontFamily = JetBrainsMonoFamily,
                fontSize = if (enemy.type == EnemyType.BOSS || enemy.type == EnemyType.MINI_BOSS) 10.sp else 9.sp,
                fontWeight = FontWeight.Bold,
                color = col,
                modifier = Modifier
                    .offset { IntOffset(px, py) }
                    .background(AbyssNavy.copy(alpha = 0.55f), RoundedCornerShape(4.dp))
                    .padding(horizontal = 3.dp)
            )
        }

        // Subtle XEM badge beneath hero plane
        val heroPx = (snapshot.player.x * widthPx).roundToInt() - 18
        val heroPy = ((snapshot.player.y + 0.068f) * heightPx).roundToInt()
        Text(
            text = "XEM",
            fontFamily = JetBrainsMonoFamily,
            fontSize = 9.sp,
            fontWeight = FontWeight.Bold,
            color = XemGoldBright,
            modifier = Modifier
                .offset { IntOffset(heroPx, heroPy) }
                .background(AbyssNavy.copy(alpha = 0.72f), RoundedCornerShape(4.dp))
                .padding(horizontal = 4.dp)
        )

        // Floating combat callouts
        snapshot.callouts.forEach { callout ->
            val alpha = (callout.life / callout.maxLife).coerceIn(0f, 1f)
            val px = (callout.x * widthPx).roundToInt() - 48
            val py = (callout.y * heightPx).roundToInt() - 18
            Text(
                text = callout.text,
                style = MaterialTheme.typography.labelLarge,
                fontFamily = JetBrainsMonoFamily,
                color = (if (callout.isGold) XemGoldBright else HullWhite).copy(alpha = alpha),
                modifier = Modifier.offset { IntOffset(px, py) }
            )
        }

        // Safe-Area Top HUD
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = snapshot.score.toString().padStart(6, '0'),
                        style = MaterialTheme.typography.headlineMedium,
                        fontFamily = JetBrainsMonoFamily,
                        color = HullWhite
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "SEC ${snapshot.level} • ${snapshot.player.planeCode}",
                            style = MaterialTheme.typography.labelSmall,
                            color = SonarCyan
                        )
                        if (snapshot.combo > 1) {
                            Spacer(Modifier.width(8.dp))
                            Surface(
                                color = XemGold.copy(alpha = 0.25f),
                                shape = RoundedCornerShape(6.dp)
                            ) {
                                Text(
                                    text = "x${snapshot.combo}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = XemGoldBright,
                                    modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                                )
                            }
                        }
                    }
                }

                // In-game XEM Stars Counter (arcade score collectible)
                Surface(
                    color = AbyssNavy.copy(alpha = 0.78f),
                    shape = RoundedCornerShape(50.dp),
                    modifier = Modifier.border(1.dp, XemGold.copy(alpha = 0.65f), RoundedCornerShape(50.dp))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Star,
                            contentDescription = null,
                            tint = XemGoldBright,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = "${snapshot.xemMedalsCollected} XEM",
                            style = MaterialTheme.typography.labelSmall,
                            fontFamily = JetBrainsMonoFamily,
                            color = XemGoldBright
                        )
                    }
                }

                IconButton(
                    onClick = { snapshot = engine.setPaused(snapshot.phase == GamePhase.PLAYING) },
                    modifier = Modifier
                        .background(AbyssNavy.copy(alpha = 0.65f), CircleShape)
                        .testTag("pause_game_button")
                ) {
                    Icon(
                        imageVector = if (snapshot.phase == GamePhase.PAUSED) Icons.Filled.PlayArrow else Icons.Filled.Pause,
                        contentDescription = stringResource(R.string.action_pause),
                        tint = HullWhite
                    )
                }
            }

            // Sector Wave Progress or Active Boss HP Bar
            val bossRatio = snapshot.bossHpRatio
            if (bossRatio != null) {
                val isEth = snapshot.bossTicker == "ETH-NODE"
                val barCol = if (isEth) Color(0xFF818CF8) else XemGoldBright
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = if (isEth) "ETH-NODE MINI-BOSS" else "BTC-TITAN FLAGSHIP",
                        style = MaterialTheme.typography.labelSmall,
                        color = barCol
                    )
                    LinearProgressIndicator(
                        progress = { bossRatio },
                        modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(50.dp)),
                        color = barCol,
                        trackColor = Color.Black.copy(alpha = 0.5f)
                    )
                }
            } else {
                val progress = (snapshot.levelKills.toFloat() / snapshot.levelTargetKills.coerceAtLeast(1)).coerceIn(0f, 1f)
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier.fillMaxWidth().height(4.dp).clip(RoundedCornerShape(50.dp)),
                    color = SonarCyan,
                    trackColor = Color.White.copy(alpha = 0.16f)
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                repeat(snapshot.player.maxLives) { idx ->
                    Box(
                        modifier = Modifier
                            .width(18.dp)
                            .height(6.dp)
                            .clip(RoundedCornerShape(3.dp))
                            .background(
                                if (idx < snapshot.player.lives) SonarCyan
                                else Color.White.copy(alpha = 0.16f)
                            )
                    )
                }
                if (snapshot.player.hasShield) {
                    Spacer(Modifier.width(4.dp))
                    Icon(Icons.Filled.Shield, contentDescription = null, tint = SonarCyan, modifier = Modifier.size(15.dp))
                }
                Spacer(Modifier.width(6.dp))
                Surface(
                    color = AbyssNavy.copy(alpha = 0.6f),
                    shape = RoundedCornerShape(6.dp)
                ) {
                    Text(
                        text = "WPN LV.${snapshot.player.weaponLevel}",
                        style = MaterialTheme.typography.labelSmall,
                        fontFamily = JetBrainsMonoFamily,
                        color = XemGoldBright,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }
        }

        // Center Event Banner
        AnimatedVisibility(
            visible = snapshot.bannerText != null && snapshot.phase == GamePhase.PLAYING,
            enter = fadeIn() + scaleIn(initialScale = 0.88f),
            exit = fadeOut() + scaleOut(),
            modifier = Modifier
                .align(Alignment.Center)
                .padding(horizontal = 24.dp)
        ) {
            Surface(
                color = AbyssNavy.copy(alpha = 0.86f),
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.border(
                    1.5.dp,
                    if (snapshot.bannerIsGold) XemGoldBright else Color(0xFF818CF8),
                    RoundedCornerShape(18.dp)
                )
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 24.dp, vertical = 14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = snapshot.bannerText.orEmpty(),
                        style = MaterialTheme.typography.headlineMedium,
                        color = if (snapshot.bannerIsGold) XemGoldBright else HullWhite,
                        textAlign = TextAlign.Center
                    )
                    if (!snapshot.bannerSubtext.isNullOrBlank()) {
                        Text(
                            text = snapshot.bannerSubtext.orEmpty(),
                            style = MaterialTheme.typography.labelSmall,
                            color = SonarCyan,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }

        // Bottom Controls
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 16.dp, vertical = 16.dp)
        ) {
            if (snapshot.elapsedTime < 4.5f && snapshot.phase == GamePhase.PLAYING) {
                Surface(
                    color = AbyssNavy.copy(alpha = 0.65f),
                    shape = RoundedCornerShape(50.dp),
                    modifier = Modifier.align(Alignment.BottomStart)
                ) {
                    Text(
                        text = "DRAG TO FLY • AUTO-FIRE ON",
                        style = MaterialTheme.typography.labelSmall,
                        color = MutedSteel,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                    )
                }
            }

            val hasBombs = snapshot.player.bombs > 0
            Surface(
                color = if (hasBombs) CarrierSlate.copy(alpha = 0.92f) else AbyssNavy.copy(alpha = 0.55f),
                shape = CircleShape,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .size(66.dp)
                    .border(
                        2.dp,
                        if (hasBombs) XemGoldBright else Color.White.copy(alpha = 0.2f),
                        CircleShape
                    )
                    .clip(CircleShape)
                    .clickable(enabled = hasBombs && snapshot.phase == GamePhase.PLAYING) {
                        snapshot = engine.triggerEmpLoop()
                    }
                    .testTag("emp_loop_button")
            ) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Filled.Bolt,
                        contentDescription = stringResource(R.string.action_bomb),
                        tint = if (hasBombs) XemGoldBright else MutedSteel,
                        modifier = Modifier.size(26.dp)
                    )
                    Text(
                        text = "x${snapshot.player.bombs}",
                        style = MaterialTheme.typography.labelSmall,
                        fontFamily = JetBrainsMonoFamily,
                        color = if (hasBombs) HullWhite else MutedSteel
                    )
                }
            }
        }

        if (snapshot.phase == GamePhase.PAUSED) {
            GameOverlayCard(
                title = "MISSION PAUSED",
                subtitle = "${snapshot.player.planeCode} • Sector ${snapshot.level}: ${snapshot.levelCodename}",
                score = snapshot.score,
                enemiesDestroyed = snapshot.totalEnemiesDestroyed,
                xemMedals = snapshot.xemMedalsCollected,
                isVictory = false,
                isPause = true,
                primaryLabel = stringResource(R.string.action_resume),
                onPrimaryClick = { snapshot = engine.setPaused(false) },
                onSecondaryClick = onExitToHangar,
                onOpenArmada = null
            )
        }

        if (snapshot.phase == GamePhase.GAME_OVER || snapshot.phase == GamePhase.VICTORY) {
            val isVictory = snapshot.phase == GamePhase.VICTORY
            GameOverlayCard(
                title = if (isVictory) "VICTORY!" else "XEM DOWN",
                subtitle = if (isVictory) "BTC-TITAN defeated over Satoshi Citadel" else "Reached Sector ${snapshot.level}: ${snapshot.levelCodename}",
                score = snapshot.score,
                enemiesDestroyed = snapshot.totalEnemiesDestroyed,
                xemMedals = snapshot.xemMedalsCollected,
                isVictory = isVictory,
                isPause = false,
                primaryLabel = stringResource(R.string.action_play_again),
                onPrimaryClick = { snapshot = engine.reset(heroSpec) },
                onSecondaryClick = onExitToHangar,
                onOpenArmada = onOpenArmada
            )
        }
    }
}

@Composable
private fun GameOverlayCard(
    title: String,
    subtitle: String,
    score: Int,
    enemiesDestroyed: Int,
    xemMedals: Int,
    isVictory: Boolean,
    isPause: Boolean,
    primaryLabel: String,
    onPrimaryClick: () -> Unit,
    onSecondaryClick: () -> Unit,
    onOpenArmada: (() -> Unit)?
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(AbyssNavy.copy(alpha = 0.78f))
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            color = CarrierSlate,
            shape = RoundedCornerShape(24.dp),
            modifier = Modifier
                .fillMaxWidth()
                .border(
                    1.5.dp,
                    when {
                        isVictory -> XemGoldBright
                        isPause -> SonarCyan
                        else -> WarningCoral
                    },
                    RoundedCornerShape(24.dp)
                )
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.headlineLarge,
                    color = when {
                        isVictory -> XemGoldBright
                        isPause -> SonarCyan
                        else -> WarningCoral
                    },
                    textAlign = TextAlign.Center
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MutedSteel,
                    textAlign = TextAlign.Center
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OverlayStatBox("SCORE", score.toString(), HullWhite, Modifier.weight(1f))
                    OverlayStatBox("KILLS", enemiesDestroyed.toString(), SonarCyan, Modifier.weight(1f))
                    OverlayStatBox("STARS", xemMedals.toString(), XemGoldBright, Modifier.weight(1f))
                }

                Button(
                    onClick = onPrimaryClick,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("overlay_primary_button"),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isVictory) XemGold else SonarCyan,
                        contentColor = AbyssNavy
                    )
                ) {
                    Icon(if (isPause) Icons.Filled.PlayArrow else Icons.Filled.Refresh, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text(primaryLabel.uppercase(), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onSecondaryClick,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("overlay_hangar_button"),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(Icons.Filled.Home, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(stringResource(R.string.action_return_hangar))
                    }
                    if (onOpenArmada != null) {
                        OutlinedButton(
                            onClick = onOpenArmada,
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("overlay_armada_button"),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Text(stringResource(R.string.action_open_armada), color = XemGoldBright)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun OverlayStatBox(label: String, value: String, color: Color, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(AbyssNavy.copy(alpha = 0.65f))
            .padding(vertical = 10.dp, horizontal = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium,
            fontFamily = JetBrainsMonoFamily,
            color = color
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MutedSteel
        )
    }
}

private fun triggerHaptic(context: Context, heavy: Boolean) {
    runCatching {
        val duration = if (heavy) 55L else 22L
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val vm = context.getSystemService(VibratorManager::class.java)
            vm?.defaultVibrator?.vibrate(
                VibrationEffect.createOneShot(duration, VibrationEffect.DEFAULT_AMPLITUDE)
            )
        } else {
            @Suppress("DEPRECATION")
            val v = context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                v?.vibrate(VibrationEffect.createOneShot(duration, VibrationEffect.DEFAULT_AMPLITUDE))
            } else {
                @Suppress("DEPRECATION")
                v?.vibrate(duration)
            }
        }
    }
}

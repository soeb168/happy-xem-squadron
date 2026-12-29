package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.game.CRYPTO_FLEET_INTEL
import com.example.game.CryptoEnemyIntel
import com.example.game.EnemyType
import com.example.game.GameCanvasRenderer
import com.example.game.HERO_PLANES
import com.example.game.HeroPlaneSpec
import com.example.ui.SkyWingUiState
import com.example.ui.theme.AbyssNavy
import com.example.ui.theme.CarrierSlate
import com.example.ui.theme.DeepOcean
import com.example.ui.theme.HorizonOutline
import com.example.ui.theme.HullWhite
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.MutedSteel
import com.example.ui.theme.SignalEmerald
import com.example.ui.theme.SonarCyan
import com.example.ui.theme.WarningCoral
import com.example.ui.theme.XemGold
import com.example.ui.theme.XemGoldBright

@Composable
fun ArmadaScreen(
    uiState: SkyWingUiState,
    onSelectPlane: (HeroPlaneSpec) -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(AbyssNavy, DeepOcean, AbyssNavy)))
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 640.dp)
                .align(Alignment.TopCenter),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = "XEM ARMADA",
                        style = MaterialTheme.typography.headlineLarge,
                        color = HullWhite
                    )
                    Text(
                        text = "Equip next-gen XEM stealth jets & inspect rival fleets",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MutedSteel
                    )
                }
            }

            item {
                Text(
                    text = "HERO INTERCEPTORS",
                    style = MaterialTheme.typography.labelLarge,
                    color = XemGoldBright
                )
            }

            items(HERO_PLANES, key = { it.id }) { spec ->
                val unlocked = uiState.bestScore >= spec.unlockBestScore
                val active = uiState.selectedPlane.id == spec.id
                ModernHeroJetCard(
                    spec = spec,
                    bestScore = uiState.bestScore,
                    unlocked = unlocked,
                    active = active,
                    onClick = { onSelectPlane(spec) }
                )
            }

            item {
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "RIVAL FLEET DOSSIER",
                    style = MaterialTheme.typography.labelLarge,
                    color = SonarCyan
                )
            }

            items(CRYPTO_FLEET_INTEL, key = { it.ticker }) { intel ->
                ModernEnemyCard(intel)
            }

            item { Spacer(Modifier.height(12.dp)) }
        }
    }
}

@Composable
private fun ModernHeroJetCard(
    spec: HeroPlaneSpec,
    bestScore: Int,
    unlocked: Boolean,
    active: Boolean,
    onClick: () -> Unit
) {
    val accent = when (spec.id) {
        "xem_02" -> XemGoldBright
        "xem_03" -> SignalEmerald
        else -> SonarCyan
    }
    val borderBrush = if (active) {
        Brush.horizontalGradient(listOf(accent, XemGoldBright))
    } else {
        Brush.horizontalGradient(listOf(HorizonOutline.copy(alpha = 0.7f), HorizonOutline.copy(alpha = 0.3f)))
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(
                Brush.linearGradient(listOf(CarrierSlate, Color(0xFF0E162B)))
            )
            .border(if (active) 1.6.dp else 1.dp, borderBrush, RoundedCornerShape(20.dp))
            .clickable { onClick() }
            .padding(14.dp)
            .testTag("plane_card_${spec.id}"),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(78.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(AbyssNavy.copy(alpha = 0.9f))
                    .border(1.dp, accent.copy(alpha = 0.35f), RoundedCornerShape(16.dp)),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize().padding(4.dp)) {
                    GameCanvasRenderer.drawHeroPreview(this, spec.id)
                }
            }
            Spacer(Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "${spec.code} ${spec.name}",
                        style = MaterialTheme.typography.titleLarge,
                        color = if (unlocked) HullWhite else MutedSteel
                    )
                    Spacer(Modifier.width(6.dp))
                    if (active) {
                        Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = accent, modifier = Modifier.size(18.dp))
                    } else if (!unlocked) {
                        Icon(Icons.Filled.Lock, contentDescription = null, tint = MutedSteel, modifier = Modifier.size(16.dp))
                    }
                }
                Text(spec.role.uppercase(), style = MaterialTheme.typography.labelSmall, color = accent)
                Text(
                    text = "WPN Lv.${spec.startingWeaponLevel} • ${spec.startingLives} HULL • ${spec.startingBombs} EMP" +
                        if (spec.startingShield) " • HEX SHIELD" else "",
                    style = MaterialTheme.typography.labelSmall,
                    fontFamily = JetBrainsMonoFamily,
                    color = MutedSteel
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            SegmentedStat("FIRE", spec.firepowerRating, XemGoldBright, Modifier.weight(1f))
            SegmentedStat("ARMOR", spec.armorRating, SignalEmerald, Modifier.weight(1f))
            SegmentedStat("SPEED", spec.agilityRating, SonarCyan, Modifier.weight(1f))
        }

        if (unlocked) {
            Button(
                onClick = onClick,
                enabled = !active,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("select_plane_${spec.id}"),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = XemGold,
                    contentColor = AbyssNavy,
                    disabledContainerColor = accent.copy(alpha = 0.16f),
                    disabledContentColor = accent
                )
            ) {
                Text(
                    text = if (active) stringResource(R.string.action_equipped).uppercase()
                    else stringResource(R.string.action_select).uppercase(),
                    style = MaterialTheme.typography.labelLarge
                )
            }
        } else {
            val pct = (bestScore.toFloat() / spec.unlockBestScore.coerceAtLeast(1)).coerceIn(0f, 1f)
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("UNLOCK TARGET", style = MaterialTheme.typography.labelSmall, color = MutedSteel)
                    Text(
                        "$bestScore / ${spec.unlockBestScore}",
                        style = MaterialTheme.typography.labelSmall,
                        fontFamily = JetBrainsMonoFamily,
                        color = XemGoldBright
                    )
                }
                LinearProgressIndicator(
                    progress = { pct },
                    modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(50.dp)),
                    color = XemGoldBright,
                    trackColor = AbyssNavy
                )
            }
        }
    }
}

@Composable
private fun SegmentedStat(label: String, rating: Int, color: Color, modifier: Modifier = Modifier) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = MutedSteel)
        Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
            repeat(5) { idx ->
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(5.dp)
                        .clip(RoundedCornerShape(3.dp))
                        .background(if (idx < rating) color else AbyssNavy)
                )
            }
        }
    }
}

@Composable
private fun ModernEnemyCard(intel: CryptoEnemyIntel) {
    val accent = when (intel.type) {
        EnemyType.BOSS -> XemGoldBright
        EnemyType.MINI_BOSS -> Color(0xFF818CF8)
        EnemyType.GUNSHIP -> Color(0xFFC084FC)
        EnemyType.BOMBER -> SonarCyan
        EnemyType.SCOUT -> WarningCoral
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(CarrierSlate.copy(alpha = 0.88f))
            .border(1.dp, accent.copy(alpha = 0.35f), RoundedCornerShape(18.dp))
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(62.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(AbyssNavy.copy(alpha = 0.9f)),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize().padding(4.dp)) {
                GameCanvasRenderer.drawEnemyPreview(this, intel.type)
            }
        }
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = intel.ticker,
                    style = MaterialTheme.typography.titleMedium,
                    fontFamily = JetBrainsMonoFamily,
                    color = accent
                )
                Surface(
                    color = accent.copy(alpha = 0.14f),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = intel.scoreText,
                        style = MaterialTheme.typography.labelSmall,
                        fontFamily = JetBrainsMonoFamily,
                        color = accent,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }
            Text(
                text = "${intel.title} • ${intel.enemyClass}",
                style = MaterialTheme.typography.bodyMedium,
                color = HullWhite
            )
            Text(
                text = intel.pattern,
                style = MaterialTheme.typography.labelSmall,
                color = MutedSteel
            )
        }
    }
}

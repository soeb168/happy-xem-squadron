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
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.AirplanemodeActive
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.FlightTakeoff
import androidx.compose.material.icons.filled.MilitaryTech
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Vibration
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.game.CAMPAIGN_LEVELS
import com.example.game.GameCanvasRenderer
import com.example.ui.SkyWingUiState
import com.example.ui.theme.AbyssNavy
import com.example.ui.theme.CarrierSlate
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
fun HangarScreen(
    uiState: SkyWingUiState,
    onPlayClick: () -> Unit,
    onOpenArmada: () -> Unit,
    onToggleSound: () -> Unit,
    onToggleHaptics: () -> Unit,
    modifier: Modifier = Modifier
) {
    val activePlane = uiState.selectedPlane

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(listOf(AbyssNavy, Color(0xFF0A1C33), AbyssNavy))
            )
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 640.dp)
                .align(Alignment.TopCenter),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Top Header
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(XemGold.copy(alpha = 0.16f))
                                .border(1.dp, XemGold.copy(alpha = 0.6f), RoundedCornerShape(10.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.FlightTakeoff,
                                contentDescription = null,
                                tint = XemGoldBright,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "XEM SQUADRON",
                                style = MaterialTheme.typography.titleLarge,
                                color = HullWhite
                            )
                            Text(
                                text = "CRYPTO SKY COMBAT 1942",
                                style = MaterialTheme.typography.labelSmall,
                                color = XemGoldBright
                            )
                        }
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = onToggleSound,
                            modifier = Modifier.testTag("toggle_sound_button")
                        ) {
                            Icon(
                                imageVector = if (uiState.settings.soundEnabled) {
                                    Icons.AutoMirrored.Filled.VolumeUp
                                } else {
                                    Icons.AutoMirrored.Filled.VolumeOff
                                },
                                contentDescription = stringResource(R.string.cd_sound_toggle),
                                tint = if (uiState.settings.soundEnabled) SonarCyan else MutedSteel
                            )
                        }
                        IconButton(
                            onClick = onToggleHaptics,
                            modifier = Modifier.testTag("toggle_haptics_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Vibration,
                                contentDescription = stringResource(R.string.cd_haptics_toggle),
                                tint = if (uiState.settings.hapticsEnabled) SonarCyan else MutedSteel
                            )
                        }
                    }
                }
            }

            // Hero Banner
            item {
                val previewPainter = if (LocalInspectionMode.current) {
                    painterResource(R.drawable.img_hangar_hero)
                } else null

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(16f / 9f)
                        .clip(RoundedCornerShape(20.dp))
                        .border(1.dp, HorizonOutline.copy(alpha = 0.7f), RoundedCornerShape(20.dp))
                ) {
                    AsyncImage(
                        model = R.drawable.img_hangar_hero,
                        contentDescription = stringResource(R.string.cd_hero_banner),
                        placeholder = previewPainter,
                        error = previewPainter,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    0f to Color.Transparent,
                                    0.42f to Color.Black.copy(alpha = 0.15f),
                                    1f to AbyssNavy.copy(alpha = 0.94f)
                                )
                            )
                    )
                    Surface(
                        color = AbyssNavy.copy(alpha = 0.85f),
                        shape = RoundedCornerShape(50.dp),
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(12.dp)
                            .border(1.dp, XemGold.copy(alpha = 0.7f), RoundedCornerShape(50.dp))
                    ) {
                        Text(
                            text = "XEM vs DOGE • SOL • ETH • BTC",
                            style = MaterialTheme.typography.labelSmall,
                            fontFamily = JetBrainsMonoFamily,
                            color = XemGoldBright,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }

                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(16.dp)
                    ) {
                        Text(
                            text = "LEAD PILOT: ${activePlane.code} ${activePlane.name.uppercase()}",
                            style = MaterialTheme.typography.labelSmall,
                            color = SonarCyan
                        )
                        Text(
                            text = "Rule the Crypto Skies.",
                            style = MaterialTheme.typography.headlineLarge,
                            color = HullWhite
                        )
                    }
                }
            }

            // Primary Play CTA
            item {
                Button(
                    onClick = onPlayClick,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(58.dp)
                        .testTag("play_mission_button"),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = XemGold,
                        contentColor = AbyssNavy
                    )
                ) {
                    Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(28.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.action_play_mission).uppercase(),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // Active XEM Plane Card (Tap to switch in Armada)
            item {
                Surface(
                    color = CarrierSlate,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, SonarCyan.copy(alpha = 0.55f), RoundedCornerShape(16.dp))
                        .clickable { onOpenArmada() }
                        .testTag("active_plane_card")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(62.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(AbyssNavy),
                            contentAlignment = Alignment.Center
                        ) {
                            Canvas(modifier = Modifier.fillMaxSize().padding(4.dp)) {
                                GameCanvasRenderer.drawHeroPreview(this, activePlane.id)
                            }
                        }
                        Spacer(Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${activePlane.code} ${activePlane.name}",
                                style = MaterialTheme.typography.titleMedium,
                                color = HullWhite
                            )
                            Text(
                                text = "${activePlane.role} • WPN Lv.${activePlane.startingWeaponLevel} • ${activePlane.startingLives} Lives • ${activePlane.startingBombs} EMP",
                                style = MaterialTheme.typography.labelSmall,
                                color = MutedSteel,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Surface(
                            color = SonarCyan.copy(alpha = 0.16f),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = "CHANGE",
                                style = MaterialTheme.typography.labelSmall,
                                color = SonarCyan,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                            )
                        }
                    }
                }
            }

            // 3 Telemetry Stats
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    HangarStatCard("BEST SCORE", uiState.bestScore.toString(), Icons.Filled.EmojiEvents, XemGoldBright, Modifier.weight(1f))
                    HangarStatCard("XEM STARS", uiState.totalMedals.toString(), Icons.Filled.Star, SonarCyan, Modifier.weight(1f))
                    HangarStatCard("KILLS", uiState.totalEnemiesDestroyed.toString(), Icons.Filled.MilitaryTech, SignalEmerald, Modifier.weight(1f))
                }
            }

            // 5 Crypto Combat Sectors
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "AIRSPACE SECTORS",
                        style = MaterialTheme.typography.labelLarge,
                        color = MutedSteel
                    )
                    CAMPAIGN_LEVELS.forEach { lvl ->
                        val isBossSector = lvl.hasFinalBoss || lvl.hasMiniBoss
                        val reached = uiState.bestLevel >= lvl.number
                        Card(
                            colors = CardDefaults.cardColors(containerColor = CarrierSlate),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(
                                    1.dp,
                                    when {
                                        lvl.hasFinalBoss -> XemGold.copy(alpha = 0.6f)
                                        lvl.hasMiniBoss -> Color(0xFF818CF8).copy(alpha = 0.55f)
                                        else -> HorizonOutline.copy(alpha = 0.4f)
                                    },
                                    RoundedCornerShape(14.dp)
                                )
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(CircleShape)
                                        .background(
                                            when {
                                                lvl.hasFinalBoss -> XemGold.copy(alpha = 0.22f)
                                                lvl.hasMiniBoss -> Color(0xFF818CF8).copy(alpha = 0.22f)
                                                reached -> SignalEmerald.copy(alpha = 0.2f)
                                                else -> SonarCyan.copy(alpha = 0.14f)
                                            }
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (isBossSector) {
                                        Icon(
                                            imageVector = Icons.Filled.AirplanemodeActive,
                                            contentDescription = null,
                                            tint = if (lvl.hasFinalBoss) XemGoldBright else Color(0xFF818CF8),
                                            modifier = Modifier.size(18.dp)
                                        )
                                    } else {
                                        Text(
                                            text = lvl.number.toString(),
                                            style = MaterialTheme.typography.titleMedium,
                                            color = if (reached) SignalEmerald else SonarCyan
                                        )
                                    }
                                }
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = lvl.codename,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = HullWhite
                                    )
                                    Text(
                                        text = lvl.fleetPreview,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontFamily = JetBrainsMonoFamily,
                                        color = MutedSteel
                                    )
                                }
                                Surface(
                                    color = when {
                                        lvl.hasFinalBoss -> XemGold.copy(alpha = 0.2f)
                                        lvl.hasMiniBoss -> Color(0xFF818CF8).copy(alpha = 0.2f)
                                        else -> SonarCyan.copy(alpha = 0.14f)
                                    },
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text(
                                        text = when {
                                            lvl.hasFinalBoss -> "BOSS"
                                            lvl.hasMiniBoss -> "MID"
                                            else -> "LVL ${lvl.number}"
                                        },
                                        style = MaterialTheme.typography.labelSmall,
                                        color = when {
                                            lvl.hasFinalBoss -> XemGoldBright
                                            lvl.hasMiniBoss -> Color(0xFF818CF8)
                                            else -> SonarCyan
                                        },
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            item { Spacer(Modifier.height(12.dp)) }
        }
    }
}

@Composable
private fun HangarStatCard(
    title: String,
    value: String,
    icon: ImageVector,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = CarrierSlate),
        shape = RoundedCornerShape(14.dp),
        modifier = modifier.border(1.dp, HorizonOutline.copy(alpha = 0.5f), RoundedCornerShape(14.dp))
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(18.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                fontFamily = JetBrainsMonoFamily,
                color = HullWhite,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall,
                color = MutedSteel,
                maxLines = 1
            )
        }
    }
}

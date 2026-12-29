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
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.MilitaryTech
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.RocketLaunch
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Vibration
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
import com.example.ui.theme.DeepOcean
import com.example.ui.theme.HorizonOutline
import com.example.ui.theme.HullWhite
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.MutedSteel
import com.example.ui.theme.SignalEmerald
import com.example.ui.theme.SonarCyan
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
                Brush.verticalGradient(
                    0f to AbyssNavy,
                    0.35f to DeepOcean,
                    1f to AbyssNavy
                )
            )
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 640.dp)
                .align(Alignment.TopCenter),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Sleek Minimal Top Bar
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
                                .clip(RoundedCornerShape(12.dp))
                                .background(
                                    Brush.linearGradient(listOf(SonarCyan.copy(alpha = 0.25f), XemGold.copy(alpha = 0.22f)))
                                )
                                .border(
                                    1.dp,
                                    Brush.linearGradient(listOf(SonarCyan, XemGoldBright)),
                                    RoundedCornerShape(12.dp)
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.RocketLaunch,
                                contentDescription = null,
                                tint = HullWhite,
                                modifier = Modifier.size(20.dp)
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
                                text = "ORBITAL STRIKE",
                                style = MaterialTheme.typography.labelSmall,
                                color = SonarCyan
                            )
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .clip(RoundedCornerShape(50.dp))
                            .background(CarrierSlate.copy(alpha = 0.8f))
                            .border(1.dp, HorizonOutline.copy(alpha = 0.7f), RoundedCornerShape(50.dp))
                    ) {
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
                                tint = if (uiState.settings.soundEnabled) SonarCyan else MutedSteel,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        IconButton(
                            onClick = onToggleHaptics,
                            modifier = Modifier.testTag("toggle_haptics_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Vibration,
                                contentDescription = stringResource(R.string.cd_haptics_toggle),
                                tint = if (uiState.settings.hapticsEnabled) SonarCyan else MutedSteel,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }

            // AAA Modern Key Art Hero Banner
            item {
                val previewPainter = if (LocalInspectionMode.current) {
                    painterResource(R.drawable.img_modern_hero)
                } else null

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(16f / 9.2f)
                        .clip(RoundedCornerShape(24.dp))
                        .border(
                            1.dp,
                            Brush.linearGradient(
                                listOf(SonarCyan.copy(alpha = 0.65f), HorizonOutline, XemGoldBright.copy(alpha = 0.5f))
                            ),
                            RoundedCornerShape(24.dp)
                        )
                ) {
                    AsyncImage(
                        model = R.drawable.img_modern_hero,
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
                                    0.45f to Color.Black.copy(alpha = 0.12f),
                                    1f to AbyssNavy.copy(alpha = 0.96f)
                                )
                            )
                    )

                    // Floating cyber pill badge
                    Surface(
                        color = AbyssNavy.copy(alpha = 0.72f),
                        shape = RoundedCornerShape(50.dp),
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(12.dp)
                            .border(1.dp, SonarCyan.copy(alpha = 0.65f), RoundedCornerShape(50.dp))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(SignalEmerald)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = "XEM vs DOGE • SOL • ETH • BTC",
                                style = MaterialTheme.typography.labelSmall,
                                fontFamily = JetBrainsMonoFamily,
                                color = HullWhite
                            )
                        }
                    }

                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(16.dp)
                    ) {
                        Text(
                            text = "${activePlane.code} • ${activePlane.role.uppercase()}",
                            style = MaterialTheme.typography.labelSmall,
                            color = XemGoldBright
                        )
                        Text(
                            text = "Own the Stratosphere.",
                            style = MaterialTheme.typography.headlineLarge,
                            color = HullWhite
                        )
                    }
                }
            }

            // Luminous Gradient Launch CTA
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(58.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(
                            Brush.horizontalGradient(listOf(XemGold, XemGoldBright, Color(0xFFFDE047)))
                        )
                        .border(1.dp, Color.White.copy(alpha = 0.45f), RoundedCornerShape(18.dp))
                        .clickable { onPlayClick() }
                        .testTag("play_mission_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.PlayArrow,
                            contentDescription = null,
                            tint = AbyssNavy,
                            modifier = Modifier.size(28.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = stringResource(R.string.action_play_mission).uppercase(),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = AbyssNavy
                        )
                    }
                }
            }

            // Spotlight Active Jet Card
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(
                            Brush.horizontalGradient(listOf(CarrierSlate, Color(0xFF13223F), CarrierSlate))
                        )
                        .border(
                            1.dp,
                            Brush.horizontalGradient(listOf(SonarCyan.copy(alpha = 0.55f), HorizonOutline)),
                            RoundedCornerShape(20.dp)
                        )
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
                                .size(66.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(AbyssNavy.copy(alpha = 0.85f))
                                .border(1.dp, HorizonOutline.copy(alpha = 0.6f), RoundedCornerShape(16.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Canvas(modifier = Modifier.fillMaxSize().padding(3.dp)) {
                                GameCanvasRenderer.drawHeroPreview(this, activePlane.id)
                            }
                        }
                        Spacer(Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text(
                                text = "${activePlane.code} ${activePlane.name}",
                                style = MaterialTheme.typography.titleLarge,
                                color = HullWhite
                            )
                            Text(
                                text = "WPN Lv.${activePlane.startingWeaponLevel}  •  ${activePlane.startingLives} HULL  •  ${activePlane.startingBombs} EMP",
                                style = MaterialTheme.typography.labelSmall,
                                fontFamily = JetBrainsMonoFamily,
                                color = SonarCyan,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(SonarCyan.copy(alpha = 0.14f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.ChevronRight,
                                contentDescription = stringResource(R.string.action_open_armada),
                                tint = SonarCyan
                            )
                        }
                    }
                }
            }

            // Glass Stat Pills Row
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ModernStatPill("HIGH SCORE", uiState.bestScore.toString(), Icons.Filled.EmojiEvents, XemGoldBright, Modifier.weight(1f))
                    ModernStatPill("XEM STARS", uiState.totalMedals.toString(), Icons.Filled.Star, SonarCyan, Modifier.weight(1f))
                    ModernStatPill("ELIMINATED", uiState.totalEnemiesDestroyed.toString(), Icons.Filled.MilitaryTech, SignalEmerald, Modifier.weight(1f))
                }
            }

            // Orbital Sector Roadmap
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "ORBITAL SECTORS",
                            style = MaterialTheme.typography.labelLarge,
                            color = MutedSteel
                        )
                        Text(
                            text = "${uiState.clearedCount} CLEARED",
                            style = MaterialTheme.typography.labelSmall,
                            fontFamily = JetBrainsMonoFamily,
                            color = SignalEmerald
                        )
                    }

                    CAMPAIGN_LEVELS.forEach { lvl ->
                        val accent = when {
                            lvl.hasFinalBoss -> XemGoldBright
                            lvl.hasMiniBoss -> Color(0xFF818CF8)
                            uiState.bestLevel >= lvl.number -> SignalEmerald
                            else -> SonarCyan
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(CarrierSlate.copy(alpha = 0.85f))
                                .border(1.dp, accent.copy(alpha = 0.28f), RoundedCornerShape(16.dp))
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .width(4.dp)
                                    .height(30.dp)
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(accent)
                            )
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
                                color = accent.copy(alpha = 0.14f),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(
                                    text = when {
                                        lvl.hasFinalBoss -> "BOSS"
                                        lvl.hasMiniBoss -> "MID"
                                        else -> "0${lvl.number}"
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    fontFamily = JetBrainsMonoFamily,
                                    color = accent,
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                }
            }

            item { Spacer(Modifier.height(10.dp)) }
        }
    }
}

@Composable
private fun ModernStatPill(
    title: String,
    value: String,
    icon: ImageVector,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(CarrierSlate.copy(alpha = 0.9f))
            .border(1.dp, HorizonOutline.copy(alpha = 0.7f), RoundedCornerShape(16.dp))
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(0.45f)
                .height(2.5.dp)
                .clip(RoundedCornerShape(50.dp))
                .background(accent)
        )
        Spacer(Modifier.height(2.dp))
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
            Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(15.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                fontFamily = JetBrainsMonoFamily,
                color = HullWhite,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Text(
            text = title,
            style = MaterialTheme.typography.labelSmall,
            color = MutedSteel,
            maxLines = 1
        )
    }
}

package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AirplanemodeActive
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.MilitaryTech
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.db.ScoreRecordEntity
import com.example.ui.SkyWingUiState
import com.example.ui.theme.AbyssNavy
import com.example.ui.theme.CarrierSlate
import com.example.ui.theme.HorizonOutline
import com.example.ui.theme.HullWhite
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.MutedSteel
import com.example.ui.theme.SignalEmerald
import com.example.ui.theme.SonarCyan
import com.example.ui.theme.XemGoldBright
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun ScoresScreen(
    uiState: SkyWingUiState,
    modifier: Modifier = Modifier
) {
    var clearedOnly by remember { mutableStateOf(false) }
    val filtered = remember(uiState.scores, clearedOnly) {
        if (clearedOnly) uiState.scores.filter { it.cleared } else uiState.scores
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(AbyssNavy)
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
                Column {
                    Text(
                        text = "FLIGHT RECORDS",
                        style = MaterialTheme.typography.headlineLarge,
                        color = HullWhite
                    )
                    Text(
                        text = "Top sorties and XEM squadron combat stats",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MutedSteel
                    )
                }
            }

            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        ScoreStatTile("TOP SCORE", uiState.bestScore.toString(), Icons.Filled.EmojiEvents, XemGoldBright, Modifier.weight(1f))
                        ScoreStatTile("BEST SECTOR", "SEC ${uiState.bestLevel}", Icons.Filled.MilitaryTech, SonarCyan, Modifier.weight(1f))
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        ScoreStatTile("FLEET DOWNED", uiState.totalEnemiesDestroyed.toString(), Icons.Filled.AirplanemodeActive, HullWhite, Modifier.weight(1f))
                        ScoreStatTile("XEM STARS", uiState.totalMedals.toString(), Icons.Filled.Star, SignalEmerald, Modifier.weight(1f))
                    }
                }
            }

            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = !clearedOnly,
                        onClick = { clearedOnly = false },
                        label = { Text("All Sorties") },
                        modifier = Modifier.testTag("filter_all_flights")
                    )
                    FilterChip(
                        selected = clearedOnly,
                        onClick = { clearedOnly = true },
                        label = { Text("Cleared Only") },
                        modifier = Modifier.testTag("filter_cleared_only")
                    )
                }
            }

            if (filtered.isEmpty()) {
                item {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = CarrierSlate.copy(alpha = 0.65f)),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(28.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Filled.EmojiEvents, contentDescription = null, tint = SonarCyan.copy(alpha = 0.7f), modifier = Modifier.size(36.dp))
                            Text(
                                text = if (clearedOnly) "No cleared campaigns yet" else "No sorties logged yet",
                                style = MaterialTheme.typography.titleMedium,
                                color = HullWhite
                            )
                            Text(
                                text = if (clearedOnly) "Defeat the BTC-TITAN flagship in Sector 5 to earn your first victory badge." else "Launch your XEM fighter from the Hangar to record your best runs.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MutedSteel
                            )
                        }
                    }
                }
            } else {
                itemsIndexed(filtered, key = { _, item -> item.id }) { idx, record ->
                    ScoreRowCard(rank = idx + 1, record = record)
                }
            }

            item { Spacer(Modifier.height(12.dp)) }
        }
    }
}

@Composable
private fun ScoreStatTile(
    label: String,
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
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(accent.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(20.dp))
            }
            Spacer(Modifier.width(12.dp))
            Column {
                Text(
                    text = value,
                    style = MaterialTheme.typography.titleLarge,
                    fontFamily = JetBrainsMonoFamily,
                    color = HullWhite
                )
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    color = MutedSteel
                )
            }
        }
    }
}

@Composable
private fun ScoreRowCard(rank: Int, record: ScoreRecordEntity) {
    val dateFormat = remember { SimpleDateFormat("dd MMM HH:mm", Locale.getDefault()) }
    val rankColor = when (rank) {
        1 -> XemGoldBright
        2 -> HullWhite
        3 -> Color(0xFFFDBA74)
        else -> MutedSteel
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = CarrierSlate),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(
                1.dp,
                if (record.cleared) SignalEmerald.copy(alpha = 0.45f) else HorizonOutline.copy(alpha = 0.4f),
                RoundedCornerShape(14.dp)
            )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(rankColor.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "#$rank",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = rankColor
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = record.score.toString(),
                        style = MaterialTheme.typography.titleLarge,
                        fontFamily = JetBrainsMonoFamily,
                        color = HullWhite
                    )
                    if (record.cleared) {
                        Surface(
                            color = SignalEmerald.copy(alpha = 0.2f),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = "CLEARED",
                                style = MaterialTheme.typography.labelSmall,
                                color = SignalEmerald,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                            )
                        }
                    } else {
                        Surface(
                            color = SonarCyan.copy(alpha = 0.14f),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = record.planeCode,
                                style = MaterialTheme.typography.labelSmall,
                                fontFamily = JetBrainsMonoFamily,
                                color = SonarCyan,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                            )
                        }
                    }
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "SEC ${record.levelReached} • ${record.enemiesDestroyed} kills",
                        style = MaterialTheme.typography.labelSmall,
                        color = MutedSteel
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Star, contentDescription = null, tint = XemGoldBright, modifier = Modifier.size(12.dp))
                        Spacer(Modifier.width(3.dp))
                        Text(
                            text = "${record.xemMedalsCollected} stars",
                            style = MaterialTheme.typography.labelSmall,
                            fontFamily = JetBrainsMonoFamily,
                            color = XemGoldBright
                        )
                    }
                }
                Text(
                    text = dateFormat.format(Date(record.playedAtMillis)),
                    style = MaterialTheme.typography.labelSmall,
                    color = MutedSteel.copy(alpha = 0.7f)
                )
            }
        }
    }
}

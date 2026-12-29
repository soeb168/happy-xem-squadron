package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AirplanemodeActive
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.FlightTakeoff
import androidx.compose.material.icons.outlined.AirplanemodeActive
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.FlightTakeoff
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.game.ArcadeSoundEngine
import com.example.ui.SkyWingUiState
import com.example.ui.SkyWingViewModel
import com.example.ui.screens.ArmadaScreen
import com.example.ui.screens.GameScreen
import com.example.ui.screens.HangarScreen
import com.example.ui.screens.ScoresScreen
import com.example.ui.theme.AbyssNavy
import com.example.ui.theme.DeepOcean
import com.example.ui.theme.HullWhite
import com.example.ui.theme.MutedSteel
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.theme.RadarSurfaceHigh
import com.example.ui.theme.SonarCyan

private enum class AppTab(
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val tag: String
) {
    HANGAR(R.string.nav_hangar, Icons.Filled.FlightTakeoff, Icons.Outlined.FlightTakeoff, "nav_hangar"),
    ARMADA(R.string.nav_armada, Icons.Filled.AirplanemodeActive, Icons.Outlined.AirplanemodeActive, "nav_armada"),
    SCORES(R.string.nav_scores, Icons.Filled.EmojiEvents, Icons.Outlined.EmojiEvents, "nav_scores")
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                SkyWingApp()
            }
        }
    }
}

@Composable
fun SkyWingApp(vm: SkyWingViewModel = viewModel()) {
    val uiState by vm.uiState.collectAsStateWithLifecycle()
    var activeTab by rememberSaveable { mutableStateOf(AppTab.HANGAR) }
    var isPlaying by rememberSaveable { mutableStateOf(false) }

    val snackbarHostState = remember { SnackbarHostState() }
    val soundEngine = remember { ArcadeSoundEngine() }

    DisposableEffect(Unit) {
        onDispose { soundEngine.release() }
    }

    LaunchedEffect(uiState.toastMessage) {
        val msg = uiState.toastMessage ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(msg)
        vm.clearToast()
    }

    if (isPlaying) {
        Box(modifier = Modifier.fillMaxSize()) {
            GameScreen(
                heroSpec = uiState.selectedPlane,
                soundEngine = soundEngine,
                soundEnabled = uiState.settings.soundEnabled,
                hapticsEnabled = uiState.settings.hapticsEnabled,
                onGameFinished = { score, lvl, cleared, kills, medals, code ->
                    vm.onGameFinished(score, lvl, cleared, kills, medals, code)
                },
                onExitToHangar = {
                    isPlaying = false
                    activeTab = AppTab.HANGAR
                },
                onOpenArmada = {
                    isPlaying = false
                    activeTab = AppTab.ARMADA
                }
            )
            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 112.dp, start = 16.dp, end = 16.dp)
            )
        }
        return
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        if (useRail) {
            Scaffold(
                containerColor = AbyssNavy,
                contentWindowInsets = WindowInsets.safeDrawing,
                snackbarHost = { SnackbarHost(snackbarHostState) }
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    NavigationRail(
                        containerColor = DeepOcean,
                        contentColor = HullWhite
                    ) {
                        AppTab.entries.forEach { tab ->
                            val selected = tab == activeTab
                            NavigationRailItem(
                                selected = selected,
                                onClick = { activeTab = tab },
                                icon = {
                                    Icon(
                                        if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = stringResource(tab.labelRes)
                                    )
                                },
                                label = { Text(stringResource(tab.labelRes)) },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = SonarCyan,
                                    selectedTextColor = SonarCyan,
                                    indicatorColor = RadarSurfaceHigh,
                                    unselectedIconColor = MutedSteel,
                                    unselectedTextColor = MutedSteel
                                ),
                                modifier = Modifier.testTag(tab.tag)
                            )
                        }
                    }
                    TabContent(
                        activeTab = activeTab,
                        uiState = uiState,
                        vm = vm,
                        onPlay = { isPlaying = true },
                        onOpenArmada = { activeTab = AppTab.ARMADA },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        } else {
            Scaffold(
                containerColor = AbyssNavy,
                contentWindowInsets = WindowInsets.safeDrawing,
                snackbarHost = { SnackbarHost(snackbarHostState) },
                bottomBar = {
                    androidx.compose.foundation.layout.Column {
                        androidx.compose.material3.HorizontalDivider(
                            thickness = 1.dp,
                            color = com.example.ui.theme.HorizonOutline.copy(alpha = 0.6f)
                        )
                        NavigationBar(
                            containerColor = DeepOcean,
                            windowInsets = WindowInsets.navigationBars
                        ) {
                            AppTab.entries.forEach { tab ->
                                val selected = tab == activeTab
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { activeTab = tab },
                                    icon = {
                                        Icon(
                                            if (selected) tab.selectedIcon else tab.unselectedIcon,
                                            contentDescription = stringResource(tab.labelRes)
                                        )
                                    },
                                    label = { Text(stringResource(tab.labelRes)) },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = SonarCyan,
                                        selectedTextColor = SonarCyan,
                                        indicatorColor = RadarSurfaceHigh,
                                        unselectedIconColor = MutedSteel,
                                        unselectedTextColor = MutedSteel
                                    ),
                                    modifier = Modifier.testTag(tab.tag)
                                )
                            }
                        }
                    }
                }
            ) { innerPadding ->
                TabContent(
                    activeTab = activeTab,
                    uiState = uiState,
                    vm = vm,
                    onPlay = { isPlaying = true },
                    onOpenArmada = { activeTab = AppTab.ARMADA },
                    modifier = Modifier.padding(innerPadding)
                )
            }
        }
    }
}

@Composable
private fun TabContent(
    activeTab: AppTab,
    uiState: SkyWingUiState,
    vm: SkyWingViewModel,
    onPlay: () -> Unit,
    onOpenArmada: () -> Unit,
    modifier: Modifier = Modifier
) {
    when (activeTab) {
        AppTab.HANGAR -> HangarScreen(
            uiState = uiState,
            onPlayClick = onPlay,
            onOpenArmada = onOpenArmada,
            onToggleSound = { vm.setSoundEnabled(!uiState.settings.soundEnabled) },
            onToggleHaptics = { vm.setHapticsEnabled(!uiState.settings.hapticsEnabled) },
            modifier = modifier
        )
        AppTab.ARMADA -> ArmadaScreen(
            uiState = uiState,
            onSelectPlane = { vm.selectPlane(it) },
            modifier = modifier
        )
        AppTab.SCORES -> ScoresScreen(
            uiState = uiState,
            modifier = modifier
        )
    }
}

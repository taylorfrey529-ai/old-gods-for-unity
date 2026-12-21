package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountTree
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material.icons.outlined.AccountTree
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Public
import androidx.compose.material.icons.outlined.Terminal
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import com.example.ui.screens.ArchetypesScreen
import com.example.ui.screens.DiagnosticsScreen
import com.example.ui.screens.ObservatoryScreen
import com.example.ui.screens.RitualsGraphScreen
import com.example.ui.theme.OldGodsTheme
import com.example.viewmodel.OldGodsViewModel

enum class AppDestination(
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val tag: String
) {
    Observatory(
        labelRes = R.string.nav_world,
        selectedIcon = Icons.Filled.Public,
        unselectedIcon = Icons.Outlined.Public,
        tag = "nav_observatory"
    ),
    Archetypes(
        labelRes = R.string.nav_archetypes,
        selectedIcon = Icons.Filled.AutoAwesome,
        unselectedIcon = Icons.Outlined.AutoAwesome,
        tag = "nav_archetypes"
    ),
    RitualsGraph(
        labelRes = R.string.nav_rituals,
        selectedIcon = Icons.Filled.AccountTree,
        unselectedIcon = Icons.Outlined.AccountTree,
        tag = "nav_rituals_graph"
    ),
    Diagnostics(
        labelRes = R.string.nav_diagnostics,
        selectedIcon = Icons.Filled.Terminal,
        unselectedIcon = Icons.Outlined.Terminal,
        tag = "nav_diagnostics"
    )
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )
        setContent {
            OldGodsTheme {
                OldGodsApp()
            }
        }
    }
}

@Composable
fun OldGodsApp(viewModel: OldGodsViewModel = viewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var currentDestination by rememberSaveable { mutableStateOf(AppDestination.Observatory) }
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(state.bannerMessage) {
        val message = state.bannerMessage ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(message)
        viewModel.clearBanner()
    }

    BackHandler(enabled = currentDestination != AppDestination.Observatory) {
        currentDestination = AppDestination.Observatory
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useRail = maxWidth >= 600.dp

            Scaffold(
                containerColor = MaterialTheme.colorScheme.background,
                contentWindowInsets = WindowInsets.safeDrawing,
                snackbarHost = { SnackbarHost(snackbarHostState) },
                bottomBar = {
                    if (!useRail) {
                        NavigationBar(
                            containerColor = MaterialTheme.colorScheme.surface,
                            windowInsets = WindowInsets.navigationBars
                        ) {
                            AppDestination.entries.forEach { dest ->
                                val selected = dest == currentDestination
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { currentDestination = dest },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                            contentDescription = stringResource(dest.labelRes)
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = stringResource(dest.labelRes),
                                            maxLines = 1
                                        )
                                    },
                                    modifier = Modifier.testTag(dest.tag)
                                )
                            }
                        }
                    }
                }
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    if (useRail) {
                        NavigationRail(
                            containerColor = MaterialTheme.colorScheme.surface,
                            modifier = Modifier
                                .fillMaxHeight()
                                .statusBarsPadding()
                        ) {
                            AppDestination.entries.forEach { dest ->
                                val selected = dest == currentDestination
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = { currentDestination = dest },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                            contentDescription = stringResource(dest.labelRes)
                                        )
                                    },
                                    label = { Text(stringResource(dest.labelRes), maxLines = 1) },
                                    modifier = Modifier.testTag(dest.tag)
                                )
                            }
                        }
                    }

                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.TopCenter
                    ) {
                        val contentModifier = Modifier
                            .fillMaxSize()
                            .widthIn(max = 860.dp)

                        when (currentDestination) {
                            AppDestination.Observatory -> ObservatoryScreen(
                                state = state,
                                onToggleRunning = viewModel::toggleRunning,
                                onStepOne = { viewModel.stepTicks(1) },
                                onStepTen = { viewModel.stepTicks(10) },
                                onReset = viewModel::resetSimulation,
                                onInjectResonance = { viewModel.injectResonance(it, 10f) },
                                onFoundCult = viewModel::foundCult,
                                onSaveSnapshot = viewModel::saveSnapshot,
                                onLoadSnapshot = viewModel::loadSnapshot,
                                onInspectJson = viewModel::openSnapshotJsonPreview,
                                onDismissJson = viewModel::closeSnapshotJsonPreview,
                                modifier = contentModifier
                            )

                            AppDestination.Archetypes -> ArchetypesScreen(
                                state = state,
                                onSelectArchetype = viewModel::selectArchetype,
                                onToggleContainment = viewModel::toggleArchetypeContainment,
                                onPurgeLivingHeart = viewModel::purgeLivingHeart,
                                onFeedEndlessHunger = { viewModel.feedEndlessHunger(20f) },
                                onRegisterDreamer = viewModel::registerDreamer,
                                onSootheDreamers = viewModel::sootheDreamers,
                                onStabilizeBlackArchive = viewModel::stabilizeBlackArchive,
                                onAdjustNpcPressure = viewModel::adjustNpcPressure,
                                onTriggerAbility = viewModel::triggerAbility,
                                modifier = contentModifier
                            )

                            AppDestination.RitualsGraph -> RitualsGraphScreen(
                                state = state,
                                onExecuteRitual = viewModel::executeRitual,
                                onAddNode = viewModel::addGraphNode,
                                onStepGraph = viewModel::stepGraphOnly,
                                onValidateGraph = viewModel::validateGraphNow,
                                onToggleInvalidEdge = viewModel::toggleTestInvalidEdge,
                                modifier = contentModifier
                            )

                            AppDestination.Diagnostics -> DiagnosticsScreen(
                                state = state,
                                onClearDiagnostics = viewModel::clearDiagnostics,
                                modifier = contentModifier
                            )
                        }
                    }
                }
            }
        }
    }
}

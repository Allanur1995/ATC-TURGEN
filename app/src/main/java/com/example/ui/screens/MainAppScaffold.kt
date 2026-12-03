package com.example.ui.screens

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Leaderboard
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Radar
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.Leaderboard
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Radar
import androidx.compose.material.icons.outlined.RecordVoiceOver
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.R
import com.example.data.TraineeRepository
import com.example.ui.viewmodel.RadarViewModel
import com.example.ui.viewmodel.TraineeViewModel
import com.google.firebase.firestore.FirebaseFirestore

const val ROUTE_DASHBOARD = "dashboard"
const val ROUTE_RADAR = "radar"
const val ROUTE_PHRASEOLOGY = "phraseology"
const val ROUTE_SCENARIOS = "scenarios"
const val ROUTE_MARY_AIRPORT = "mary_airport"
const val ROUTE_BADGES = "badges"
const val ROUTE_LEADERBOARD = "leaderboard"
const val ROUTE_PROFILE = "profile"

private data class NavTab(
    val route: String,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

private val navTabs = listOf(
    NavTab(ROUTE_DASHBOARD, R.string.nav_dashboard, Icons.Filled.Dashboard, Icons.Outlined.Dashboard),
    NavTab(ROUTE_RADAR, R.string.nav_radar, Icons.Filled.Radar, Icons.Outlined.Radar),
    NavTab(ROUTE_PHRASEOLOGY, R.string.nav_phraseology, Icons.Filled.RecordVoiceOver, Icons.Outlined.RecordVoiceOver),
    NavTab(ROUTE_LEADERBOARD, R.string.nav_leaderboard, Icons.Filled.Leaderboard, Icons.Outlined.Leaderboard),
    NavTab(ROUTE_PROFILE, R.string.nav_profile, Icons.Filled.Person, Icons.Outlined.Person)
)

@Composable
fun MainAppScaffold(
    currentUserId: String,
    defaultDisplayName: String,
    preferredCallsign: String = "UTAM-TWR"
) {
    val traineeViewModel: TraineeViewModel = viewModel(
        key = currentUserId,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                val databaseId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(databaseId)
                TraineeViewModel(
                    repository = TraineeRepository(db),
                    currentUserId = currentUserId,
                    defaultDisplayName = defaultDisplayName,
                    preferredCallsign = preferredCallsign
                )
            }
        }
    )
    val radarViewModel: RadarViewModel = viewModel(key = "radar_$currentUserId")

    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: ROUTE_DASHBOARD

    val snackbarHostState = remember { SnackbarHostState() }
    val statusBanner by traineeViewModel.statusBanner.collectAsStateWithLifecycle()

    LaunchedEffect(statusBanner) {
        val msg = statusBanner
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            traineeViewModel.clearBanner()
        }
    }

    fun navigateToTab(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 700.dp

        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            bottomBar = {
                if (!useRail) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface
                    ) {
                        navTabs.forEach { tab ->
                            val selected = currentRoute == tab.route
                            val label = stringResource(tab.labelRes)
                            NavigationBarItem(
                                selected = selected,
                                onClick = { navigateToTab(tab.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = label
                                    )
                                },
                                label = { Text(label, maxLines = 1) },
                                modifier = Modifier.testTag("nav_${tab.route}")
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
                        modifier = Modifier.fillMaxHeight()
                    ) {
                        navTabs.forEach { tab ->
                            val selected = currentRoute == tab.route
                            val label = stringResource(tab.labelRes)
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateToTab(tab.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = label
                                    )
                                },
                                label = { Text(label) },
                                modifier = Modifier.testTag("rail_${tab.route}")
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f)) {
                    NavHost(
                        navController = navController,
                        startDestination = ROUTE_DASHBOARD
                    ) {
                        composable(ROUTE_DASHBOARD) {
                            DashboardScreen(
                                traineeViewModel = traineeViewModel,
                                onNavigateToRadar = { navigateToTab(ROUTE_RADAR) },
                                onNavigateToPhraseology = { navigateToTab(ROUTE_PHRASEOLOGY) },
                                onNavigateToMaryAirport = { navController.navigate(ROUTE_MARY_AIRPORT) },
                                onNavigateToScenarios = { navController.navigate(ROUTE_SCENARIOS) },
                                onNavigateToLeaderboard = { navigateToTab(ROUTE_LEADERBOARD) },
                                onNavigateToProfile = { navigateToTab(ROUTE_PROFILE) }
                            )
                        }
                        composable(ROUTE_RADAR) {
                            RadarScreen(
                                radarViewModel = radarViewModel,
                                traineeViewModel = traineeViewModel
                            )
                        }
                        composable(ROUTE_PHRASEOLOGY) {
                            PhraseologyScreen(traineeViewModel = traineeViewModel)
                        }
                        composable(ROUTE_MARY_AIRPORT) {
                            MaryAirportScreen(
                                traineeViewModel = traineeViewModel,
                                onNavigateBack = { navController.popBackStack() },
                                onLaunchRadar = { navigateToTab(ROUTE_RADAR) }
                            )
                        }
                        composable(ROUTE_SCENARIOS) {
                            ScenariosScreen(traineeViewModel = traineeViewModel)
                        }
                        composable(ROUTE_BADGES) {
                            BadgesAndMissionsScreen(
                                traineeViewModel = traineeViewModel,
                                onNavigateBack = { navController.popBackStack() }
                            )
                        }
                        composable(ROUTE_LEADERBOARD) {
                            LeaderboardScreen(
                                traineeViewModel = traineeViewModel,
                                currentUserId = currentUserId
                            )
                        }
                        composable(ROUTE_PROFILE) {
                            AcademyScreen(
                                traineeViewModel = traineeViewModel,
                                onNavigateToBadges = { navController.navigate(ROUTE_BADGES) }
                            )
                        }
                    }
                }
            }
        }
    }
}

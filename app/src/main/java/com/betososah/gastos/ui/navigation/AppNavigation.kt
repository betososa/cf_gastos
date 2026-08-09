package com.betososah.gastos.ui.navigation

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.betososah.gastos.ui.dashboard.DashboardScreen
import com.betososah.gastos.ui.entry.EntryScreen
import com.betososah.gastos.ui.history.HistoryScreen
import com.betososah.gastos.ui.labels.LabelsScreen
import com.betososah.gastos.ui.stats.StatsScreen

@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    val showBottomBar = currentRoute in BottomTab.entries.map { it.route }

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                NavigationBar {
                    BottomTab.entries.forEach { tab ->
                        val selected = backStackEntry?.destination?.hierarchy
                            ?.any { it.route == tab.route } == true
                        NavigationBarItem(
                            selected = selected,
                            onClick = {
                                navController.navigate(tab.route) {
                                    popUpTo(Routes.DASHBOARD) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = { androidx.compose.material3.Icon(tab.icon, tab.label) },
                            label = { Text(tab.label) }
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Routes.DASHBOARD,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Routes.DASHBOARD) {
                DashboardScreen(
                    onAddExpense = { navController.navigate(Routes.ENTRY) },
                    onOpenStats = { navController.navigate(Routes.STATS) }
                )
            }
            composable(Routes.HISTORY) {
                HistoryScreen(onAddExpense = { navController.navigate(Routes.ENTRY) })
            }
            composable(Routes.LABELS) {
                LabelsScreen()
            }
            // Pantalla 3: registro rápido, presentada de forma modal/animada.
            composable(
                Routes.ENTRY,
                enterTransition = {
                    slideIntoContainer(AnimatedContentTransitionScope.SlideDirection.Up, tween(250))
                },
                exitTransition = {
                    slideOutOfContainer(AnimatedContentTransitionScope.SlideDirection.Down, tween(250))
                }
            ) {
                EntryScreen(onDismiss = { navController.popBackStack() })
            }
            // Pantalla 4: estadísticas (fuerza landscape internamente).
            composable(Routes.STATS) {
                StatsScreen(onBack = { navController.popBackStack() })
            }
        }
    }
}

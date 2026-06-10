package com.qrn.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.getValue
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.*
import com.qrn.dashboard.presentation.ui.DashboardScreen
import com.qrn.history.presentation.ui.HistoryScreen
import com.qrn.settings.presentation.ui.SettingsScreen

@Composable
fun QrnNavHost() {
    val navController = rememberNavController()
    val currentEntry  by navController.currentBackStackEntryAsState()
    val currentRoute  = currentEntry?.destination?.route

    val items = listOf(
        Triple(QrnDestination.Dashboard, "Dashboard", Icons.Default.Home),
        Triple(QrnDestination.History,   "History",   Icons.Default.BarChart),
        Triple(QrnDestination.Settings,  "Settings",  Icons.Default.Settings),
    )

    Scaffold(
        bottomBar = {
            NavigationBar {
                items.forEach { (dest, label, icon) ->
                    NavigationBarItem(
                        selected = currentRoute == dest.route,
                        onClick  = {
                            navController.navigate(dest.route) {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState    = true
                            }
                        },
                        icon  = { Icon(icon, contentDescription = label) },
                        label = { Text(label) },
                    )
                }
            }
        },
    ) { innerPadding ->
        NavHost(
            navController    = navController,
            startDestination = QrnDestination.Dashboard.route,
        ) {
            composable(QrnDestination.Dashboard.route) { DashboardScreen() }
            composable(QrnDestination.History.route)   { HistoryScreen() }
            composable(QrnDestination.Settings.route)  { SettingsScreen() }
        }
    }
}

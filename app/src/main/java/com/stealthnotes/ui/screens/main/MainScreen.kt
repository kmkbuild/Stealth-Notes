package com.stealthnotes.ui.screens.main

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.stealthnotes.ui.navigation.Screen
import com.stealthnotes.ui.screens.notes.NotesHomeScreen
import com.stealthnotes.ui.screens.settings.NotesSettingsScreen


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(
    rootNavController: NavHostController,
    mainNavController: NavHostController = rememberNavController()
) {
    Scaffold(
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surfaceVariant,
                contentColor = MaterialTheme.colorScheme.onSurfaceVariant
            ) {
                val navBackStackEntry by mainNavController.currentBackStackEntryAsState()
                val currentDestination = navBackStackEntry?.destination

                NavigationBarItem(
                    icon = { Icon(Icons.Default.List, contentDescription = "Notes") },
                    label = { Text("Notes") },
                    selected = currentDestination?.hierarchy?.any { it.route == Screen.NotesHome.route } == true,
                    onClick = {
                        mainNavController.navigate(Screen.NotesHome.route) {
                            popUpTo(mainNavController.graph.findStartDestination().id) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                )
                NavigationBarItem(
                    icon = { Icon(Icons.Default.Settings, contentDescription = "Settings") },
                    label = { Text("Settings") },
                    selected = currentDestination?.hierarchy?.any { it.route == Screen.NotesSettings.route } == true,
                    onClick = {
                        mainNavController.navigate(Screen.NotesSettings.route) {
                            popUpTo(mainNavController.graph.findStartDestination().id) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                )
            }
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        NavHost(
            navController = mainNavController,
            startDestination = Screen.NotesHome.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Screen.NotesHome.route) {
                NotesHomeScreen(
                    onNewNote = { rootNavController.navigate(Screen.NoteEditor.createRoute()) },
                    onEditNote = { id -> rootNavController.navigate(Screen.NoteEditor.createRoute(id)) },
                    onSetupPassword = { rootNavController.navigate(Screen.PasswordSetup.route) },
                    onOpenSettings = { mainNavController.navigate(Screen.NotesSettings.route) }
                )
            }
            composable(Screen.NotesSettings.route) {
                NotesSettingsScreen(
                    onBack = { mainNavController.navigateUp() },
                    onSecretTrigger = { rootNavController.navigate(Screen.SettingsPinGate.route) }
                )
            }
        }
    }
}

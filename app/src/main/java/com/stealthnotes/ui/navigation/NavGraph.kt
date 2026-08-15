package com.stealthnotes.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import kotlinx.coroutines.launch
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import androidx.compose.ui.platform.LocalContext
import com.stealthnotes.StealthNotesApp
import com.stealthnotes.ui.screens.notes.NoteEditorScreen
import com.stealthnotes.ui.screens.notes.NotesHomeScreen
import com.stealthnotes.ui.screens.settings.VaultSettingsScreen
import com.stealthnotes.ui.screens.settings.NotesSettingsScreen
import com.stealthnotes.ui.screens.settings.DataRecoveryScreen
import com.stealthnotes.ui.screens.vault.AppLockScreen
import com.stealthnotes.ui.screens.vault.UsagePermissionScreen
import com.stealthnotes.ui.screens.vault.hasUsageStatsPermission
import com.stealthnotes.ui.screens.vault.hasOverlayPermission
import com.stealthnotes.ui.screens.setup.ConfirmPasswordScreen
import com.stealthnotes.ui.screens.setup.PasswordSetupScreen
import com.stealthnotes.ui.screens.setup.RecoveryQuestionScreen
import com.stealthnotes.ui.screens.vault.VaultScreen
import com.stealthnotes.ui.screens.settings.SettingsPinGateScreen
import com.stealthnotes.ui.screens.settings.AppLockPinGateScreen
import com.stealthnotes.ui.screens.gallery.HiddenGalleryScreen
import com.stealthnotes.ui.screens.gallery.PhotoViewerScreen
import com.stealthnotes.ui.screens.gallery.VideoPlayerScreen
import com.stealthnotes.ui.screens.notes.ImportNotesScreen
import com.stealthnotes.ui.screens.documents.DocumentVaultScreen
import com.stealthnotes.ui.screens.documents.PdfViewerScreen

@Composable
fun StealthNotesNavGraph(
    navController: NavHostController,
    startDestination: String = Screen.Splash.route,
    isWatchdog: Boolean = false
) {
    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        // ── Splash Screen ─────────────────────────────────────────────────
        composable(route = Screen.Splash.route) {
            com.stealthnotes.ui.screens.main.SplashScreen(
                onSplashComplete = {
                    navController.navigate(Screen.NotesHome.route) {
                        popUpTo(Screen.Splash.route) { inclusive = true }
                    }
                }
            )
        }

        // ── Notes Home ────────────────────────────────────────────────────
        composable(route = Screen.NotesHome.route) {
            NotesHomeScreen(
                onNewNote = { navController.navigate(Screen.NoteEditor.createRoute()) },
                onEditNote = { id -> navController.navigate(Screen.NoteEditor.createRoute(id)) },
                onSetupPassword = { navController.navigate(Screen.PermissionSetup.route) },
                onOpenSettings = { navController.navigate(Screen.NotesSettings.route) }
            )
        }

        // ── Note Editor ───────────────────────────────────────────────────
        composable(
            route = Screen.NoteEditor.route,
            arguments = listOf(
                navArgument("noteId") { type = NavType.LongType; defaultValue = -1L },
                navArgument("isLocked") { type = NavType.BoolType; defaultValue = false }
            )
        ) { backStackEntry ->
            val noteId = backStackEntry.arguments?.getLong("noteId") ?: -1L
            val isLocked = backStackEntry.arguments?.getBoolean("isLocked") ?: false
            NoteEditorScreen(
                noteId = noteId,
                isLocked = isLocked,
                onSave = { navController.popBackStack() },
                onVaultOpen = {
                    navController.navigate(Screen.Vault.route) {
                        popUpTo(Screen.NotesHome.route)
                    }
                },
                onBack = { navController.popBackStack() }
            )
        }



        // ── Password Setup (step 1 – choose PIN) ──────────────────────────
        composable(
            route = Screen.PasswordSetup.route,
            arguments = listOf(navArgument("isChangeMode") { type = NavType.BoolType; defaultValue = false })
        ) { backStackEntry ->
            val isChangeMode = backStackEntry.arguments?.getBoolean("isChangeMode") ?: false
            PasswordSetupScreen(
                onContinue = { pin ->
                    navController.navigate(Screen.ConfirmPassword.createRoute(pin, isChangeMode))
                }
            )
        }

        // ── Confirm Password (step 2 – verify PIN) ────────────────────────
        composable(
            route = Screen.ConfirmPassword.route,
            arguments = listOf(
                navArgument("pin") { type = NavType.StringType },
                navArgument("isChangeMode") { type = NavType.BoolType; defaultValue = false }
            )
        ) { backStackEntry ->
            val pin = backStackEntry.arguments?.getString("pin") ?: ""
            val isChangeMode = backStackEntry.arguments?.getBoolean("isChangeMode") ?: false
            val scope = rememberCoroutineScope()
            ConfirmPasswordScreen(
                pinToConfirm = pin,
                isChangeMode = isChangeMode,
                onConfirmed = { confirmedPin ->
                    if (isChangeMode) {
                        scope.launch {
                            StealthNotesApp.securityPreferences.setPassword(confirmedPin)
                            navController.popBackStack(Screen.VaultSettings.route, inclusive = false)
                        }
                    } else {
                        navController.navigate(Screen.RecoveryQuestion.createRoute(confirmedPin))
                    }
                }
            )
        }


        // ── Recovery Question ─────────────────────────────────────────────
        composable(
            route = Screen.RecoveryQuestion.route,
            arguments = listOf(navArgument("pin") { type = NavType.StringType })
        ) { backStackEntry ->
            val pin = backStackEntry.arguments?.getString("pin") ?: ""
            RecoveryQuestionScreen(
                confirmedPin = pin,
                onProceed = {
                    navController.navigate(Screen.Vault.route) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }

        // ── Usage Permission ──────────────────────────────────────────────
        composable(route = Screen.UsagePermission.route) {
            UsagePermissionScreen(
                onPermissionsGranted = {
                    navController.navigate(Screen.AppLock.route) {
                        popUpTo(Screen.UsagePermission.route) { inclusive = true }
                    }
                },
                onBack = { navController.popBackStack() }
            )
        }

        // ── App Lock Manager ──────────────────────────────────────────────
        composable(route = Screen.AppLock.route) {
            AppLockScreen(
                onComplete = { navController.popBackStack() },
                onBack = { navController.popBackStack() }
            )
        }

        // ── Vault Dashboard ───────────────────────────────────────────────
        composable(route = Screen.Vault.route) {
            val context = androidx.compose.ui.platform.LocalContext.current
            VaultScreen(
                onBack = {
                    navController.navigate(Screen.NotesHome.route) {
                        popUpTo(0) { inclusive = true }
                    }
                },
                onAddApps = { 
                    if (!hasUsageStatsPermission(context) || !hasOverlayPermission(context)) {
                        navController.navigate(Screen.UsagePermission.route)
                    } else {
                        navController.navigate(Screen.AppLock.route) 
                    }
                },
                onSettings = { navController.navigate(Screen.SettingsPinGate.route) },
                onEditNote = { id -> navController.navigate(Screen.NoteEditor.createRoute(id, isLocked = true)) },
                onGalleryClick = { navController.navigate(Screen.HiddenGallery.route) },
                onDocumentsClick = { navController.navigate(Screen.DocumentVault.route) },
                onImportNotesClick = { navController.navigate(Screen.ImportNotes.route) },
                onCreateNewNoteClick = { navController.navigate(Screen.NoteEditor.createRoute(-1L, true)) }
            )
        }

        // ── Gallery ───────────────────────────────────────────────────────
        composable(route = Screen.HiddenGallery.route) {
            HiddenGalleryScreen(
                onBack = { navController.popBackStack() },
                onMediaClick = { id, isVideo ->
                    if (isVideo) {
                        navController.navigate(Screen.VideoPlayer.createRoute(id))
                    } else {
                        navController.navigate(Screen.PhotoViewer.createRoute(id))
                    }
                }
            )
        }

        composable(
            route = Screen.PhotoViewer.route,
            arguments = listOf(navArgument("mediaId") { type = NavType.LongType })
        ) { backStackEntry ->
            val mediaId = backStackEntry.arguments?.getLong("mediaId") ?: -1L
            PhotoViewerScreen(
                mediaId = mediaId,
                onBack = { navController.popBackStack() }
            )
        }

        composable(
            route = Screen.VideoPlayer.route,
            arguments = listOf(navArgument("mediaId") { type = NavType.LongType })
        ) { backStackEntry ->
            val mediaId = backStackEntry.arguments?.getLong("mediaId") ?: -1L
            VideoPlayerScreen(
                mediaId = mediaId,
                onBack = { navController.popBackStack() }
            )
        }

        // ── Settings PIN Gate (requires PIN if vault is set up) ───────────
        composable(route = Screen.SettingsPinGate.route) {
            val context = androidx.compose.ui.platform.LocalContext.current
            SettingsPinGateScreen(
                onUnlocked = {
                    if (isWatchdog) {
                        // Watchdog is handled by AppLockPinGate now, this is for standard vault settings access
                        (context as? android.app.Activity)?.finishAndRemoveTask()
                    } else {
                        navController.navigate(Screen.VaultSettings.route) {
                            popUpTo(Screen.SettingsPinGate.route) { inclusive = true }
                        }
                    }
                },
                onBack = { 
                    if (isWatchdog) {
                        (context as? android.app.Activity)?.finishAndRemoveTask()
                    } else {
                        navController.popBackStack() 
                    }
                },
                onForgotPin = { navController.navigate(Screen.DataRecovery.route) }
            )
        }

        // ── App Lock PIN Gate (for locked apps and watchdog) ──────────────
        composable(
            route = Screen.AppLockPinGate.route,
            arguments = listOf(
                navArgument("packageName") { type = NavType.StringType },
                navArgument("isWatchdog") { type = NavType.BoolType }
            )
        ) { backStackEntry ->
            val packageName = backStackEntry.arguments?.getString("packageName") ?: ""
            val isWatchdogParam = backStackEntry.arguments?.getBoolean("isWatchdog") ?: false
            
            AppLockPinGateScreen(
                packageName = packageName,
                isWatchdog = isWatchdogParam,
                onBack = { navController.popBackStack() },
                onForgotPin = { navController.navigate(Screen.DataRecovery.route) }
            )
        }

        // ── Innocent Notes Settings ───────────────────────────────────────
        composable(route = Screen.NotesSettings.route) {
            NotesSettingsScreen(
                onBack = { navController.popBackStack() },
                onSecretTrigger = { navController.navigate(Screen.SettingsPinGate.route) }
            )
        }
        
        // ── Data Recovery (from Notes Settings) ───────────────────────────
        composable(route = Screen.DataRecovery.route) {
            DataRecoveryScreen(
                onBack = { navController.popBackStack() }
            )
        }

        // ── Vault Settings ────────────────────────────────────────────────
        composable(route = Screen.VaultSettings.route) {
            val context = androidx.compose.ui.platform.LocalContext.current
            VaultSettingsScreen(
                onBack = { navController.popBackStack() },
                onChangePassword = { navController.navigate(Screen.PasswordGate.createRoute("change_password")) },
                onSetPassword = { navController.navigate(Screen.PasswordSetup.createRoute(false)) },
                onEditRecovery = { navController.navigate(Screen.PasswordGate.createRoute("edit_recovery")) }
            )
        }
        
        // ── Password Gate (for sensitive settings actions) ────────────────
        composable(
            route = Screen.PasswordGate.route,
            arguments = listOf(navArgument("destination") { type = NavType.StringType })
        ) { backStackEntry ->
            val destination = backStackEntry.arguments?.getString("destination") ?: ""
            SettingsPinGateScreen(
                onUnlocked = {
                    if (destination == "change_password") {
                        navController.navigate(Screen.PasswordSetup.createRoute(isChangeMode = true)) {
                            popUpTo(Screen.PasswordGate.route) { inclusive = true }
                        }
                    } else if (destination == "edit_recovery") {
                        // For now we can navigate to recovery setup or a new screen.
                        // Let's reuse RecoveryQuestionScreen but in "Edit" mode.
                        navController.navigate(Screen.RecoveryQuestion.createRoute("edit")) {
                            popUpTo(Screen.PasswordGate.route) { inclusive = true }
                        }
                    }
                },
                onBack = { navController.popBackStack() },
                onForgotPin = { navController.navigate(Screen.DataRecovery.route) }
            )
        }
        
        // ── Import Notes ──────────────────────────────────────────────────
        composable(route = Screen.ImportNotes.route) {
            ImportNotesScreen(
                onBack = { navController.popBackStack() },
                onImportComplete = { navController.popBackStack() }
            )
        }

        // ── Documents ─────────────────────────────────────────────────────
        composable(route = Screen.DocumentVault.route) {
            DocumentVaultScreen(
                onBack = { navController.popBackStack() },
                onPdfClick = { id -> navController.navigate(Screen.PdfViewer.createRoute(id)) }
            )
        }

        composable(
            route = Screen.PdfViewer.route,
            arguments = listOf(navArgument("documentId") { type = NavType.LongType })
        ) { backStackEntry ->
            val documentId = backStackEntry.arguments?.getLong("documentId") ?: -1L
            PdfViewerScreen(
                documentId = documentId,
                onBack = { navController.popBackStack() }
            )
        }
    }
}

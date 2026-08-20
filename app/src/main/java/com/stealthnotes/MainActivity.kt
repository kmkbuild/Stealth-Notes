package com.stealthnotes

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.fragment.app.FragmentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.view.WindowCompat
import androidx.navigation.compose.rememberNavController
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import com.stealthnotes.ui.navigation.StealthNotesNavGraph
import com.stealthnotes.ui.screens.share.ShareReceiverScreen
import com.stealthnotes.ui.theme.StealthNotesTheme
import com.stealthnotes.service.UsageAppLockService
import com.stealthnotes.ui.screens.vault.hasUsageStatsPermission
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.layout.onGloballyPositioned

class MainActivity : FragmentActivity() {

    private var sharedUris by mutableStateOf<List<Uri>>(emptyList())
    private var isWatchdogTriggered by mutableStateOf(false)
    private var appLockTriggered by mutableStateOf(false)
    private var lockedPackage by mutableStateOf<String?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        val splashScreen = installSplashScreen()
        var keepSplashScreen = true
        splashScreen.setKeepOnScreenCondition { keepSplashScreen }
        super.onCreate(savedInstanceState)
        
        // Start background app lock engine if enabled
        if (hasUsageStatsPermission(this)) {
            val serviceIntent = android.content.Intent(this, UsageAppLockService::class.java)
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
                startForegroundService(serviceIntent)
            } else {
                startService(serviceIntent)
            }
        }
        enableEdgeToEdge()
        WindowCompat.setDecorFitsSystemWindows(window, false)
        
        handleIntent(intent)

        setContent {
            val themeSetting by StealthNotesApp.appPreferences.themeFlow.collectAsStateWithLifecycle(initialValue = null)
            val textSizeSetting by StealthNotesApp.appPreferences.textSizeFlow.collectAsStateWithLifecycle(initialValue = null)
            
            var isComposeReady by androidx.compose.runtime.remember { mutableStateOf(false) }
            
            // Frame-synchronized OS Splash Screen teardown.
            // We tell the OS to keep the splash screen until Compose is fully ready.
            keepSplashScreen = !isComposeReady

            if (themeSetting == null || textSizeSetting == null) {
                return@setContent
            }

            val isDark = when (themeSetting) {
                1 -> false
                2 -> true
                else -> isSystemInDarkTheme()
            }
            
            StealthNotesTheme(darkTheme = isDark, textSizeSetting = textSizeSetting!!) {
                val navController = rememberNavController()
                
                androidx.compose.runtime.LaunchedEffect(appLockTriggered, isWatchdogTriggered) {
                    if (appLockTriggered) {
                        navController.navigate(com.stealthnotes.ui.navigation.Screen.AppLockPinGate.createRoute(lockedPackage ?: "", isWatchdogTriggered))
                    } else if (isWatchdogTriggered) {
                        navController.navigate(com.stealthnotes.ui.navigation.Screen.SettingsPinGate.route)
                    }
                }

                val startDest = if (appLockTriggered) {
                    com.stealthnotes.ui.navigation.Screen.AppLockPinGate.createRoute(lockedPackage ?: "", isWatchdogTriggered)
                } else if (isWatchdogTriggered) {
                    com.stealthnotes.ui.navigation.Screen.SettingsPinGate.route 
                } else {
                    com.stealthnotes.ui.navigation.Screen.NotesHome.route
                }
                
                androidx.compose.foundation.layout.Box(
                    modifier = androidx.compose.ui.Modifier
                        .fillMaxSize()
                        .onGloballyPositioned { isComposeReady = true }
                ) {
                    StealthNotesNavGraph(
                        navController = navController, 
                        startDestination = startDest,
                        isWatchdog = isWatchdogTriggered
                    )
                }
                
                if (sharedUris.isNotEmpty()) {
                    ShareReceiverScreen(
                        sharedUris = sharedUris,
                        onComplete = {
                            sharedUris = emptyList()
                            // Close app if it was only opened for sharing
                            if (isTaskRoot) {
                                finishAndRemoveTask()
                            }
                        }
                    )
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        handleIntent(intent)
    }

    private fun handleIntent(intent: Intent?) {
        if (intent == null) return
        
        val uris = mutableListOf<Uri>()
        if (intent.action == Intent.ACTION_SEND) {
            intent.getParcelableExtra<Uri>(Intent.EXTRA_STREAM)?.let { uris.add(it) }
        } else if (intent.action == Intent.ACTION_SEND_MULTIPLE) {
            intent.getParcelableArrayListExtra<Uri>(Intent.EXTRA_STREAM)?.let { uris.addAll(it) }
        }
        
        if (intent.getBooleanExtra("watchdog_triggered", false)) {
            isWatchdogTriggered = true
        }

        if (intent.getBooleanExtra("app_lock_triggered", false)) {
            appLockTriggered = true
            lockedPackage = intent.getStringExtra("locked_package")
            isWatchdogTriggered = intent.getBooleanExtra("is_watchdog", false)
        }

        if (uris.isNotEmpty()) {
            sharedUris = uris
        }
    }
}

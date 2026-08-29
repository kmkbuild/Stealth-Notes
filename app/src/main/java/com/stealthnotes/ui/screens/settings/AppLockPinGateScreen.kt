package com.stealthnotes.ui.screens.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.fragment.app.FragmentActivity
import com.stealthnotes.util.BiometricUtils
import androidx.compose.ui.unit.dp
import com.stealthnotes.StealthNotesApp
import com.stealthnotes.service.UsageAppLockService
import com.stealthnotes.ui.components.PinInput


import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppLockPinGateScreen(
    packageName: String,
    isWatchdog: Boolean,
    @Suppress("UNUSED_PARAMETER") onBack: () -> Unit,
    onForgotPin: () -> Unit
) {
    val scope = rememberCoroutineScope()
    var pinInput by remember { mutableStateOf("") }
    var pinError by remember { mutableStateOf<String?>(null) }
    val context = LocalContext.current
    val isBiometricEnabled by StealthNotesApp.securityPreferences.isBiometricEnabledFlow.collectAsStateWithLifecycle(initialValue = false)
    var hasPromptedBiometric by remember { mutableStateOf(false) }

    LaunchedEffect(isBiometricEnabled) {
        if (isBiometricEnabled && !hasPromptedBiometric && BiometricUtils.isBiometricReady(context)) {
            hasPromptedBiometric = true
            val activity = context as? FragmentActivity
            if (activity != null) {
                BiometricUtils.showBiometricPrompt(
                    activity = activity,
                    onSuccess = {
                        scope.launch {
                            if (isWatchdog) {
                                UsageAppLockService.isWatchdogUnlocked = true
                                UsageAppLockService.watchdogUnlockTime = System.currentTimeMillis()
                            } else {
                                UsageAppLockService.unlockAppTemporarily(packageName)
                            }
                            activity.finishAndRemoveTask()
                        }
                    },
                    onError = { _, _ ->
                        // Fall back to PIN
                    }
                )
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("") },
                navigationIcon = {
                    IconButton(onClick = {
                        val intent = android.content.Intent(android.content.Intent.ACTION_MAIN)
                        intent.addCategory(android.content.Intent.CATEGORY_HOME)
                        intent.flags = android.content.Intent.FLAG_ACTIVITY_NEW_TASK
                        context.startActivity(intent)
                        (context as? android.app.Activity)?.finishAndRemoveTask()
                    }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(top = 40.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(80.dp)
                    .background(MaterialTheme.colorScheme.surfaceVariant, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Outlined.Lock,
                    contentDescription = null,
                    modifier = Modifier.size(40.dp),
                    tint = MaterialTheme.colorScheme.onSurface
                )
            }

            Spacer(modifier = Modifier.height(32.dp))

            Text(
                text = if (isWatchdog) "Action Locked" else "App Locked",
                style = MaterialTheme.typography.displayMedium,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "Enter your vault PIN to unlock.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 32.dp)
            )

            Spacer(modifier = Modifier.height(48.dp))

            PinInput(
                pinLength = 4,
                pin = pinInput,
                onPinChange = { newPin ->
                    pinInput = newPin
                    pinError = null
                    if (newPin.length == 4) {
                        scope.launch {
                            val correct = StealthNotesApp.securityPreferences.verifyPassword(newPin)
                            if (correct) {
                                if (isWatchdog) {
                                    UsageAppLockService.isWatchdogUnlocked = true
                                    UsageAppLockService.watchdogUnlockTime = System.currentTimeMillis()
                                } else {
                                    UsageAppLockService.unlockAppTemporarily(packageName)
                                }
                                (context as? android.app.Activity)?.finishAndRemoveTask()
                            } else {
                                pinError = "Wrong password. Try again."
                                kotlinx.coroutines.delay(400)
                                pinInput = ""
                            }
                        }
                    }
                },
                error = pinError
            )

            Spacer(modifier = Modifier.height(24.dp))

            TextButton(
                onClick = onForgotPin
            ) {
                Text("Forgot PIN?", style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}

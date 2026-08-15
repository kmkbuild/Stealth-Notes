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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.stealthnotes.StealthNotesApp
import com.stealthnotes.ui.components.PinInput


import kotlinx.coroutines.launch

/**
 * SettingsPinGateScreen
 *
 * Guards the Settings screen:
 * - If the vault has NOT been set up yet, it immediately calls [onUnlocked] (skip gate).
 * - If vault IS set up, it shows a PIN entry screen. Only on correct PIN does it call [onUnlocked].
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsPinGateScreen(
    onUnlocked: () -> Unit,
    onBack: () -> Unit,
    onForgotPin: () -> Unit
) {
    val scope = rememberCoroutineScope()
    var pinInput by remember { mutableStateOf("") }
    var pinError by remember { mutableStateOf<String?>(null) }
    var vaultIsSetup by remember { mutableStateOf<Boolean?>(null) } // null = loading

    // Check vault setup status once
    LaunchedEffect(Unit) {
        val isSetup = StealthNotesApp.securityPreferences.isVaultSetup()
        if (!isSetup) {
            // No vault set up → go straight to Settings
            onUnlocked()
        } else {
            vaultIsSetup = true
        }
    }

    // Still checking or skipping — show nothing
    if (vaultIsSetup == null) return

    // Vault is set up → show PIN prompt
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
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
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(48.dp))

            Box(
                modifier = Modifier
                    .size(80.dp)
                    .background(MaterialTheme.colorScheme.surfaceVariant, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Outlined.Lock,
                    contentDescription = null,
                    modifier = Modifier.size(40.dp),
                    tint = MaterialTheme.colorScheme.onSurface
                )
            }

            Spacer(modifier = Modifier.height(32.dp))

            Text(
                text = "Enter Password",
                style = MaterialTheme.typography.displayMedium,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "Enter your vault PIN to access Settings.",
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
                                onUnlocked()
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

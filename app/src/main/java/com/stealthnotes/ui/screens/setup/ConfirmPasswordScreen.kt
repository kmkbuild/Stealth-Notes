package com.stealthnotes.ui.screens.setup

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.stealthnotes.ui.components.PinInput


import com.stealthnotes.ui.theme.SuccessGreen
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith

/**
 * ConfirmPasswordScreen
 *
 * Receives the PIN that was chosen on the previous screen as [pinToConfirm].
 * It does NOT share a ViewModel with PasswordSetupScreen — so all pin comparison
 * is done locally in this composable against the passed argument. Once the user
 * taps Confirm and the pins match we invoke [onConfirmed] with the verified pin
 * so the caller (NavGraph) can forward it to the recovery screen.
 */
@Composable
fun ConfirmPasswordScreen(
    pinToConfirm: String,
    @Suppress("UNUSED_PARAMETER") isChangeMode: Boolean = false,
    onConfirmed: (String) -> Unit
) {
    var enteredPin by remember { mutableStateOf("") }
    var pinError by remember { mutableStateOf<String?>(null) }
    var showSuccess by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .navigationBarsPadding()
            .imePadding()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(48.dp))

        Box(
            modifier = Modifier
                .size(80.dp)
                .background(if (showSuccess) SuccessGreen.copy(alpha = 0.1f) else MaterialTheme.colorScheme.surfaceVariant, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            AnimatedContent(
                targetState = showSuccess,
                transitionSpec = {
                    fadeIn(animationSpec = tween(300)) togetherWith fadeOut(animationSpec = tween(300))
                },
                label = "success_icon"
            ) { success ->
                if (success) {
                    Icon(
                        Icons.Default.CheckCircle,
                        contentDescription = "Success",
                        modifier = Modifier.size(40.dp),
                        tint = SuccessGreen
                    )
                } else {
                    Icon(
                        Icons.Outlined.Lock,
                        contentDescription = null,
                        modifier = Modifier.size(40.dp),
                        tint = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        Text(
            text = "Confirm Privacy PIN",
            style = MaterialTheme.typography.displayMedium,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Re-enter your code to confirm.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 32.dp)
        )

        Spacer(modifier = Modifier.height(48.dp))

        PinInput(
            pinLength = 4,
            pin = enteredPin,
            onPinChange = { newPin ->
                enteredPin = newPin
                // Only show error once the user has finished typing all digits
                pinError = if (newPin.length == 4 && newPin != pinToConfirm) {
                    "Codes don't match. Try again."
                } else {
                    null
                }
            },
            showToggle = true,
            error = pinError
        )

        Spacer(modifier = Modifier.weight(1f))

        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            Box(modifier = Modifier.size(10.dp).background(MaterialTheme.colorScheme.surfaceVariant, CircleShape))
            Box(modifier = Modifier.size(10.dp).background(MaterialTheme.colorScheme.primary, CircleShape))
            Box(modifier = Modifier.size(10.dp).background(MaterialTheme.colorScheme.surfaceVariant, CircleShape))
            Box(modifier = Modifier.size(10.dp).background(MaterialTheme.colorScheme.surfaceVariant, CircleShape))
        }

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = {
                if (enteredPin == pinToConfirm) {
                    showSuccess = true
                    scope.launch {
                        delay(600) // let the success animation play
                        onConfirmed(enteredPin)
                    }
                } else {
                    pinError = "Codes don't match. Try again."
                }
            },
            enabled = enteredPin.length >= 4 && pinError == null && !showSuccess,
            modifier = Modifier.fillMaxWidth().height(56.dp),
            shape = RoundedCornerShape(28.dp)
        ) {
            Text("Confirm", style = MaterialTheme.typography.labelLarge)
        }
    }
}

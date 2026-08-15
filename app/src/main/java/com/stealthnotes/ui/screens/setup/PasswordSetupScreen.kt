package com.stealthnotes.ui.screens.setup

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.stealthnotes.ui.components.PinInput



/**
 * PasswordSetupScreen – Step 1 of setup.
 * Manages its own local pin state; no ViewModel needed here.
 * Passes the chosen PIN to [onContinue] for the next screen.
 */
@Composable
fun PasswordSetupScreen(
    onContinue: (String) -> Unit
) {
    var pin by remember { mutableStateOf("") }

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
            text = "Create Privacy PIN",
            style = MaterialTheme.typography.displayMedium,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Enter a code to access hidden features. This will look like a regular note entry.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 32.dp)
        )

        Spacer(modifier = Modifier.height(48.dp))

        PinInput(
            pinLength = 4,
            pin = pin,
            onPinChange = { pin = it },
            showToggle = true,
            error = null
        )
        
        Spacer(modifier = Modifier.height(16.dp))
        
        if (pin.isNotEmpty()) {
            val isWeak = pin == "0000" || pin == "1111" || pin == "1234" || pin == "2222" || pin == "3333"
            Text(
                text = if (isWeak) "Weak PIN - easy to guess" else if (pin.length == 4) "Strong PIN" else "Enter 4 digits",
                style = MaterialTheme.typography.labelMedium,
                color = if (isWeak) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
            )
        }

        Spacer(modifier = Modifier.weight(1f))

        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            Box(modifier = Modifier.size(10.dp).background(MaterialTheme.colorScheme.primary, CircleShape))
            Box(modifier = Modifier.size(10.dp).background(MaterialTheme.colorScheme.surfaceVariant, CircleShape))
            Box(modifier = Modifier.size(10.dp).background(MaterialTheme.colorScheme.surfaceVariant, CircleShape))
            Box(modifier = Modifier.size(10.dp).background(MaterialTheme.colorScheme.surfaceVariant, CircleShape))
        }

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = { onContinue(pin) },
            enabled = pin.length >= 4,
            modifier = Modifier.fillMaxWidth().height(56.dp),
            shape = RoundedCornerShape(28.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            )
        ) {
            Text("Continue", style = MaterialTheme.typography.labelLarge)
        }
    }
}

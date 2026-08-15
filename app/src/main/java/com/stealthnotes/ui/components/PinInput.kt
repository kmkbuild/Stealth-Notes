package com.stealthnotes.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.stealthnotes.ui.theme.CardBorder
import com.stealthnotes.ui.theme.DangerRed
import com.stealthnotes.ui.theme.Primary

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton

@Composable
fun PinInput(
    pinLength: Int = 4,
    pin: String,
    onPinChange: (String) -> Unit,
    error: String? = null,
    showToggle: Boolean = false,
    modifier: Modifier = Modifier
) {
    val focusRequester = remember { FocusRequester() }
    var isPinVisible by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        focusRequester.requestFocus()
    }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(contentAlignment = Alignment.Center) {
                val focusManager = LocalFocusManager.current
                BasicTextField(
                    value = pin,
                    onValueChange = {
                        if (it.length <= pinLength && it.all { char -> char.isDigit() }) {
                            onPinChange(it)
                        }
                    },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword, imeAction = ImeAction.Done),
                    keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() }),
                    modifier = Modifier
                        .focusRequester(focusRequester)
                        .alpha(0f)
                        .fillMaxWidth(if (showToggle) 0.7f else 1f),
                    cursorBrush = SolidColor(Color.Transparent)
                )

                Row(
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    repeat(pinLength) { index ->
                        val isFilled = index < pin.length
                        val scale by animateFloatAsState(targetValue = if (isFilled) 1.2f else 1f)

                        if (isPinVisible && isFilled) {
                            Text(
                                text = pin[index].toString(),
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.size(24.dp).wrapContentHeight(Alignment.CenterVertically)
                            )
                        } else {
                            Surface(
                                shape = CircleShape,
                                color = if (isFilled) Primary else Color.Transparent,
                                border = if (isFilled) null else BorderStroke(1.dp, CardBorder),
                                modifier = Modifier
                                    .size(20.dp)
                                    .scale(scale)
                            ) {}
                        }
                    }
                }
            }
            
            if (showToggle) {
                Spacer(modifier = Modifier.width(16.dp))
                IconButton(onClick = { isPinVisible = !isPinVisible }) {
                    Icon(
                        imageVector = if (isPinVisible) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                        contentDescription = if (isPinVisible) "Hide PIN" else "Show PIN",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        if (error != null) {
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = error,
                color = DangerRed,
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}



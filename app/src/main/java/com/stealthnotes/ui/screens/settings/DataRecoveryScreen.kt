package com.stealthnotes.ui.screens.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.LockClock
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.stealthnotes.ui.screens.setup.RECOVERY_QUESTIONS
import com.stealthnotes.util.PasswordUtils

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DataRecoveryScreen(
    viewModel: DataRecoveryViewModel = viewModel(factory = DataRecoveryViewModelFactory()),
    onBack: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    var verifyPinInput by remember { mutableStateOf("") }
    var verifyQuestionInput by remember { mutableStateOf("") }
    
    var newPinInput by remember { mutableStateOf("") }
    var confirmPinInput by remember { mutableStateOf("") }
    var pinError by remember { mutableStateOf<String?>(null) }
    var showPin by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Data Recovery", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold) },
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back") }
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
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp)
        ) {
            Spacer(modifier = Modifier.height(24.dp))
            
            if (uiState.isSuccess) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(top = 40.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(Icons.Outlined.CheckCircle, contentDescription = null, tint = Color(0xFF16A34A), modifier = Modifier.size(64.dp))
                    Spacer(modifier = Modifier.height(24.dp))
                    Text("Recovery Successful", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.SemiBold)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Your Vault PIN has been reset.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(modifier = Modifier.height(32.dp))
                    Button(onClick = onBack, modifier = Modifier.fillMaxWidth()) {
                        Text("Done")
                    }
                }
                return@Scaffold
            }

            if (uiState.isLockedOut) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(top = 40.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(Icons.Outlined.LockClock, contentDescription = null, tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(64.dp))
                    Spacer(modifier = Modifier.height(24.dp))
                    Text("Too many failed attempts.", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Please try again in ${uiState.lockoutRemainingMins} minutes.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                return@Scaffold
            }

            if (!uiState.hasRecoveryPin && !uiState.hasRecoveryQuestions) {
                Text("No recovery method is configured for this device.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                return@Scaffold
            }

            if (!uiState.isVerified) {
                Text(
                    "Verify Identity", 
                    style = MaterialTheme.typography.headlineMedium, 
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.height(8.dp))
                
                if (uiState.hasRecoveryPin && uiState.hasRecoveryQuestions) {
                    TabRow(
                        selectedTabIndex = uiState.activeMethod,
                        containerColor = Color.Transparent,
                        contentColor = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Tab(
                            selected = uiState.activeMethod == 0,
                            onClick = { viewModel.setActiveMethod(0) },
                            text = { Text("Recovery PIN") }
                        )
                        Tab(
                            selected = uiState.activeMethod == 1,
                            onClick = { viewModel.setActiveMethod(1) },
                            text = { Text("Security Questions") }
                        )
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                }

                if (uiState.activeMethod == 0) {
                    // Recovery PIN UI
                    Text(
                        "Enter your Recovery PIN.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(24.dp))
                    OutlinedTextField(
                        value = verifyPinInput,
                        onValueChange = { 
                            verifyPinInput = it.filter { char -> char.isDigit() }
                            viewModel.clearError() 
                        },
                        label = { Text("Recovery PIN") },
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                        isError = uiState.error != null,
                        supportingText = uiState.error?.let { { Text(it) } },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                } else {
                    // Recovery Questions UI
                    Text(
                        "Answer your configured security questions.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(24.dp))
                    
                    if (uiState.error != null) {
                        Text(uiState.error!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                        Spacer(modifier = Modifier.height(8.dp))
                    }

                    uiState.questionIndices.firstOrNull()?.let { questionId ->
                        if (questionId in RECOVERY_QUESTIONS.indices) {
                            Text(
                                text = RECOVERY_QUESTIONS[questionId],
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(bottom = 8.dp)
                            )
                            OutlinedTextField(
                                value = verifyQuestionInput,
                                onValueChange = { 
                                    verifyQuestionInput = it
                                    viewModel.clearError()
                                },
                                label = { Text("Answer") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp)
                            )
                        }
                    }
                }
                
                Spacer(modifier = Modifier.height(24.dp))
                
                Button(
                    onClick = { 
                        if (uiState.activeMethod == 0) {
                            viewModel.verifyIdentity(verifyPinInput)
                        } else {
                            viewModel.verifyIdentity(verifyQuestionInput.trim().lowercase())
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = if (uiState.activeMethod == 0) verifyPinInput.isNotBlank() else verifyQuestionInput.isNotBlank()
                ) {
                    Text("Verify")
                }
            } else {
                // RESET PIN FLOW
                Text(
                    "Create New Vault PIN", 
                    style = MaterialTheme.typography.headlineMedium, 
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    "Enter a new 4-6 digit PIN for your vault.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(32.dp))

                OutlinedTextField(
                    value = newPinInput,
                    onValueChange = { newPinInput = it.filter { char -> char.isDigit() }; pinError = null },
                    label = { Text("New Vault PIN") },
                    visualTransformation = if (showPin) VisualTransformation.None else PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    trailingIcon = {
                        IconButton(onClick = { showPin = !showPin }) {
                            Icon(
                                imageVector = if (showPin) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                                contentDescription = if (showPin) "Hide PIN" else "Show PIN"
                            )
                        }
                    },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(16.dp))
                OutlinedTextField(
                    value = confirmPinInput,
                    onValueChange = { confirmPinInput = it.filter { char -> char.isDigit() }; pinError = null },
                    label = { Text("Confirm New PIN") },
                    visualTransformation = if (showPin) VisualTransformation.None else PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    isError = pinError != null,
                    supportingText = pinError?.let { { Text(it) } },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                
                Spacer(modifier = Modifier.height(24.dp))
                
                Button(
                    onClick = { 
                        if (!PasswordUtils.isValidPin(newPinInput)) {
                            pinError = "PIN must be 4-6 digits"
                        } else if (newPinInput != confirmPinInput) {
                            pinError = "PINs do not match"
                        } else {
                            viewModel.updateVaultPassword(newPinInput)
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = newPinInput.isNotBlank() && confirmPinInput.isNotBlank()
                ) {
                    Text("Save New PIN")
                }
            }
        }
    }
}

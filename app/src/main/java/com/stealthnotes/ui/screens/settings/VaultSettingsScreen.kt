package com.stealthnotes.ui.screens.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForwardIos
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.launch
import com.stealthnotes.util.PasswordUtils
import com.stealthnotes.util.BiometricUtils
import androidx.compose.ui.platform.LocalContext
import android.widget.Toast

private val DangerRed = Color(0xFFDC2626) // Using standard error red for danger

// ── Sub-page definitions ───────────────────────────────────────────────────

@Composable
fun VaultSettingsScreen(
    viewModel: SettingsViewModel = viewModel(factory = SettingsViewModelFactory()),
    onBack: () -> Unit,
    onChangePassword: () -> Unit,
    onSetPassword: () -> Unit,
    onEditRecovery: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val scope = rememberCoroutineScope()
    val context = LocalContext.current

    var showAutoLockDialog by remember { mutableStateOf(false) }

    // Deletion Flow State
    var showDeleteWarning by remember { mutableStateOf(false) }
    var showDeletePinConfirm by remember { mutableStateOf(false) }
    var showDeleteFinalConfirm by remember { mutableStateOf(false) }
    var deletePinInput by remember { mutableStateOf("") }
    var deleteFinalInput by remember { mutableStateOf("") }
    var deleteError by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
    ) {
        // ── Top Bar ──────────────────────────────────────────────────────
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 4.dp, end = 20.dp, top = 14.dp, bottom = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.size(22.dp)
                )
            }
        }

        Divider(color = MaterialTheme.colorScheme.outlineVariant, thickness = 0.5.dp)

        // ── Scrollable content ───────────────────────────────────────────
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
        ) {
            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "Vault Settings",
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Manage your vault security and privacy settings",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            // ══════════════════════════════════════════════════════
            // SECTION 1 — SECURITY
            // ══════════════════════════════════════════════════════
            SectionHeader("Security", "Vault access and recovery")

            // Status Overview Card
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Security Status", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                    Spacer(modifier = Modifier.height(12.dp))
                    
                    StatusRow("Vault PIN", if (uiState.isVaultSetup) "Active" else "Not Set", true)
                    StatusRow("Recovery Method", if (uiState.hasRecoveryData) "Configured" else "Missing", uiState.hasRecoveryData)
                    StatusRow("Auto Lock", PasswordUtils.getAutoLockLabel(uiState.autoLockTimeout), true)
                }
            }

            SettingsCard {
                SettingsRowArrow(
                    icon = Icons.Outlined.Password,
                    title = if (uiState.isVaultSetup) "Change Password" else "Set Password",
                    subtitle = if (uiState.isVaultSetup) "Update your vault PIN" else "Create your vault PIN",
                    onClick = {
                        if (uiState.isVaultSetup) {
                            onChangePassword()
                        } else {
                            onSetPassword()
                        }
                    }
                )
                SettingsDivider()
                SettingsRowArrow(
                    icon = Icons.Outlined.HealthAndSafety,
                    title = "Recovery Methods",
                    subtitle = "Manage offline PIN recovery",
                    onClick = {
                        if (uiState.isVaultSetup) {
                            onEditRecovery()
                        } else {
                            Toast.makeText(context, "Set up a Vault PIN before configuring recovery options.", Toast.LENGTH_SHORT).show()
                        }
                    }
                )
                SettingsDivider()
                SettingsRowValue(
                    icon = Icons.Outlined.LockClock,
                    title = "Auto-Lock Vault",
                    subtitle = "When to lock after inactivity",
                    value = PasswordUtils.getAutoLockLabel(uiState.autoLockTimeout),
                    onClick = { showAutoLockDialog = true }
                )
            }

            // ══════════════════════════════════════════════════════
            // SECTION 2 — APP LOCK AUTHENTICATION
            // ══════════════════════════════════════════════════════
            SectionHeader("Protected Apps Authentication", "For locked applications outside the vault")

            SettingsCard {
                SettingsRowToggle(
                    icon = Icons.Outlined.Fingerprint,
                    title = "Fingerprint Unlock",
                    subtitle = "Use biometric to unlock protected apps",
                    checked = uiState.isBiometricEnabled,
                    onCheckedChange = { enable ->
                        if (enable) {
                            if (BiometricUtils.isBiometricReady(context)) {
                                viewModel.setBiometricEnabled(true)
                                Toast.makeText(context, "Fingerprint Unlock Enabled", Toast.LENGTH_SHORT).show()
                            } else {
                                Toast.makeText(context, "Please enroll fingerprint in device settings first", Toast.LENGTH_LONG).show()
                            }
                        } else {
                            viewModel.setBiometricEnabled(false)
                        }
                    }
                )
            }

            // ══════════════════════════════════════════════════════
            // SECTION 4 — DANGER ZONE
            // ══════════════════════════════════════════════════════
            SectionHeader("Danger Zone", "Irreversible actions", DangerRed)

            SettingsCard {
                SettingsRowArrow(
                    icon = Icons.Outlined.DeleteForever,
                    title = "Delete Vault",
                    subtitle = "Permanently erase all hidden data",
                    iconTint = DangerRed,
                    titleColor = DangerRed,
                    onClick = { showDeleteWarning = true }
                )
            }

            Spacer(modifier = Modifier.height(48.dp))
        }
    }

    // ── Dialogs ────────────────────────────────────────────────────────
    
    if (showAutoLockDialog) {
        val options = listOf(0L, 30_000L, 60_000L, 300_000L, 600_000L, 1_800_000L)
        AlertDialog(
            onDismissRequest = { showAutoLockDialog = false },
            containerColor = MaterialTheme.colorScheme.surface,
            title = { Text("Auto-Lock Vault", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold) },
            text = {
                Column {
                    options.forEach { timeout ->
                        Row(
                            modifier = Modifier.fillMaxWidth().clickable {
                                viewModel.setAutoLockTimeout(timeout)
                                showAutoLockDialog = false
                            }.padding(vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = uiState.autoLockTimeout == timeout,
                                onClick = {
                                    viewModel.setAutoLockTimeout(timeout)
                                    showAutoLockDialog = false
                                },
                                colors = RadioButtonDefaults.colors(selectedColor = MaterialTheme.colorScheme.primary)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(PasswordUtils.getAutoLockLabel(timeout), style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { showAutoLockDialog = false }) { Text("Cancel", color = MaterialTheme.colorScheme.onSurfaceVariant) } }
        )
    }

    // ── Secure Deletion Flow ──────────────────────────────────────────
    if (showDeleteWarning) {
        AlertDialog(
            onDismissRequest = { showDeleteWarning = false },
            containerColor = MaterialTheme.colorScheme.surface,
            icon = { Icon(Icons.Outlined.Warning, contentDescription = null, tint = DangerRed) },
            title = { Text("Delete Vault?", style = MaterialTheme.typography.titleLarge) },
            text = { Text("Deleting the vault permanently removes all hidden content. This action cannot be undone.", color = MaterialTheme.colorScheme.onSurfaceVariant) },
            confirmButton = {
                Button(
                    onClick = { showDeleteWarning = false; showDeletePinConfirm = true },
                    colors = ButtonDefaults.buttonColors(containerColor = DangerRed)
                ) { Text("Proceed", color = Color.White) }
            },
            dismissButton = { TextButton(onClick = { showDeleteWarning = false }) { Text("Cancel") } }
        )
    }

    if (showDeletePinConfirm) {
        AlertDialog(
            onDismissRequest = { 
                showDeletePinConfirm = false
                deletePinInput = ""
                deleteError = null
            },
            containerColor = MaterialTheme.colorScheme.surface,
            title = { Text("Verify Identity", style = MaterialTheme.typography.titleLarge) },
            text = {
                Column {
                    Text("Enter your current Vault PIN to continue.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(modifier = Modifier.height(16.dp))
                    OutlinedTextField(
                        value = deletePinInput,
                        onValueChange = { deletePinInput = it; deleteError = null },
                        label = { Text("Vault PIN") },
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                        isError = deleteError != null,
                        supportingText = deleteError?.let { { Text(it) } },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        scope.launch {
                            if (viewModel.verifyPassword(deletePinInput)) {
                                showDeletePinConfirm = false
                                deletePinInput = ""
                                deleteError = null
                                showDeleteFinalConfirm = true
                            } else {
                                deleteError = "Wrong PIN."
                                kotlinx.coroutines.delay(400)
                                deletePinInput = ""
                            }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = DangerRed)
                ) { Text("Verify", color = Color.White) }
            },
            dismissButton = {
                TextButton(onClick = { 
                    showDeletePinConfirm = false
                    deletePinInput = ""
                    deleteError = null
                }) { Text("Cancel") }
            }
        )
    }

    if (showDeleteFinalConfirm) {
        AlertDialog(
            onDismissRequest = { 
                showDeleteFinalConfirm = false
                deleteFinalInput = ""
            },
            containerColor = MaterialTheme.colorScheme.surface,
            title = { Text("Final Confirmation", style = MaterialTheme.typography.titleLarge, color = DangerRed) },
            text = {
                Column {
                    Text("Type DELETE to confirm permanent erasure of the vault and all its contents.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(modifier = Modifier.height(16.dp))
                    OutlinedTextField(
                        value = deleteFinalInput,
                        onValueChange = { deleteFinalInput = it },
                        placeholder = { Text("DELETE") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (deleteFinalInput == "DELETE") {
                            viewModel.resetVault()
                            showDeleteFinalConfirm = false
                            deleteFinalInput = ""
                            onBack()
                        }
                    },
                    enabled = deleteFinalInput == "DELETE",
                    colors = ButtonDefaults.buttonColors(containerColor = DangerRed)
                ) { Text("Delete Everything", color = Color.White) }
            },
            dismissButton = {
                TextButton(onClick = { 
                    showDeleteFinalConfirm = false
                    deleteFinalInput = ""
                }) { Text("Cancel") }
            }
        )
    }
}

// ─────────────────────────────────────────────────────────────────────────────

// ─────────────────────────────────────────────────────────────────────────────
// REUSABLE COMPONENTS
// ─────────────────────────────────────────────────────────────────────────────

@Composable
private fun StatusRow(label: String, value: String, isOk: Boolean) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.labelLarge, color = if (isOk) Color(0xFF16A34A) else MaterialTheme.colorScheme.error)
    }
}

@Composable
private fun SectionHeader(title: String, subtitle: String, color: Color = MaterialTheme.colorScheme.primary) {
    Column(modifier = Modifier.padding(top = 28.dp, bottom = 10.dp)) {
        Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, color = color)
        Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun SettingsCard(content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(MaterialTheme.colorScheme.surface),
        content = content
    )
}

@Composable
private fun SettingsDivider() {
    Divider(modifier = Modifier.padding(start = 56.dp), color = MaterialTheme.colorScheme.outlineVariant, thickness = 0.5.dp)
}

@Composable
private fun SettingsRowArrow(
    icon: ImageVector,
    title: String,
    subtitle: String? = null,
    iconTint: Color = MaterialTheme.colorScheme.primary,
    titleColor: Color = MaterialTheme.colorScheme.onSurface,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick).padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(22.dp))
        Spacer(modifier = Modifier.width(16.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Medium, color = titleColor)
            if (subtitle != null) Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Icon(Icons.AutoMirrored.Filled.ArrowForwardIos, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f), modifier = Modifier.size(16.dp))
    }
}

@Composable
private fun SettingsRowValue(
    icon: ImageVector,
    title: String,
    subtitle: String,
    value: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick).padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(22.dp))
        Spacer(modifier = Modifier.width(16.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Medium, color = MaterialTheme.colorScheme.onSurface)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Spacer(modifier = Modifier.width(8.dp))
        Text(value, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.Medium)
        Spacer(modifier = Modifier.width(4.dp))
        Icon(Icons.AutoMirrored.Filled.ArrowForwardIos, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f), modifier = Modifier.size(16.dp))
    }
}

@Composable
private fun SettingsRowToggle(
    icon: ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth().clickable { onCheckedChange(!checked) }.padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(22.dp))
        Spacer(modifier = Modifier.width(16.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Medium, color = MaterialTheme.colorScheme.onSurface)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = MaterialTheme.colorScheme.primary)
        )
    }
}

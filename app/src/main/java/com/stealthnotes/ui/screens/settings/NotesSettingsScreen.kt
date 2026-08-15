package com.stealthnotes.ui.screens.settings

import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.Sort
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

// ─── Sub-page state ────────────────────────────────────────────────────────
private enum class SettingsSubPage { None, Privacy, Terms, Support }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotesSettingsScreen(
    viewModel: NotesSettingsViewModel = viewModel(factory = NotesSettingsViewModelFactory()),
    onBack: () -> Unit,
    onSecretTrigger: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val scope = rememberCoroutineScope()
    val context = LocalContext.current

    // ── Secret trigger (kept exactly as before) ──────────────────
    var tapCount by remember { mutableStateOf(0) }

    // ── Sub-page navigation (in-screen, no new routes) ────────────
    var subPage by remember { mutableStateOf(SettingsSubPage.None) }

    // ── Dialog visibility ─────────────────────────────────────────
    var showThemeDialog      by remember { mutableStateOf(false) }
    var showTextSizeDialog   by remember { mutableStateOf(false) }
    var showSortDialog       by remember { mutableStateOf(false) }
    var showPreviewLenDialog by remember { mutableStateOf(false) }

    // Back navigation: sub-page first, then the real back
    if (subPage != SettingsSubPage.None) {
        androidx.activity.compose.BackHandler { subPage = SettingsSubPage.None }
    }

    // ── Sub-pages ────────────────────────────────────────────────
    if (subPage != SettingsSubPage.None) {
        SubPageScaffold(
            title = when (subPage) {
                SettingsSubPage.Privacy   -> "Privacy Policy"
                SettingsSubPage.Terms     -> "Terms of Use"
                SettingsSubPage.Support   -> "Contact Support"
                else -> ""
            },
            onBack = { subPage = SettingsSubPage.None }
        ) {
            when (subPage) {
                SettingsSubPage.Privacy   -> PrivacyPolicyContent()
                SettingsSubPage.Terms     -> TermsContent()
                SettingsSubPage.Support   -> SupportContent()
                else -> {}
            }
        }
        return
    }

    // ── Main settings screen ─────────────────────────────────────
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
    ) {
        // Top bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 4.dp, end = 20.dp, top = 14.dp, bottom = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(
                    Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.size(22.dp)
                )
            }
        }

        Divider(color = MaterialTheme.colorScheme.outlineVariant, thickness = 0.5.dp)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
        ) {
            Spacer(modifier = Modifier.height(24.dp))

            // Page heading with secret trigger preserved
            Text(
                text = "Settings",
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.pointerInput(Unit) {
                    detectTapGestures(onTap = {
                        tapCount++
                        if (tapCount >= 3) {
                            tapCount = 0
                            onSecretTrigger()
                        } else {
                            scope.launch {
                                delay(500)
                                tapCount = 0
                            }
                        }
                    })
                }
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Customize your note-taking experience",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            // ══════════════════════════════════════════════════════
            // SECTION 1 — PREFERENCES
            // ══════════════════════════════════════════════════════
            SectionHeader(
                title = "Preferences",
                subtitle = "Theme, text size, and organization"
            )

            SettingsCard {
                // App Theme
                val themeLabel = when (uiState.theme) {
                    1 -> "Light"; 2 -> "Dark"; else -> "System Default"
                }
                SettingsRowValue(
                    icon = Icons.Outlined.Palette,
                    title = "App Theme",
                    value = themeLabel,
                    onClick = { showThemeDialog = true }
                )

                SettingsDivider()

                // Default Text Size
                val sizeLabel = when (uiState.textSize) {
                    0 -> "Small"; 2 -> "Large"; else -> "Medium"
                }
                SettingsRowValue(
                    icon = Icons.Outlined.FormatSize,
                    title = "Default Text Size",
                    value = sizeLabel,
                    onClick = { showTextSizeDialog = true }
                )

                SettingsDivider()

                // Sort Notes By
                val sortLabel = when (uiState.sortOrder) {
                    1 -> "Title"; 2 -> "Date Created"; else -> "Date Modified"
                }
                SettingsRowValue(
                    icon = Icons.AutoMirrored.Outlined.Sort,
                    title = "Sort Notes By",
                    value = sortLabel,
                    onClick = { showSortDialog = true }
                )
            }

            // ══════════════════════════════════════════════════════
            // SECTION 2 — APPEARANCE
            // ══════════════════════════════════════════════════════
            SectionHeader(
                title = "Appearance",
                subtitle = "Control how notes are displayed"
            )

            SettingsCard {
                // Note Preview Length
                val previewLabel = when (uiState.previewLength) {
                    0 -> "Short"; 2 -> "Full Preview"; else -> "Medium"
                }
                SettingsRowValue(
                    icon = Icons.Outlined.ViewAgenda,
                    title = "Note Preview Length",
                    value = previewLabel,
                    onClick = { showPreviewLenDialog = true }
                )

                SettingsDivider()

                // Show Creation Date
                SettingsRowToggle(
                    icon = Icons.Outlined.CalendarToday,
                    title = "Show Creation Date",
                    checked = uiState.showCreationDate,
                    onCheckedChange = { viewModel.setShowCreationDate(it) }
                )

                SettingsDivider()

                // Show Last Modified Date
                SettingsRowToggle(
                    icon = Icons.Outlined.EditCalendar,
                    title = "Show Last Modified",
                    checked = uiState.showModifiedDate,
                    onCheckedChange = { viewModel.setShowModifiedDate(it) }
                )
            }

            // ══════════════════════════════════════════════════════
            // SECTION 3 — PRIVACY & LEGAL
            // ══════════════════════════════════════════════════════
            SectionHeader(
                title = "Privacy & Legal",
                subtitle = "Transparency and information"
            )

            SettingsCard {
                SettingsRowNav(
                    icon = Icons.Outlined.PrivacyTip,
                    title = "Privacy Policy",
                    onClick = { subPage = SettingsSubPage.Privacy }
                )
                SettingsDivider()
                SettingsRowNav(
                    icon = Icons.Outlined.Description,
                    title = "Terms of Use",
                    onClick = { subPage = SettingsSubPage.Terms }
                )
            }

            // ══════════════════════════════════════════════════════
            // SECTION 4 — ABOUT
            // ══════════════════════════════════════════════════════
            SectionHeader(
                title = "About",
                subtitle = "Application information"
            )

            SettingsCard {
                SettingsRowValue(
                    icon = Icons.Outlined.Info,
                    title = "Version",
                    value = "1.0.0",
                    onClick = {}
                )
                SettingsDivider()
                SettingsRowNav(
                    icon = Icons.Outlined.SupportAgent,
                    title = "Contact Support",
                    onClick = { subPage = SettingsSubPage.Support }
                )
                SettingsDivider()
                SettingsRowNav(
                    icon = Icons.Outlined.Share,
                    title = "Share App",
                    onClick = {
                        val intent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_SUBJECT, "Check out Notes!")
                            putExtra(Intent.EXTRA_TEXT, "I've been using Notes — a clean, private note-taking app. Give it a try!")
                        }
                        context.startActivity(Intent.createChooser(intent, "Share Notes"))
                    }
                )
            }

            Spacer(modifier = Modifier.height(48.dp))
        }
    }

    // ── Dialogs ───────────────────────────────────────────────────
    if (showThemeDialog) {
        SimpleOptionDialog(
            title = "App Theme",
            options = listOf("System Default", "Light", "Dark"),
            selectedIndex = uiState.theme,
            onDismiss = { showThemeDialog = false }
        ) { viewModel.setTheme(it); showThemeDialog = false }
    }
    if (showTextSizeDialog) {
        SimpleOptionDialog(
            title = "Default Text Size",
            options = listOf("Small", "Medium", "Large"),
            selectedIndex = uiState.textSize,
            onDismiss = { showTextSizeDialog = false }
        ) { viewModel.setTextSize(it); showTextSizeDialog = false }
    }
    if (showSortDialog) {
        SimpleOptionDialog(
            title = "Sort Notes By",
            options = listOf("Date Created", "A–Z"),
            selectedIndex = uiState.sortOrder,
            onDismiss = { showSortDialog = false }
        ) { viewModel.setSortOrder(it); showSortDialog = false }
    }
    if (showPreviewLenDialog) {
        SimpleOptionDialog(
            title = "Note Preview Length",
            options = listOf("Short", "Medium", "Full Preview"),
            selectedIndex = uiState.previewLength,
            onDismiss = { showPreviewLenDialog = false }
        ) { viewModel.setPreviewLength(it); showPreviewLenDialog = false }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// REUSABLE COMPONENTS
// ─────────────────────────────────────────────────────────────────────────────

@Composable
private fun SectionHeader(title: String, subtitle: String) {
    Column(modifier = Modifier.padding(top = 28.dp, bottom = 10.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun SettingsCard(content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(MaterialTheme.colorScheme.surface),
        content = content
    )
}

@Composable
private fun SettingsDivider() {
    Divider(
        modifier = Modifier.padding(start = 56.dp),
        color = MaterialTheme.colorScheme.outlineVariant,
        thickness = 0.5.dp
    )
}

/** Row with a trailing value string and chevron */
@Composable
private fun SettingsRowValue(
    icon: ImageVector,
    title: String,
    value: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(22.dp))
        Spacer(modifier = Modifier.width(16.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Medium, color = MaterialTheme.colorScheme.onSurface)
        }
        Spacer(modifier = Modifier.width(8.dp))
        Text(value, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.Medium)
        Spacer(modifier = Modifier.width(4.dp))
        Icon(Icons.Outlined.ChevronRight, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f), modifier = Modifier.size(16.dp))
    }
}

/** Row with trailing navigation chevron only */
@Composable
private fun SettingsRowNav(
    icon: ImageVector,
    title: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(22.dp))
        Spacer(modifier = Modifier.width(16.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Medium, color = MaterialTheme.colorScheme.onSurface)
        }
        Icon(Icons.Outlined.ChevronRight, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f), modifier = Modifier.size(16.dp))
    }
}

/** Row with trailing Switch toggle */
@Composable
private fun SettingsRowToggle(
    icon: ImageVector,
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(22.dp))
        Spacer(modifier = Modifier.width(16.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Medium, color = MaterialTheme.colorScheme.onSurface)
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = MaterialTheme.colorScheme.primary
            )
        )
    }
}

/** Option picker dialog */
@Composable
private fun SimpleOptionDialog(
    title: String,
    options: List<String>,
    selectedIndex: Int,
    onDismiss: () -> Unit,
    onSelect: (Int) -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        title = {
            Text(title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)
        },
        text = {
            Column {
                options.forEachIndexed { index, label ->
                    Row(
                        modifier = Modifier.fillMaxWidth().clickable { onSelect(index) }.padding(vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = index == selectedIndex,
                            onClick = { onSelect(index) },
                            colors = RadioButtonDefaults.colors(selectedColor = MaterialTheme.colorScheme.primary)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Dismiss", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    )
}

// ─────────────────────────────────────────────────────────────────────────────
// SUB-PAGE SCAFFOLD
// ─────────────────────────────────────────────────────────────────────────────

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SubPageScaffold(
    title: String,
    onBack: () -> Unit,
    content: @Composable ColumnScope.() -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold) },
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
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp),
            content = content
        )
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// SUB-PAGE CONTENT
// ─────────────────────────────────────────────────────────────────────────────

@Composable
private fun PrivacyPolicyContent() {
    val textColor = MaterialTheme.colorScheme.onBackground
    val mutedColor = MaterialTheme.colorScheme.onSurfaceVariant

    LegalTitle("Privacy Policy")
    LegalBody("Last updated: January 2025", mutedColor)
    Spacer(modifier = Modifier.height(20.dp))

    LegalSection("Your Data Stays On Your Device")
    LegalBody("Notes stores all your notes locally on your device. Your note content is never transmitted to external servers, sold to third parties, or used for advertising purposes.", mutedColor)

    LegalSection("No Accounts Required")
    LegalBody("Notes does not require account creation. You are not asked for your name, email address, or any personal information.", mutedColor)

    LegalSection("Permissions")
    LegalBody("Notes only requests permissions required for features you explicitly use. No unnecessary permissions are requested. You remain in full control of what the app can access.", mutedColor)

    LegalSection("Data Control")
    LegalBody("You can delete any note at any time. Uninstalling the application removes all associated data from your device.", mutedColor)

    LegalSection("Analytics")
    LegalBody("Notes does not use third-party analytics, crash reporting services, or any tracking tools that would share data externally.", mutedColor)

    LegalSection("Contact")
    LegalBody("If you have questions about this privacy policy, please use the Contact Support option in Settings.", mutedColor)
    Spacer(modifier = Modifier.height(32.dp))
}

@Composable
private fun TermsContent() {
    val mutedColor = MaterialTheme.colorScheme.onSurfaceVariant

    LegalTitle("Terms of Use")
    LegalBody("By using Notes, you agree to these terms.", mutedColor)
    Spacer(modifier = Modifier.height(20.dp))

    LegalSection("License")
    LegalBody("Notes grants you a limited, non-exclusive, non-transferable license to use the application for personal, non-commercial purposes.", mutedColor)

    LegalSection("User Responsibilities")
    LegalBody("You are responsible for all content you create within the application. Do not use Notes to store content that is illegal, harmful, or violates applicable laws.", mutedColor)

    LegalSection("No Warranty")
    LegalBody("Notes is provided \"as is\" without warranty of any kind. We do not warrant that the application will be error-free or uninterrupted.", mutedColor)

    LegalSection("Limitation of Liability")
    LegalBody("To the extent permitted by law, the developers of Notes shall not be liable for any indirect, incidental, or consequential damages arising from your use of the application.", mutedColor)

    LegalSection("Changes to Terms")
    LegalBody("We reserve the right to update these terms at any time. Continued use of the application after changes constitutes acceptance of the updated terms.", mutedColor)
    Spacer(modifier = Modifier.height(32.dp))
}



@Composable
private fun SupportContent() {
    val mutedColor = MaterialTheme.colorScheme.onSurfaceVariant

    LegalTitle("Contact Support")
    Spacer(modifier = Modifier.height(12.dp))
    LegalBody("We're here to help. If you're experiencing issues or have feedback, we'd love to hear from you.", mutedColor)
    Spacer(modifier = Modifier.height(24.dp))

    LegalSection("Common Questions")
    LegalBody("• How do I organize my notes?\nUse tags when creating or editing a note to group related content.", mutedColor)
    Spacer(modifier = Modifier.height(8.dp))
    LegalBody("• Can I recover deleted notes?\nDeleted notes are permanently removed. There is no recycle bin.", mutedColor)
    Spacer(modifier = Modifier.height(8.dp))
    LegalBody("• Where are my notes stored?\nAll notes are stored locally on your device only.", mutedColor)

    Spacer(modifier = Modifier.height(24.dp))
    LegalSection("Reach Us")
    LegalBody("For other questions or feedback, email us at support@notesapp.example\n\nWe aim to respond within 2 business days.", mutedColor)
    Spacer(modifier = Modifier.height(32.dp))
}

// ── Sub-page helpers ──────────────────────────────────────────────
@Composable
private fun LegalTitle(text: String) {
    Text(text, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
    Spacer(modifier = Modifier.height(4.dp))
}

@Composable
private fun LegalSection(text: String) {
    Spacer(modifier = Modifier.height(16.dp))
    Text(text, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onBackground)
    Spacer(modifier = Modifier.height(4.dp))
}

@Composable
private fun LegalBody(text: String, color: Color) {
    Text(text, style = MaterialTheme.typography.bodyMedium, color = color, lineHeight = 22.sp)
}



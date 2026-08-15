package com.stealthnotes.ui.screens.vault

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.activity.compose.BackHandler
import com.stealthnotes.ui.components.NoteCard
import coil.compose.AsyncImage

enum class VaultView {
    Dashboard,
    HiddenApps,
    LockedNotes
}

@OptIn(ExperimentalMaterial3Api::class, androidx.compose.foundation.ExperimentalFoundationApi::class)
@Composable
fun VaultScreen(
    viewModel: VaultViewModel = viewModel(factory = VaultViewModelFactory()),
    onBack: () -> Unit,
    onAddApps: () -> Unit,
    onSettings: () -> Unit,
    onEditNote: (Long) -> Unit,
    onGalleryClick: () -> Unit,
    onDocumentsClick: () -> Unit,
    onImportNotesClick: () -> Unit,
    onCreateNewNoteClick: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    var currentView by remember { mutableStateOf(VaultView.Dashboard) }
    var showAddNoteSheet by remember { mutableStateOf(false) }

    // Selection mode state for locked notes
    var selectionMode by remember { mutableStateOf(false) }
    var selectedNoteIds by remember { mutableStateOf(setOf<Long>()) }
    var showConfirmDialog by remember { mutableStateOf<String?>(null) } // "delete" or "unhide"

    DisposableEffect(Unit) {
        onDispose {
            // Cleanup
        }
    }

    BackHandler(enabled = currentView != VaultView.Dashboard || selectionMode) {
        when {
            selectionMode -> { selectionMode = false; selectedNoteIds = emptySet() }
            else -> currentView = VaultView.Dashboard
        }
    }


    val vaultBackground = MaterialTheme.colorScheme.background
    val cardBackground = MaterialTheme.colorScheme.surface
    val iconBackground = MaterialTheme.colorScheme.surfaceVariant
    val textPrimary = MaterialTheme.colorScheme.onBackground
    val textSecondary = MaterialTheme.colorScheme.onSurfaceVariant

    Scaffold(
        topBar = {
            TopAppBar(
                title = { 
                    when {
                        selectionMode -> Text("${selectedNoteIds.size} selected", style = MaterialTheme.typography.titleMedium, color = textPrimary)
                        currentView == VaultView.Dashboard -> Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center,
                            modifier = Modifier.fillMaxWidth().padding(end = 48.dp)
                        ) {
                            Icon(Icons.Outlined.Lock, contentDescription = null, modifier = Modifier.size(14.dp), tint = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("HIDDEN VAULT", style = MaterialTheme.typography.labelSmall, letterSpacing = 1.sp, fontWeight = FontWeight.Bold, color = textPrimary)
                        }
                        else -> Text(if (currentView == VaultView.HiddenApps) "Hidden Apps" else "Locked Notes")
                    }
                },
                navigationIcon = {
                    IconButton(onClick = {
                        when {
                            selectionMode -> { selectionMode = false; selectedNoteIds = emptySet() }
                            currentView == VaultView.Dashboard -> onBack()
                            else -> currentView = VaultView.Dashboard
                        }
                    }) {
                        Icon(
                            if (selectionMode || currentView != VaultView.Dashboard) Icons.AutoMirrored.Filled.ArrowBack else Icons.Default.Close,
                            contentDescription = "Back", tint = textPrimary
                        )
                    }
                },
                actions = {
                    when {
                        selectionMode -> {
                            // Unhide action
                            IconButton(onClick = { showConfirmDialog = "unhide" }) {
                                Icon(Icons.Outlined.Unarchive, contentDescription = "Unhide", tint = textPrimary)
                            }
                            // Delete action
                            IconButton(onClick = { showConfirmDialog = "delete" }) {
                                Icon(Icons.Default.Delete, contentDescription = "Delete", tint = MaterialTheme.colorScheme.error)
                            }
                        }
                        currentView == VaultView.HiddenApps -> {
                            IconButton(onClick = onAddApps) {
                                Icon(Icons.Default.Add, contentDescription = "Add App")
                            }
                        }
                        currentView == VaultView.LockedNotes -> {
                            IconButton(onClick = { showAddNoteSheet = true }) {
                                Icon(Icons.Default.Add, contentDescription = "Add Note")
                            }
                        }
                        currentView == VaultView.Dashboard -> {
                            IconButton(onClick = onSettings) {
                                Icon(Icons.Default.Settings, contentDescription = "Settings", tint = textPrimary)
                            }
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = vaultBackground)
            )
        },
        containerColor = vaultBackground
    ) { padding ->
        
        if (currentView == VaultView.Dashboard) {
            // ── Premium Dashboard ─────────────────────────────────
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .verticalScroll(rememberScrollState())
            ) {
                // ── Header ──────────────────────────────────────────
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            brush = Brush.verticalGradient(
                                colors = listOf(
                                    MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                                    MaterialTheme.colorScheme.background
                                )
                            )
                        )
                        .padding(horizontal = 24.dp, vertical = 28.dp)
                ) {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(42.dp)
                                    .background(
                                        MaterialTheme.colorScheme.primary.copy(alpha = 0.15f),
                                        RoundedCornerShape(12.dp)
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    Icons.Outlined.Shield,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    "Private Vault",
                                    style = MaterialTheme.typography.headlineSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = textPrimary
                                )
                                Text(
                                    "Your data. Your rules. Always encrypted.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = textSecondary
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(20.dp))

                        // ── Stats strip ──────────────────────────────
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(MaterialTheme.colorScheme.surface)
                                .padding(vertical = 14.dp),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            VaultStatChip(
                                value = uiState.lockedNotes.size.toString(),
                                label = "Notes",
                                icon = Icons.Outlined.StickyNote2,
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Box(
                                modifier = Modifier
                                    .height(36.dp)
                                    .width(1.dp)
                                    .background(MaterialTheme.colorScheme.outlineVariant)
                            )
                            VaultStatChip(
                                value = uiState.allMedia.size.toString(),
                                label = "Media",
                                icon = Icons.Outlined.Image,
                                tint = MaterialTheme.colorScheme.tertiary
                            )
                            Box(
                                modifier = Modifier
                                    .height(36.dp)
                                    .width(1.dp)
                                    .background(MaterialTheme.colorScheme.outlineVariant)
                            )
                            VaultStatChip(
                                value = uiState.allDocuments.size.toString(),
                                label = "Docs",
                                icon = Icons.Outlined.Description,
                                tint = Color(0xFFE67E22)
                            )
                            Box(
                                modifier = Modifier
                                    .height(36.dp)
                                    .width(1.dp)
                                    .background(MaterialTheme.colorScheme.outlineVariant)
                            )
                            VaultStatChip(
                                value = uiState.hiddenApps.size.toString(),
                                label = "Apps",
                                icon = Icons.Outlined.Security,
                                tint = MaterialTheme.colorScheme.secondary
                            )
                        }
                    }
                }

                // ── Section title ───────────────────────────────────
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    "Vault Modules",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = textSecondary,
                    letterSpacing = 0.8.sp,
                    modifier = Modifier.padding(horizontal = 24.dp, vertical = 12.dp)
                )

                // ── Module cards (full-width, stacked) ──────────────
                Column(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    PremiumDashboardCard(
                        icon = Icons.Outlined.StickyNote2,
                        iconTint = MaterialTheme.colorScheme.primary,
                        iconBgColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f),
                        title = "Hidden Notes",
                        description = "Store private notes securely",
                        count = uiState.lockedNotes.size.takeIf { it > 0 },
                        countLabel = "note",
                        cardBg = cardBackground,
                        textPrimary = textPrimary,
                        textSecondary = textSecondary,
                        onClick = { currentView = VaultView.LockedNotes }
                    )

                    PremiumDashboardCard(
                        icon = Icons.Outlined.Image,
                        iconTint = MaterialTheme.colorScheme.tertiary,
                        iconBgColor = MaterialTheme.colorScheme.tertiary.copy(alpha = 0.12f),
                        title = "Hidden Gallery",
                        description = "Protect photos and videos",
                        count = uiState.allMedia.size.takeIf { it > 0 },
                        countLabel = "item",
                        cardBg = cardBackground,
                        textPrimary = textPrimary,
                        textSecondary = textSecondary,
                        onClick = onGalleryClick
                    )

                    PremiumDashboardCard(
                        icon = Icons.Outlined.Description,
                        iconTint = Color(0xFFE67E22),
                        iconBgColor = Color(0xFFE67E22).copy(alpha = 0.12f),
                        title = "Hidden Documents",
                        description = "Secure PDFs and files",
                        count = uiState.allDocuments.size.takeIf { it > 0 },
                        countLabel = "file",
                        cardBg = cardBackground,
                        textPrimary = textPrimary,
                        textSecondary = textSecondary,
                        onClick = onDocumentsClick
                    )

                    PremiumDashboardCard(
                        icon = Icons.Outlined.Security,
                        iconTint = MaterialTheme.colorScheme.secondary,
                        iconBgColor = MaterialTheme.colorScheme.secondary.copy(alpha = 0.12f),
                        title = "App Lock",
                        description = "Launch protected applications",
                        count = uiState.hiddenApps.size.takeIf { it > 0 },
                        countLabel = "app",
                        cardBg = cardBackground,
                        textPrimary = textPrimary,
                        textSecondary = textSecondary,
                        onClick = onAddApps
                    )
                }

                Spacer(modifier = Modifier.height(32.dp))
            }
        } else if (currentView == VaultView.HiddenApps) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                    ) {
                        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Outlined.Info, contentDescription = "Info", tint = MaterialTheme.colorScheme.onPrimaryContainer)
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                "For maximum stealth, manually hide these apps using your phone's native launcher settings.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }
                }
                if (uiState.hiddenApps.isEmpty()) {
                    item {
                        Text(
                            "No protected apps\n\nTap + to add apps you want to protect.", 
                            modifier = Modifier.fillMaxWidth().padding(32.dp),
                            textAlign = TextAlign.Center,
                            color = textSecondary
                        )
                    }
                }
                items(uiState.hiddenApps) { app ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        onClick = { viewModel.launchApp(context, app.packageName) },
                        colors = CardDefaults.cardColors(containerColor = cardBackground)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            val pm = context.packageManager
                            val iconDrawable = remember(app.packageName) {
                                try {
                                    pm.getApplicationIcon(app.packageName)
                                } catch (e: Exception) {
                                    null
                                }
                            }
                            
                            if (iconDrawable != null) {
                                AsyncImage(
                                    model = iconDrawable,
                                    contentDescription = app.appName,
                                    modifier = Modifier.size(40.dp)
                                )
                            } else {
                                Box(modifier = Modifier.size(40.dp).background(iconBackground, CircleShape))
                            }
                            Spacer(modifier = Modifier.width(16.dp))
                            Column {
                                Text(app.appName, style = MaterialTheme.typography.titleMedium, color = textPrimary)
                                Text(app.category, style = MaterialTheme.typography.bodySmall, color = textSecondary)
                            }
                        }
                    }
                }
            }
        } else if (currentView == VaultView.LockedNotes) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                if (uiState.lockedNotes.isEmpty()) {
                    item {
                        Text(
                            "No locked notes.",
                            modifier = Modifier.fillMaxWidth().padding(32.dp),
                            textAlign = TextAlign.Center,
                            color = textSecondary
                        )
                    }
                }
                items(uiState.lockedNotes, key = { it.id }) { note ->
                    val isSelected = selectedNoteIds.contains(note.id)
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .then(
                                if (isSelected) Modifier.border(2.dp, MaterialTheme.colorScheme.primary, RoundedCornerShape(12.dp))
                                else Modifier
                            )
                            .combinedClickable(
                                onClick = {
                                    if (selectionMode) {
                                        selectedNoteIds = if (isSelected) selectedNoteIds - note.id else selectedNoteIds + note.id
                                        if (selectedNoteIds.isEmpty()) selectionMode = false
                                    } else {
                                        onEditNote(note.id)
                                    }
                                },
                                onLongClick = {
                                    selectionMode = true
                                    selectedNoteIds = selectedNoteIds + note.id
                                }
                            )
                    ) {
                        NoteCard(
                            title = note.title,
                            content = note.content,
                            tags = note.tags,
                            createdAt = note.createdAt,
                            updatedAt = note.updatedAt,
                            onClick = {}
                        )
                        if (isSelected) {
                            Box(
                                modifier = Modifier
                                    .matchParentSize()
                                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.12f), RoundedCornerShape(12.dp))
                            )
                            Icon(
                                Icons.Outlined.CheckCircle,
                                contentDescription = "Selected",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(8.dp)
                                    .size(20.dp)
                            )
                        }
                    }
                }
            }
        }
    }
    
    if (showAddNoteSheet) {
        ModalBottomSheet(onDismissRequest = { showAddNoteSheet = false }) {
            Column(modifier = Modifier.fillMaxWidth().padding(bottom = 32.dp)) {
                Text(
                    "Add Note",
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.padding(16.dp),
                    fontWeight = FontWeight.Bold
                )
                ListItem(
                    headlineContent = { Text("Create new note") },
                    leadingContent = { Icon(Icons.Default.Add, null) },
                    modifier = Modifier.clickable {
                        showAddNoteSheet = false
                        onCreateNewNoteClick()
                    }
                )
                ListItem(
                    headlineContent = { Text("Import from home") },
                    leadingContent = { Icon(Icons.Outlined.Inventory2, null) },
                    modifier = Modifier.clickable {
                        showAddNoteSheet = false
                        onImportNotesClick()
                    }
                )
            }
        }
    }

    // Confirmation dialog for selection actions
    showConfirmDialog?.let { action ->
        val isDelete = action == "delete"
        AlertDialog(
            onDismissRequest = { showConfirmDialog = null },
            containerColor = MaterialTheme.colorScheme.surface,
            icon = {
                Icon(
                    if (isDelete) Icons.Default.Delete else Icons.Outlined.Unarchive,
                    contentDescription = null,
                    tint = if (isDelete) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
                )
            },
            title = {
                Text(
                    if (isDelete) "Delete ${selectedNoteIds.size} note(s)?" else "Unhide ${selectedNoteIds.size} note(s)?",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
            },
            text = {
                Text(
                    if (isDelete) "This will permanently delete the selected notes. This cannot be undone."
                    else "Selected notes will be moved back to your regular notes and will no longer be hidden.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        val selected = uiState.lockedNotes.filter { selectedNoteIds.contains(it.id) }
                        if (isDelete) {
                            selected.forEach { viewModel.deleteNote(it) }
                        } else {
                            selected.forEach { viewModel.unhideNote(it) }
                        }
                        selectionMode = false
                        selectedNoteIds = emptySet()
                        showConfirmDialog = null
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isDelete) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
                    )
                ) {
                    Text(if (isDelete) "Delete" else "Unhide", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { showConfirmDialog = null }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
fun VaultStatChip(
    value: String,
    label: String,
    icon: ImageVector,
    tint: Color
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.padding(horizontal = 4.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = tint,
            modifier = Modifier.size(18.dp)
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = tint
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PremiumDashboardCard(
    icon: ImageVector,
    iconTint: Color,
    iconBgColor: Color,
    title: String,
    description: String,
    count: Int?,
    countLabel: String,
    cardBg: Color,
    textPrimary: Color,
    textSecondary: Color,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .height(88.dp),
        colors = CardDefaults.cardColors(containerColor = cardBg),
        shape = RoundedCornerShape(18.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp, pressedElevation = 4.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Icon container
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .background(iconBgColor, RoundedCornerShape(14.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = iconTint,
                    modifier = Modifier.size(26.dp)
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            // Text content
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodySmall,
                    color = textSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            // Count badge or arrow
            if (count != null && count > 0) {
                Box(
                    modifier = Modifier
                        .background(iconBgColor, RoundedCornerShape(8.dp))
                        .padding(horizontal = 10.dp, vertical = 5.dp)
                ) {
                    Text(
                        text = "$count",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = iconTint
                    )
                }
            } else {
                Icon(
                    Icons.Outlined.ChevronRight,
                    contentDescription = null,
                    tint = textSecondary.copy(alpha = 0.5f),
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

// Legacy composable — no longer used on dashboard but kept to avoid breakage if referenced elsewhere
@Composable
fun DashboardCard(
    icon: ImageVector,
    title: String,
    count: String?,
    iconBg: Color,
    cardBg: Color,
    textColor: Color,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(130.dp)
            .clickable { onClick() },
        colors = CardDefaults.cardColors(containerColor = cardBg),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize().padding(12.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .background(iconBg, RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = textColor,
                    modifier = Modifier.size(24.dp)
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium,
                color = textColor,
                fontWeight = FontWeight.SemiBold
            )
            if (count != null) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "$count items",
                    style = MaterialTheme.typography.bodySmall,
                    color = textColor.copy(alpha = 0.6f)
                )
            }
        }
    }
}

package com.stealthnotes.ui.screens.gallery

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.PlayCircle
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import coil.compose.SubcomposeAsyncImage
import com.stealthnotes.StealthNotesApp
import com.stealthnotes.util.MediaVaultManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.result.IntentSenderRequest
import kotlinx.coroutines.launch
import java.io.File

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun HiddenGalleryScreen(
    viewModel: HiddenGalleryViewModel = viewModel(factory = HiddenGalleryViewModelFactory()),
    onBack: () -> Unit,
    onMediaClick: (id: Long, isVideo: Boolean) -> Unit
) {
    val photos by viewModel.photos.collectAsStateWithLifecycle()
    val videos by viewModel.videos.collectAsStateWithLifecycle()

    var isPhotosSelected by remember { mutableStateOf(true) }
    var selectionMode by remember { mutableStateOf(false) }
    var selectedIds by remember { mutableStateOf(setOf<Long>()) }
    var showConfirmDelete by remember { mutableStateOf(false) }

    var searchQuery by remember { mutableStateOf("") }

    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    // ── All existing launchers unchanged ─────────────────────────
    val deleteLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartIntentSenderForResult()
    ) { _ -> }

    val mediaPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia()
    ) { uris ->
        if (uris.isNotEmpty()) {
            coroutineScope.launch {
                val intentSender = MediaVaultManager.hideMedia(context, uris, StealthNotesApp.database)
                if (intentSender != null) {
                    try {
                        deleteLauncher.launch(IntentSenderRequest.Builder(intentSender).build())
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }
            }
        }
    }

    val allItems = if (isPhotosSelected) photos else videos
    val currentItems = allItems.filter { media ->
        searchQuery.isEmpty() || media.originalFileName.contains(searchQuery, ignoreCase = true)
    }

    fun toggleSelection(id: Long) {
        selectedIds = if (selectedIds.contains(id)) selectedIds - id else selectedIds + id
        if (selectedIds.isEmpty()) selectionMode = false
    }

    val bgColor = MaterialTheme.colorScheme.background
    val surfaceColor = MaterialTheme.colorScheme.surface
    val primary = MaterialTheme.colorScheme.primary
    val textPrimary = MaterialTheme.colorScheme.onBackground
    val textSecondary = MaterialTheme.colorScheme.onSurfaceVariant

    // ── Tab label displayed in top bar ───────────────────────────
    val totalCount = if (isPhotosSelected) photos.size else videos.size

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    if (selectionMode) {
                        Text(
                            "${selectedIds.size} selected",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = textPrimary
                        )
                    } else {
                        Column {
                            Text(
                                "Hidden Gallery",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = textPrimary
                            )
                            if (totalCount > 0) {
                                Text(
                                    "$totalCount ${if (isPhotosSelected) "photo" else "video"}${if (totalCount != 1) "s" else ""}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = textSecondary
                                )
                            }
                        }
                    }
                },
                navigationIcon = {
                    IconButton(onClick = {
                        if (selectionMode) {
                            selectionMode = false
                            selectedIds = emptySet()
                        } else {
                            onBack()
                        }
                    }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = textPrimary)
                    }
                },
                actions = {
                    if (selectionMode) {
                        // Restore button (unchanged logic)
                        IconButton(onClick = {
                            coroutineScope.launch {
                                val toRestore = currentItems.filter { selectedIds.contains(it.id) }
                                MediaVaultManager.unhideMedia(context, toRestore, StealthNotesApp.database)
                                selectionMode = false
                                selectedIds = emptySet()
                            }
                        }) {
                            Icon(Icons.Default.Restore, contentDescription = "Restore", tint = textPrimary)
                        }
                        IconButton(onClick = { showConfirmDelete = true }) {
                            Icon(Icons.Default.Delete, contentDescription = "Delete", tint = MaterialTheme.colorScheme.error)
                        }
                    } else {
                        IconButton(onClick = { /* More options - unchanged */ }) {
                            Icon(Icons.Default.MoreVert, contentDescription = "More", tint = textPrimary)
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = bgColor)
            )
        },
        floatingActionButton = {
            if (!selectionMode) {
                FloatingActionButton(
                    onClick = {
                        mediaPickerLauncher.launch(
                            androidx.activity.result.PickVisualMediaRequest(
                                ActivityResultContracts.PickVisualMedia.ImageAndVideo
                            )
                        )
                    },
                    containerColor = primary,
                    contentColor = Color.White,
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Import Media")
                }
            }
        },
        containerColor = bgColor
    ) { padding ->
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            horizontalArrangement = Arrangement.spacedBy(3.dp),
            verticalArrangement = Arrangement.spacedBy(3.dp),
            contentPadding = PaddingValues(
                start = 12.dp, end = 12.dp,
                top = 0.dp, bottom = 96.dp
            ),
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            // ── Search bar ─────────────────────────────────────────
            item(span = { GridItemSpan(2) }) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp, bottom = 4.dp),
                    placeholder = {
                        Text(
                            "Search ${if (isPhotosSelected) "photos" else "videos"}…",
                            color = textSecondary
                        )
                    },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = textSecondary) },
                    shape = RoundedCornerShape(14.dp),
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        unfocusedContainerColor = surfaceColor,
                        focusedContainerColor = surfaceColor,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                        focusedBorderColor = primary
                    )
                )
            }

            // ── Photos / Videos tab toggle ─────────────────────────
            item(span = { GridItemSpan(2) }) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp)
                        .background(surfaceColor, RoundedCornerShape(14.dp))
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.Center
                ) {
                    GalleryTab(
                        label = "Photos",
                        count = photos.size,
                        selected = isPhotosSelected,
                        modifier = Modifier.weight(1f),
                        activeColor = primary
                    ) {
                        isPhotosSelected = true
                        selectionMode = false
                        selectedIds = emptySet()
                    }
                    GalleryTab(
                        label = "Videos",
                        count = videos.size,
                        selected = !isPhotosSelected,
                        modifier = Modifier.weight(1f),
                        activeColor = primary
                    ) {
                        isPhotosSelected = false
                        selectionMode = false
                        selectedIds = emptySet()
                    }
                }
            }

            // ── Empty state (spans full width) ────────────────────
            if (currentItems.isEmpty()) {
                item(span = { GridItemSpan(2) }) {
                    GalleryEmptyState(
                        isPhotos = isPhotosSelected,
                        hasSearch = searchQuery.isNotEmpty(),
                        textSecondary = textSecondary,
                        primary = primary,
                        onImport = {
                            mediaPickerLauncher.launch(
                                androidx.activity.result.PickVisualMediaRequest(
                                    ActivityResultContracts.PickVisualMedia.ImageAndVideo
                                )
                            )
                        }
                    )
                }
            } else {
                // ── Media grid items ───────────────────────────────
                items(currentItems, key = { it.id }) { media ->
                    val isSelected = selectedIds.contains(media.id)
                    GalleryThumbnail(
                        filePath = media.internalPath,
                        isVideo = media.isVideo,
                        isSelected = isSelected,
                        selectionMode = selectionMode,
                        primary = primary,
                        onClick = {
                            if (selectionMode) toggleSelection(media.id)
                            else onMediaClick(media.id, media.isVideo)
                        },
                        onLongClick = {
                            selectionMode = true
                            toggleSelection(media.id)
                        }
                    )
                }
            }
        }
    }

    // ── Delete confirmation dialog — logic unchanged ───────────────
    if (showConfirmDelete) {
        AlertDialog(
            onDismissRequest = { showConfirmDelete = false },
            containerColor = MaterialTheme.colorScheme.surface,
            icon = { Icon(Icons.Default.Delete, contentDescription = null, tint = MaterialTheme.colorScheme.error) },
            title = {
                Text(
                    "Delete ${selectedIds.size} item${if (selectedIds.size != 1) "s" else ""}?",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
            },
            text = {
                Text(
                    "This will permanently delete the selected files from the vault. This cannot be undone.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        coroutineScope.launch {
                            val toDelete = currentItems.filter { selectedIds.contains(it.id) }
                            toDelete.forEach { media ->
                                StealthNotesApp.database.mediaDao().deleteMedia(media)
                                val file = File(media.internalPath)
                                if (file.exists()) file.delete()
                            }
                            selectionMode = false
                            selectedIds = emptySet()
                            showConfirmDelete = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) { Text("Delete", color = Color.White) }
            },
            dismissButton = {
                TextButton(onClick = { showConfirmDelete = false }) { Text("Cancel") }
            }
        )
    }
}

// ── Tab toggle composable ──────────────────────────────────────────
@Composable
private fun GalleryTab(
    label: String,
    count: Int,
    selected: Boolean,
    modifier: Modifier = Modifier,
    activeColor: Color,
    onClick: () -> Unit
) {
    val bgColor by animateColorAsState(
        targetValue = if (selected) activeColor else Color.Transparent,
        animationSpec = tween(200),
        label = "tabBg"
    )
    val textColor by animateColorAsState(
        targetValue = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
        animationSpec = tween(200),
        label = "tabText"
    )

    Box(
        modifier = modifier
            .background(bgColor, RoundedCornerShape(10.dp))
            .clickable { onClick() }
            .padding(vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                color = textColor
            )
            if (count > 0) {
                Spacer(modifier = Modifier.width(6.dp))
                Box(
                    modifier = Modifier
                        .background(
                            if (selected) Color.White.copy(alpha = 0.25f) else activeColor.copy(alpha = 0.12f),
                            CircleShape
                        )
                        .padding(horizontal = 7.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = count.toString(),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = if (selected) Color.White else activeColor
                    )
                }
            }
        }
    }
}

// ── Thumbnail composable ───────────────────────────────────────────
@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun GalleryThumbnail(
    filePath: String,
    isVideo: Boolean,
    isSelected: Boolean,
    selectionMode: Boolean,
    primary: Color,
    onClick: () -> Unit,
    onLongClick: () -> Unit
) {
    val scale by animateFloatAsState(
        targetValue = if (isSelected) 0.93f else 1f,
        animationSpec = tween(150),
        label = "thumbScale"
    )

    Box(
        modifier = Modifier
            .aspectRatio(1f)
            .scale(scale)
            .clip(RoundedCornerShape(10.dp))
            .combinedClickable(onClick = onClick, onLongClick = onLongClick),
        contentAlignment = Alignment.Center
    ) {
        // Thumbnail image
        SubcomposeAsyncImage(
            model = File(filePath),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
            loading = {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                )
            }
        )

        // Selected overlay
        if (isSelected) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(primary.copy(alpha = 0.35f))
            )
        }

        // Video badge (bottom-left)
        if (isVideo) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(6.dp)
                    .background(Color.Black.copy(alpha = 0.65f), RoundedCornerShape(6.dp))
                    .padding(horizontal = 5.dp, vertical = 3.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Default.PlayArrow,
                        contentDescription = "Video",
                        tint = Color.White,
                        modifier = Modifier.size(11.dp)
                    )
                    Spacer(modifier = Modifier.width(2.dp))
                    Text("Video", color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.Medium)
                }
            }
        }

        // Selection checkmark (top-right)
        if (selectionMode || isSelected) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(5.dp)
            ) {
                if (isSelected) {
                    Icon(
                        Icons.Default.CheckCircle,
                        contentDescription = "Selected",
                        tint = primary,
                        modifier = Modifier
                            .size(22.dp)
                            .background(Color.White, CircleShape)
                    )
                } else {
                    // Unselected circle indicator when in selection mode
                    Box(
                        modifier = Modifier
                            .size(22.dp)
                            .border(2.dp, Color.White.copy(alpha = 0.8f), CircleShape)
                            .background(Color.Black.copy(alpha = 0.3f), CircleShape)
                    )
                }
            }
        }
    }
}

// ── Empty state composable ─────────────────────────────────────────
@Composable
private fun GalleryEmptyState(
    isPhotos: Boolean,
    hasSearch: Boolean,
    textSecondary: Color,
    primary: Color,
    onImport: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 64.dp, horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(96.dp)
                .background(primary.copy(alpha = 0.1f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = if (isPhotos) Icons.Outlined.Image else Icons.Outlined.PlayCircle,
                contentDescription = null,
                tint = primary.copy(alpha = 0.7f),
                modifier = Modifier.size(48.dp)
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = if (hasSearch) "No results found" else "No hidden ${if (isPhotos) "photos" else "videos"} yet",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = if (hasSearch)
                "Try a different search term"
            else
                "Add ${if (isPhotos) "photos and videos" else "videos"} to keep them private and secure",
            style = MaterialTheme.typography.bodyMedium,
            color = textSecondary,
            textAlign = TextAlign.Center,
            lineHeight = 22.sp
        )

        if (!hasSearch) {
            Spacer(modifier = Modifier.height(28.dp))
            Button(
                onClick = onImport,
                colors = ButtonDefaults.buttonColors(containerColor = primary),
                shape = RoundedCornerShape(12.dp),
                contentPadding = PaddingValues(horizontal = 28.dp, vertical = 14.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Import Media", fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

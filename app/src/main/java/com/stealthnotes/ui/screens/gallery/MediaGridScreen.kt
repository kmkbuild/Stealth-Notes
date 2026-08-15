package com.stealthnotes.ui.screens.gallery

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.stealthnotes.StealthNotesApp
import com.stealthnotes.data.local.entity.MediaEntity
import com.stealthnotes.util.MediaVaultManager
import kotlinx.coroutines.launch
import java.io.File

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun MediaGridScreen(
    title: String,
    isVideo: Boolean,
    viewModel: HiddenGalleryViewModel = viewModel(factory = HiddenGalleryViewModelFactory()),
    onBack: () -> Unit,
    onMediaClick: (Long) -> Unit
) {
    val items by if (isVideo) viewModel.videos.collectAsStateWithLifecycle() else viewModel.photos.collectAsStateWithLifecycle()
    
    var selectionMode by remember { mutableStateOf(false) }
    var selectedIds by remember { mutableStateOf(setOf<Long>()) }
    
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    val vaultBackground = Color(0xFFFCF8F8)
    val textPrimary = Color(0xFF2D2A2A)

    fun toggleSelection(id: Long) {
        selectedIds = if (selectedIds.contains(id)) {
            selectedIds - id
        } else {
            selectedIds + id
        }
        if (selectedIds.isEmpty()) {
            selectionMode = false
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { 
                    if (selectionMode) {
                        Text("${selectedIds.size} Selected", style = MaterialTheme.typography.titleMedium)
                    } else {
                        Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, color = textPrimary)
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
                        IconButton(onClick = { 
                            coroutineScope.launch {
                                val toRestore = items.filter { selectedIds.contains(it.id) }
                                MediaVaultManager.unhideMedia(context, toRestore, StealthNotesApp.database)
                                selectionMode = false
                                selectedIds = emptySet()
                            }
                        }) {
                            Icon(Icons.Default.Restore, contentDescription = "Restore to Gallery", tint = textPrimary)
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = vaultBackground)
            )
        },
        containerColor = vaultBackground
    ) { padding ->
        LazyVerticalGrid(
            columns = GridCells.Fixed(3),
            modifier = Modifier.fillMaxSize().padding(padding).padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(items) { media ->
                val isSelected = selectedIds.contains(media.id)
                
                Box(
                    modifier = Modifier
                        .aspectRatio(1f)
                        .clip(RoundedCornerShape(8.dp))
                        .combinedClickable(
                            onClick = {
                                if (selectionMode) {
                                    toggleSelection(media.id)
                                } else {
                                    onMediaClick(media.id)
                                }
                            },
                            onLongClick = {
                                selectionMode = true
                                toggleSelection(media.id)
                            }
                        )
                        .then(
                            if (isSelected) Modifier.border(4.dp, MaterialTheme.colorScheme.primary, RoundedCornerShape(8.dp))
                            else Modifier
                        )
                ) {
                    AsyncImage(
                        model = File(media.internalPath),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    
                    if (media.isVideo) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = Color.White.copy(alpha = 0.8f),
                            modifier = Modifier.size(32.dp).align(Alignment.Center)
                        ) {
                            Icon(Icons.Default.PlayArrow, contentDescription = "Play", tint = Color.Black, modifier = Modifier.padding(4.dp))
                        }
                    }
                    
                    if (isSelected) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Color.Black.copy(alpha = 0.4f))
                        )
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = "Selected",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.align(Alignment.TopEnd).padding(4.dp)
                        )
                    }
                }
            }
            item { Spacer(modifier = Modifier.height(32.dp)) }
        }
    }
}

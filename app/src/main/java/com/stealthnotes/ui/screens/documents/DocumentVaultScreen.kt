package com.stealthnotes.ui.screens.documents

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material.icons.outlined.Unarchive
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.stealthnotes.StealthNotesApp
import com.stealthnotes.data.local.entity.DocumentEntity
import com.stealthnotes.util.DocumentVaultManager
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class, androidx.compose.foundation.ExperimentalFoundationApi::class)
@Composable
fun DocumentVaultScreen(
    viewModel: DocumentViewModel = viewModel(factory = DocumentViewModelFactory()),
    onBack: () -> Unit,
    onPdfClick: (Long) -> Unit
) {
    val documents by viewModel.documents.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    var selectedFilter by remember { mutableStateOf("All") }
    var selectionMode by remember { mutableStateOf(false) }
    var selectedIds by remember { mutableStateOf(setOf<Long>()) }
    var showConfirmDialog by remember { mutableStateOf<String?>(null) } // "delete" or "unhide"

    val filteredDocuments = remember(selectedFilter, documents) {
        when (selectedFilter) {
            "PDF" -> documents.filter { it.mimeType == "application/pdf" }
            "Word" -> documents.filter { it.mimeType.contains("word") || it.mimeType.contains("officedocument.wordprocessingml") }
            "PPT" -> documents.filter { it.mimeType.contains("powerpoint") || it.mimeType.contains("officedocument.presentationml") }
            "Other" -> documents.filter { 
                it.mimeType != "application/pdf" && 
                !it.mimeType.contains("word") && 
                !it.mimeType.contains("officedocument.wordprocessingml") && 
                !it.mimeType.contains("powerpoint") &&
                !it.mimeType.contains("officedocument.presentationml")
            }
            else -> documents
        }
    }

    val filePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        uri?.let {
            coroutineScope.launch {
                DocumentVaultManager.importDocuments(context, listOf(it), StealthNotesApp.database)
            }
        }
    }
    
    // Launch with specific document MIME types so Android opens the Documents section
    val documentMimeTypes = arrayOf(
        "application/pdf",
        "application/msword",
        "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
        "application/vnd.ms-excel",
        "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
        "application/vnd.ms-powerpoint",
        "application/vnd.openxmlformats-officedocument.presentationml.presentation",
        "text/plain",
        "text/csv"
    )

    val vaultBackground = MaterialTheme.colorScheme.background
    val cardBackground = MaterialTheme.colorScheme.surface
    val textPrimary = MaterialTheme.colorScheme.onBackground
    val textSecondary = MaterialTheme.colorScheme.onSurfaceVariant

    Scaffold(
        topBar = {
            TopAppBar(
                title = { 
                    if (selectionMode) {
                        Text("${selectedIds.size} Selected", style = MaterialTheme.typography.titleMedium, color = textPrimary)
                    } else {
                        Text("Private Documents", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onBackground)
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
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = MaterialTheme.colorScheme.onBackground)
                    }
                },
                actions = {
                    if (selectionMode) {
                        IconButton(onClick = { showConfirmDialog = "unhide" }) {
                            Icon(Icons.Outlined.Unarchive, contentDescription = "Unhide", tint = MaterialTheme.colorScheme.primary)
                        }
                        IconButton(onClick = { showConfirmDialog = "delete" }) {
                            Icon(Icons.Default.Delete, contentDescription = "Delete", tint = MaterialTheme.colorScheme.error)
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        },
        floatingActionButton = {
            if (!selectionMode) {
                ExtendedFloatingActionButton(
                    onClick = { 
                        filePickerLauncher.launch(documentMimeTypes)
                    },
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = Color.White,
                    icon = { Icon(Icons.Default.UploadFile, contentDescription = "Import Document") },
                    text = { Text("Import", fontWeight = FontWeight.Bold) },
                    shape = RoundedCornerShape(16.dp)
                )
            }
        },
        containerColor = vaultBackground
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            // Filters Row
            androidx.compose.foundation.lazy.LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val filters = listOf("All", "PDF", "Word", "PPT", "Other")
                items(filters) { filter ->
                    FilterChip(
                        selected = selectedFilter == filter,
                        onClick = { selectedFilter = filter },
                        label = { Text(filter) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.secondary,
                            selectedLabelColor = Color.White,
                            containerColor = MaterialTheme.colorScheme.surfaceVariant,
                            labelColor = MaterialTheme.colorScheme.onSurfaceVariant
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            borderColor = MaterialTheme.colorScheme.outline,
                            selectedBorderColor = MaterialTheme.colorScheme.secondary
                        )
                    )
                }
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (filteredDocuments.isEmpty()) {
                    item {
                        Text(
                            "No documents match this filter.", 
                            modifier = Modifier.fillMaxWidth().padding(32.dp),
                            color = textSecondary,
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                        )
                    }
                }

                items(filteredDocuments, key = { it.id }) { doc ->
                    val isSelected = selectedIds.contains(doc.id)
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .then(
                                if (isSelected) Modifier.border(2.dp, MaterialTheme.colorScheme.primary, RoundedCornerShape(12.dp))
                                else Modifier
                            )
                            .combinedClickable(
                                onClick = {
                                    if (selectionMode) {
                                        selectedIds = if (isSelected) selectedIds - doc.id else selectedIds + doc.id
                                        if (selectedIds.isEmpty()) selectionMode = false
                                    } else {
                                        if (doc.mimeType == "application/pdf") {
                                            onPdfClick(doc.id)
                                        } else {
                                            val uri = DocumentVaultManager.getFileProviderUri(context, doc)
                                            val intent = Intent(Intent.ACTION_VIEW).apply {
                                                setDataAndType(uri, doc.mimeType)
                                                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                            }
                                            val chooser = Intent.createChooser(intent, "Open with")
                                            context.startActivity(chooser)
                                        }
                                    }
                                },
                                onLongClick = {
                                    selectionMode = true
                                    selectedIds = selectedIds + doc.id
                                }
                            ),
                        colors = CardDefaults.cardColors(containerColor = cardBackground)
                    ) {
                        Box {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = if (doc.mimeType == "application/pdf") Icons.Default.PictureAsPdf else Icons.Default.Description,
                                    contentDescription = "Document Icon",
                                    tint = if (doc.mimeType == "application/pdf") Color(0xFFD32F2F) else MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(40.dp)
                                )
                                Spacer(modifier = Modifier.width(16.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(doc.originalName, style = MaterialTheme.typography.titleMedium, color = textPrimary)
                                    Text("${doc.sizeBytes / 1024} KB", style = MaterialTheme.typography.bodySmall, color = textSecondary)
                                }
                            }
                            if (isSelected) {
                                Box(
                                    modifier = Modifier
                                        .matchParentSize()
                                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.12f), RoundedCornerShape(12.dp))
                                )
                                Icon(
                                    Icons.Default.CheckCircle,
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
            
            item { Spacer(modifier = Modifier.height(80.dp)) }
        }
    }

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
                    if (isDelete) "Delete ${selectedIds.size} document(s)?" else "Unhide ${selectedIds.size} document(s)?",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
            },
            text = {
                Text(
                    if (isDelete) "This will permanently delete the selected documents. This cannot be undone."
                    else "Selected documents will be moved to your Downloads folder and will no longer be hidden.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        coroutineScope.launch {
                            val selected = documents.filter { selectedIds.contains(it.id) }
                            if (isDelete) {
                                selected.forEach { viewModel.deleteDocument(it) }
                            } else {
                                DocumentVaultManager.unhideDocuments(context, selected, StealthNotesApp.database)
                            }
                            selectionMode = false
                            selectedIds = emptySet()
                            showConfirmDialog = null
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = if (isDelete) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary)
                ) { Text(if (isDelete) "Delete" else "Unhide", color = Color.White) }
            },
            dismissButton = {
                TextButton(onClick = { showConfirmDialog = null }) { Text("Cancel") }
            }
        )
    }
  }
}

package com.stealthnotes.ui.screens.documents

import android.graphics.Bitmap
import android.graphics.pdf.PdfRenderer
import android.os.ParcelFileDescriptor
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.gestures.rememberTransformableState
import androidx.compose.foundation.gestures.transformable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import com.stealthnotes.StealthNotesApp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PdfViewerScreen(
    documentId: Long,
    onBack: () -> Unit
) {
    var pageCount by remember { mutableStateOf(0) }
    var documentName by remember { mutableStateOf("PDF Document") }
    var internalPath by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    var scale by remember { mutableStateOf(1f) }
    var offsetX by remember { mutableStateOf(0f) }
    var offsetY by remember { mutableStateOf(0f) }

    val transformState = rememberTransformableState { zoomChange, panChange, _ ->
        scale = (scale * zoomChange).coerceIn(1f, 5f)
        if (scale > 1f) {
            offsetX += panChange.x * scale
            offsetY += panChange.y * scale
        } else {
            offsetX = 0f
            offsetY = 0f
        }
    }

    LaunchedEffect(documentId) {
        withContext(Dispatchers.IO) {
            try {
                val doc = StealthNotesApp.database.documentDao().getDocumentById(documentId)
                doc?.let {
                    documentName = it.originalName
                    internalPath = it.internalPath
                    val file = File(it.internalPath)
                    if (file.exists()) {
                        val fd = ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY)
                        val renderer = PdfRenderer(fd)
                        pageCount = renderer.pageCount
                        renderer.close()
                        fd.close()
                    } else {
                        errorMessage = "File not found on disk."
                    }
                } ?: run { errorMessage = "Document record not found." }
            } catch (e: Exception) {
                errorMessage = "Error opening PDF: ${e.localizedMessage}"
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(documentName, style = MaterialTheme.typography.titleMedium, color = Color.White) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Black.copy(alpha = 0.85f))
            )
        },
        containerColor = Color.Black
    ) { padding ->
        when {
            errorMessage != null -> {
                Box(modifier = Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("⚠️ Cannot open PDF", color = Color.White, style = MaterialTheme.typography.titleMedium)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(errorMessage ?: "", color = Color.White.copy(alpha = 0.6f), style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
            pageCount == 0 -> {
                Box(modifier = Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = Color.White)
                }
            }
            else -> {
                Box(modifier = Modifier.fillMaxSize().padding(padding).background(Color.Black)) {
                    // Render pages lazily
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer(
                                scaleX = scale,
                                scaleY = scale,
                                translationX = offsetX,
                                translationY = offsetY
                            )
                            .transformable(state = transformState),
                        contentPadding = PaddingValues(bottom = 120.dp)
                    ) {
                        itemsIndexed((0 until pageCount).toList()) { _, index ->
                            PdfPageImage(internalPath = internalPath, pageIndex = index)
                            Spacer(modifier = Modifier.height(4.dp))
                        }
                    }

                    // Zoom Controls
                    Row(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = 32.dp)
                            .background(Color.DarkGray.copy(alpha = 0.8f), RoundedCornerShape(24.dp))
                            .padding(horizontal = 16.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = { 
                            scale = (scale - 0.5f).coerceAtLeast(1f)
                            if (scale == 1f) {
                                offsetX = 0f
                                offsetY = 0f
                            }
                        }) {
                            Icon(Icons.Default.Remove, contentDescription = "Zoom Out", tint = Color.White)
                        }
                        Text("${(scale * 100).toInt()}%", color = Color.White, style = MaterialTheme.typography.bodyMedium)
                        IconButton(onClick = { scale = (scale + 0.5f).coerceAtMost(5f) }) {
                            Icon(Icons.Default.Add, contentDescription = "Zoom In", tint = Color.White)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PdfPageImage(internalPath: String, pageIndex: Int) {
    var bitmap by remember(internalPath, pageIndex) { mutableStateOf<Bitmap?>(null) }

    LaunchedEffect(internalPath, pageIndex) {
        withContext(Dispatchers.IO) {
            try {
                val file = File(internalPath)
                if (!file.exists()) return@withContext
                val fd = ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY)
                val renderer = PdfRenderer(fd)
                if (pageIndex < renderer.pageCount) {
                    val page = renderer.openPage(pageIndex)
                    val screenWidth = 1920
                    val scale = screenWidth.toFloat() / page.width.coerceAtLeast(1)
                    val scaledWidth = (page.width * scale).toInt().coerceAtLeast(1)
                    val scaledHeight = (page.height * scale).toInt().coerceAtLeast(1)
                    val bmp = Bitmap.createBitmap(scaledWidth, scaledHeight, Bitmap.Config.ARGB_8888)
                    bmp.eraseColor(android.graphics.Color.WHITE)
                    page.render(bmp, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                    page.close()
                    bitmap = bmp
                }
                renderer.close()
                fd.close()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    bitmap?.let {
        Image(
            bitmap = it.asImageBitmap(),
            contentDescription = "PDF Page $pageIndex",
            modifier = Modifier.fillMaxWidth(),
            contentScale = ContentScale.FillWidth
        )
    } ?: Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(400.dp)
            .background(Color(0xFF1A1A1A)),
        contentAlignment = Alignment.Center
    ) {
        CircularProgressIndicator(color = Color.White, modifier = Modifier.size(32.dp))
    }
}

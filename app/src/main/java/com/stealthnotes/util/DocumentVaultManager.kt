package com.stealthnotes.util

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import androidx.core.content.FileProvider
import com.stealthnotes.data.local.AppDatabase
import com.stealthnotes.data.local.entity.DocumentEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.util.UUID

object DocumentVaultManager {
    
    private const val DOCS_DIR = "vault_docs"

    suspend fun importDocuments(context: Context, uris: List<Uri>, db: AppDatabase) = withContext(Dispatchers.IO) {
        val vaultDir = File(context.filesDir, DOCS_DIR)
        if (!vaultDir.exists()) {
            vaultDir.mkdirs()
        }

        val contentResolver = context.contentResolver

        for (uri in uris) {
            try {
                val mimeType = contentResolver.getType(uri) ?: "*/*"
                
                var originalName = "Document_${System.currentTimeMillis()}"
                var sizeBytes = 0L

                contentResolver.query(uri, null, null, null, null)?.use { cursor ->
                    if (cursor.moveToFirst()) {
                        val nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                        val sizeIndex = cursor.getColumnIndex(OpenableColumns.SIZE)
                        
                        if (nameIndex != -1) {
                            originalName = cursor.getString(nameIndex) ?: originalName
                        }
                        if (sizeIndex != -1) {
                            sizeBytes = cursor.getLong(sizeIndex)
                        }
                    }
                }

                val internalFileName = UUID.randomUUID().toString() + "_" + originalName
                val internalFile = File(vaultDir, internalFileName)

                contentResolver.openInputStream(uri)?.use { input ->
                    FileOutputStream(internalFile).use { output ->
                        input.copyTo(output)
                    }
                }

                val entity = DocumentEntity(
                    originalName = originalName,
                    internalPath = internalFile.absolutePath,
                    mimeType = mimeType,
                    sizeBytes = sizeBytes
                )
                db.documentDao().insertDocument(entity)

            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    suspend fun unhideDocuments(context: Context, documents: List<DocumentEntity>, db: AppDatabase) = withContext(Dispatchers.IO) {
        val resolver = context.contentResolver
        for (doc in documents) {
            try {
                val internalFile = File(doc.internalPath)
                if (!internalFile.exists()) {
                    db.documentDao().deleteDocument(doc)
                    continue
                }

                val contentValues = android.content.ContentValues().apply {
                    put(android.provider.MediaStore.MediaColumns.DISPLAY_NAME, doc.originalName)
                    put(android.provider.MediaStore.MediaColumns.MIME_TYPE, doc.mimeType)
                    if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.Q) {
                        put(android.provider.MediaStore.MediaColumns.RELATIVE_PATH, android.os.Environment.DIRECTORY_DOWNLOADS + "/StealthNotes")
                    }
                }

                val collectionUri = if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.Q) {
                    android.provider.MediaStore.Downloads.EXTERNAL_CONTENT_URI
                } else {
                    android.provider.MediaStore.Files.getContentUri("external")
                }

                val insertedUri = resolver.insert(collectionUri, contentValues)
                if (insertedUri != null) {
                    resolver.openOutputStream(insertedUri)?.use { output ->
                        internalFile.inputStream().use { input ->
                            input.copyTo(output)
                        }
                    }
                    db.documentDao().deleteDocument(doc)
                    internalFile.delete()
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    /**
     * Generates a secure content:// URI using FileProvider for external apps to view the document.
     */
    fun getFileProviderUri(context: Context, document: DocumentEntity): Uri {
        val file = File(document.internalPath)
        return FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )
    }
}

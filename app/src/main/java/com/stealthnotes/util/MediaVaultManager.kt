package com.stealthnotes.util

import android.app.PendingIntent
import android.content.ContentUris
import android.content.ContentValues
import android.content.Context
import android.content.IntentSender
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import com.stealthnotes.data.local.AppDatabase
import com.stealthnotes.data.local.entity.MediaEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.util.UUID

object MediaVaultManager {

    private const val VAULT_DIR = "vault_media"

    /**
     * Copies shared media from public URIs into the secure internal vault directory.
     * Returns an IntentSender (for Android 11+) to prompt the user to delete the original files.
     */
    suspend fun hideMedia(context: Context, uris: List<Uri>, db: AppDatabase): IntentSender? = withContext(Dispatchers.IO) {
        val vaultDir = File(context.filesDir, VAULT_DIR)
        if (!vaultDir.exists()) {
            vaultDir.mkdirs()
        }

        val contentResolver = context.contentResolver
        val toDeleteUris = mutableListOf<Uri>()

        for (uri in uris) {
            try {
                // Determine mime type and if video
                val mimeType = contentResolver.getType(uri) ?: "image/jpeg"
                val isVideo = mimeType.startsWith("video/")
                
                // Get original filename
                var originalName = UUID.randomUUID().toString() + if (isVideo) ".mp4" else ".jpg"
                val cursor = contentResolver.query(uri, arrayOf(MediaStore.MediaColumns.DISPLAY_NAME), null, null, null)
                cursor?.use {
                    if (it.moveToFirst()) {
                        val nameIndex = it.getColumnIndex(MediaStore.MediaColumns.DISPLAY_NAME)
                        if (nameIndex != -1) {
                            originalName = it.getString(nameIndex) ?: originalName
                        }
                    }
                }

                // Copy to internal storage
                val internalFileName = UUID.randomUUID().toString() + "_" + originalName
                val internalFile = File(vaultDir, internalFileName)

                contentResolver.openInputStream(uri)?.use { input ->
                    FileOutputStream(internalFile).use { output ->
                        input.copyTo(output)
                    }
                }

                // Save to database
                val entity = MediaEntity(
                    originalFileName = originalName,
                    internalPath = internalFile.absolutePath,
                    mimeType = mimeType,
                    isVideo = isVideo
                )
                db.mediaDao().insertMedia(entity)
                
                toDeleteUris.add(uri)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }

        if (toDeleteUris.isEmpty()) return@withContext null

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            return@withContext try {
                MediaStore.createDeleteRequest(contentResolver, toDeleteUris).intentSender
            } catch (e: Exception) {
                e.printStackTrace()
                null
            }
        } else {
            // Below Android 11, try to delete directly (requires WRITE_EXTERNAL_STORAGE permission which we might not have in manifest, but for now we attempt)
            for (uri in toDeleteUris) {
                try {
                    contentResolver.delete(uri, null, null)
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
            return@withContext null
        }
    }

    /**
     * Restores media from the internal vault back to the public MediaStore.
     */
    suspend fun unhideMedia(context: Context, mediaList: List<MediaEntity>, db: AppDatabase) = withContext(Dispatchers.IO) {
        val contentResolver = context.contentResolver

        for (media in mediaList) {
            try {
                val internalFile = File(media.internalPath)
                if (!internalFile.exists()) {
                    db.mediaDao().deleteMedia(media)
                    continue
                }

                val collection = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    if (media.isVideo) MediaStore.Video.Media.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY)
                    else MediaStore.Images.Media.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY)
                } else {
                    if (media.isVideo) MediaStore.Video.Media.EXTERNAL_CONTENT_URI
                    else MediaStore.Images.Media.EXTERNAL_CONTENT_URI
                }

                val values = ContentValues().apply {
                    put(MediaStore.MediaColumns.DISPLAY_NAME, media.originalFileName)
                    put(MediaStore.MediaColumns.MIME_TYPE, media.mimeType)
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                        put(MediaStore.MediaColumns.IS_PENDING, 1)
                    }
                }

                val uri = contentResolver.insert(collection, values)
                if (uri != null) {
                    contentResolver.openOutputStream(uri)?.use { output ->
                        internalFile.inputStream().use { input ->
                            input.copyTo(output)
                        }
                    }

                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                        values.clear()
                        values.put(MediaStore.MediaColumns.IS_PENDING, 0)
                        contentResolver.update(uri, values, null, null)
                    }

                    // Success, remove from vault
                    internalFile.delete()
                    db.mediaDao().deleteMedia(media)
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
}

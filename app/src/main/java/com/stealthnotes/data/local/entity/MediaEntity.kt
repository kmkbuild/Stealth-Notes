package com.stealthnotes.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "vault_media")
data class MediaEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val originalFileName: String,
    val internalPath: String,
    val mimeType: String,
    val isVideo: Boolean,
    val addedAt: Long = System.currentTimeMillis()
)

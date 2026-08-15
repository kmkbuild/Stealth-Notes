package com.stealthnotes.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "documents")
data class DocumentEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val originalName: String,
    val internalPath: String,
    val mimeType: String,
    val sizeBytes: Long,
    val addedAt: Long = System.currentTimeMillis()
)

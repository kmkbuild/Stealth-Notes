package com.stealthnotes.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "hidden_apps")
data class HiddenAppEntity(
    @PrimaryKey val packageName: String,
    val appName: String,
    val category: String = "General",
    val addedAt: Long = System.currentTimeMillis()
)

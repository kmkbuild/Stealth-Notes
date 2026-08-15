package com.stealthnotes.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.stealthnotes.data.local.entity.MediaEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface MediaDao {
    @Query("SELECT * FROM vault_media ORDER BY addedAt DESC")
    fun getAllMedia(): Flow<List<MediaEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMedia(media: MediaEntity): Long

    @Delete
    suspend fun deleteMedia(media: MediaEntity)

    @Query("SELECT * FROM vault_media WHERE id = :id")
    suspend fun getMediaById(id: Long): MediaEntity?
}

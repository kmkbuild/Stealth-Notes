package com.stealthnotes.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.stealthnotes.data.local.dao.HiddenAppDao
import com.stealthnotes.data.local.dao.MediaDao
import com.stealthnotes.data.local.dao.NoteDao
import com.stealthnotes.data.local.dao.DocumentDao
import com.stealthnotes.data.local.entity.DocumentEntity
import com.stealthnotes.data.local.entity.HiddenAppEntity
import com.stealthnotes.data.local.entity.MediaEntity
import com.stealthnotes.data.local.entity.NoteEntity

@Database(entities = [NoteEntity::class, HiddenAppEntity::class, MediaEntity::class, DocumentEntity::class], version = 3, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {

    abstract fun noteDao(): NoteDao
    abstract fun hiddenAppDao(): HiddenAppDao
    abstract fun mediaDao(): MediaDao
    abstract fun documentDao(): DocumentDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "stealth_notes_database"
                )
                // Allow destructive migrations from legacy versions (1, 2)
                // but enforce strict Migration objects for any future schema changes (v4+).
                .fallbackToDestructiveMigrationFrom(1, 2)
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}

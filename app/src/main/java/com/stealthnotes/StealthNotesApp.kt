package com.stealthnotes

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import coil.ImageLoader
import coil.ImageLoaderFactory
import coil.decode.VideoFrameDecoder
import com.stealthnotes.data.local.AppDatabase
import com.stealthnotes.data.preferences.AppPreferences
import com.stealthnotes.data.preferences.SecurityPreferences
import com.stealthnotes.data.repository.NoteRepository
import com.stealthnotes.data.repository.VaultRepository

class StealthNotesApp : Application(), ImageLoaderFactory {

    companion object {
        lateinit var instance: StealthNotesApp
            private set
        lateinit var database: AppDatabase
        lateinit var noteRepository: NoteRepository
        lateinit var vaultRepository: VaultRepository
        lateinit var securityPreferences: SecurityPreferences
        lateinit var appPreferences: AppPreferences
    }

    override fun onCreate() {
        super.onCreate()
        instance = this

        database = AppDatabase.getDatabase(this)
        noteRepository = NoteRepository(database.noteDao())
        vaultRepository = VaultRepository(database.hiddenAppDao())
        securityPreferences = SecurityPreferences(this)
        appPreferences = AppPreferences(this)

        createNotificationChannel()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                "stealth_notes_service",
                "Notes Sync",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Background synchronization service"
                setShowBadge(false)
            }
            val manager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            manager.createNotificationChannel(channel)
        }
    }

    override fun newImageLoader(): ImageLoader {
        return ImageLoader.Builder(this)
            .components {
                add(VideoFrameDecoder.Factory())
            }
            .build()
    }
}

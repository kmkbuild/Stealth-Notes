package com.stealthnotes.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.app.usage.UsageEvents
import android.app.usage.UsageStatsManager
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import com.stealthnotes.MainActivity
import com.stealthnotes.StealthNotesApp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class UsageAppLockService : Service() {

    companion object {
        var isServiceRunning = false
        val unlockedApps = mutableMapOf<String, Long>()
        var isWatchdogUnlocked = false
        var watchdogUnlockTime = 0L

        fun unlockAppTemporarily(packageName: String) {
            unlockedApps[packageName] = System.currentTimeMillis()
        }
    }

    private val scope = CoroutineScope(Dispatchers.IO + Job())
    private var lockedPackages = emptySet<String>()
    private var lastForegroundPackage: String? = null
    private var autoLockTimeout = 0L

    override fun onCreate() {
        super.onCreate()
        isServiceRunning = true
        startForeground(101, createNotification())
        
        scope.launch {
            StealthNotesApp.vaultRepository.hiddenPackageNames.collectLatest { packages ->
                lockedPackages = packages.toSet()
            }
        }
        
        scope.launch {
            StealthNotesApp.securityPreferences.autoLockTimeoutFlow.collectLatest { timeout ->
                autoLockTimeout = timeout
            }
        }

        startPollingLoop()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        return START_STICKY
    }

    private fun startPollingLoop() {
        scope.launch {
            val usageStatsManager = getSystemService(Context.USAGE_STATS_SERVICE) as UsageStatsManager
            var lastLockedPackage: String? = null
            var lastLockTime = 0L
            while (isServiceRunning) {
                val currentPackage = getForegroundPackage(usageStatsManager)
                if (currentPackage != null && currentPackage != lastForegroundPackage) {
                    
                    if (lastForegroundPackage != null && unlockedApps.containsKey(lastForegroundPackage)) {
                        unlockedApps[lastForegroundPackage!!] = System.currentTimeMillis()
                    }

                    handlePackageChange(
                        currentPackage,
                        lastForegroundPackage,
                        lastLockedPackage,
                        lastLockTime,
                        onLock = { pkg ->
                            lastLockedPackage = pkg
                            lastLockTime = System.currentTimeMillis()
                        }
                    )
                }
                if (currentPackage != null) {
                    lastForegroundPackage = currentPackage
                }
                delay(400)
            }
        }
    }

    private fun getForegroundPackage(usageStatsManager: UsageStatsManager): String? {
        val endTime = System.currentTimeMillis()
        val startTime = endTime - 2000 // Look back 2 seconds
        val usageEvents = usageStatsManager.queryEvents(startTime, endTime)
        val event = UsageEvents.Event()
        var lastPackage: String? = null
        
        while (usageEvents.hasNextEvent()) {
            usageEvents.getNextEvent(event)
            if (event.eventType == UsageEvents.Event.ACTIVITY_RESUMED) {
                lastPackage = event.packageName
            }
        }
        return lastPackage
    }

    private fun handlePackageChange(
        packageName: String,
        lastForegroundPkg: String?,
        lastLockedPackage: String?,
        lastLockTime: Long,
        onLock: (String) -> Unit
    ) {
        // Ignore our own app and lock screen
        if (packageName == this.packageName) return
        
        // Don't re-lock the same package within 8 seconds of last lock (prevents re-trigger loop)
        if (packageName == lastLockedPackage && System.currentTimeMillis() - lastLockTime < 8_000) return

        // 1. Uninstall Watchdog Logic
        val isSettings = packageName == "com.android.settings"
        val isInstaller = packageName.contains("packageinstaller") || packageName.contains("uninstaller")
        
        if (isWatchdogUnlocked && System.currentTimeMillis() - watchdogUnlockTime > 60_000) {
            isWatchdogUnlocked = false
        }

        if (!isWatchdogUnlocked && (isSettings || isInstaller)) {
            triggerLockScreen(packageName, isWatchdog = true)
            onLock(packageName)
            return
        }

        // 2. Standard App Lock Logic
        if (lockedPackages.contains(packageName)) {
            val unlockTime = unlockedApps[packageName]
            
            if (unlockTime != null) {
                if (lastForegroundPkg == this.packageName) {
                    return
                }
                
                if (autoLockTimeout > 0 && System.currentTimeMillis() - unlockTime < autoLockTimeout) {
                    return
                }
            }
            
            // Otherwise, lock it
            triggerLockScreen(packageName, isWatchdog = false)
            onLock(packageName)
        }
    }

    private fun triggerLockScreen(targetPackage: String, isWatchdog: Boolean) {
        val intent = Intent(this, MainActivity::class.java).apply {
            // Use SINGLE_TOP so MainActivity doesn't fully recreate and clear tracking state
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP)
            putExtra("app_lock_triggered", true)
            putExtra("locked_package", targetPackage)
            putExtra("is_watchdog", isWatchdog)
        }
        startActivity(intent)
    }

    private fun createNotification(): Notification {
        val channelId = "app_lock_service"
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                "System Background Process", // Stealthy name
                NotificationManager.IMPORTANCE_MIN
            )
            val manager = getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(channel)
        }
        return NotificationCompat.Builder(this, channelId)
            .setContentTitle("Android System")
            .setContentText("Running background process")
            .setSmallIcon(android.R.drawable.stat_sys_warning) // Generic system icon
            .setPriority(NotificationCompat.PRIORITY_MIN)
            .build()
    }

    override fun onDestroy() {
        isServiceRunning = false
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null
}

package com.stealthnotes.service

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.stealthnotes.ui.screens.vault.hasUsageStatsPermission

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED || intent.action == Intent.ACTION_MY_PACKAGE_REPLACED) {
            CoroutineScope(Dispatchers.IO).launch {
                val hasUsageStats = hasUsageStatsPermission(context)
                if (hasUsageStats) {
                    val serviceIntent = Intent(context, UsageAppLockService::class.java)
                    if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
                        context.startForegroundService(serviceIntent)
                    } else {
                        context.startService(serviceIntent)
                    }
                }
            }
        }
    }
}

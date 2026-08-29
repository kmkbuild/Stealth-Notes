package com.stealthnotes.data.repository

import android.content.Context
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext

data class InstalledApp(
    val packageName: String,
    val appName: String,
    val category: String,
    val isCritical: Boolean = false,
    var isSelected: Boolean = false // used in UI scope
)

object AppListCache {
    private val _installedApps = MutableStateFlow<List<InstalledApp>?>(null)
    val installedApps: StateFlow<List<InstalledApp>?> = _installedApps.asStateFlow()

    private val CRITICAL_APPS = setOf(
        "com.android.settings",
        "com.android.dialer",
        "com.google.android.dialer",
        "com.android.contacts",
        "com.samsung.android.dialer",
        "com.android.systemui",
        "android",
        "com.stealthnotes"
    )

    private fun getAppCategory(appInfo: ApplicationInfo, @Suppress("UNUSED_PARAMETER") pm: PackageManager, appName: String, packageName: String): String {
        val lowerName = appName.lowercase()
        val lowerPkg = packageName.lowercase()

        if (lowerName.contains("bank") || lowerName.contains("pay") || lowerPkg.contains("bank") || lowerPkg.contains("finance")) {
            return "Banking"
        }

        val socialKeywords = listOf("whatsapp", "instagram", "facebook", "twitter", "snapchat", "telegram", "tiktok", "discord", "social", "messenger")
        if (socialKeywords.any { lowerName.contains(it) || lowerPkg.contains(it) }) {
            return "Social"
        }
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
            if (appInfo.category == ApplicationInfo.CATEGORY_SOCIAL) return "Social"
        }

        val mediaKeywords = listOf("youtube", "netflix", "spotify", "gallery", "photo", "camera", "video", "music", "media", "player")
        if (mediaKeywords.any { lowerName.contains(it) || lowerPkg.contains(it) }) {
            return "Media"
        }
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
            val cat = appInfo.category
            if (cat == ApplicationInfo.CATEGORY_VIDEO || cat == ApplicationInfo.CATEGORY_AUDIO || cat == ApplicationInfo.CATEGORY_IMAGE || cat == ApplicationInfo.CATEGORY_GAME) {
                return "Media"
            }
        }

        return "Other"
    }

    suspend fun loadApps(context: Context, forceRefresh: Boolean = false) {
        if (!forceRefresh && _installedApps.value != null) return
        
        withContext(Dispatchers.IO) {
            val pm = context.packageManager
            val packages = pm.getInstalledApplications(PackageManager.GET_META_DATA)
            
            val apps = packages.filter { 
                pm.getLaunchIntentForPackage(it.packageName) != null 
            }.map { appInfo ->
                val appName = pm.getApplicationLabel(appInfo).toString()
                val pkgName = appInfo.packageName
                val isCritical = CRITICAL_APPS.contains(pkgName)
                InstalledApp(
                    packageName = pkgName,
                    appName = appName,
                    category = getAppCategory(appInfo, pm, appName, pkgName),
                    isCritical = isCritical
                )
            }.sortedBy { it.appName }
            
            _installedApps.value = apps
        }
    }
}

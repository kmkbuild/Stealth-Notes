package com.stealthnotes.data.repository

import com.stealthnotes.data.local.dao.HiddenAppDao
import com.stealthnotes.data.local.entity.HiddenAppEntity
import kotlinx.coroutines.flow.Flow

class VaultRepository(private val hiddenAppDao: HiddenAppDao) {

    val hiddenApps: Flow<List<HiddenAppEntity>> = hiddenAppDao.getAllHiddenApps()
    val hiddenPackageNames: Flow<List<String>> = hiddenAppDao.getHiddenPackageNames()

    suspend fun getHiddenPackageNamesSync(): List<String> {
        return hiddenAppDao.getHiddenPackageNamesSync()
    }

    suspend fun addHiddenApp(app: HiddenAppEntity) {
        hiddenAppDao.insertHiddenApp(app)
    }

    suspend fun addHiddenApps(apps: List<HiddenAppEntity>) {
        hiddenAppDao.insertHiddenApps(apps)
    }

    suspend fun removeHiddenApp(packageName: String) {
        hiddenAppDao.deleteByPackageName(packageName)
    }

    suspend fun isAppHidden(packageName: String): Boolean {
        return hiddenAppDao.isAppHidden(packageName)
    }

    suspend fun clearAllHiddenApps() {
        hiddenAppDao.deleteAllHiddenApps()
    }
}

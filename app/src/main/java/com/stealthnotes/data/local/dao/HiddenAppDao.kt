package com.stealthnotes.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.stealthnotes.data.local.entity.HiddenAppEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface HiddenAppDao {
    @Query("SELECT * FROM hidden_apps ORDER BY appName ASC")
    fun getAllHiddenApps(): Flow<List<HiddenAppEntity>>

    @Query("SELECT packageName FROM hidden_apps")
    fun getHiddenPackageNames(): Flow<List<String>>

    @Query("SELECT packageName FROM hidden_apps")
    suspend fun getHiddenPackageNamesSync(): List<String>

    @Query("SELECT EXISTS(SELECT 1 FROM hidden_apps WHERE packageName = :pkg)")
    suspend fun isAppHidden(pkg: String): Boolean

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHiddenApp(app: HiddenAppEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHiddenApps(apps: List<HiddenAppEntity>)

    @Delete
    suspend fun deleteHiddenApp(app: HiddenAppEntity)

    @Query("DELETE FROM hidden_apps WHERE packageName = :pkg")
    suspend fun deleteByPackageName(pkg: String)

    @Query("DELETE FROM hidden_apps")
    suspend fun deleteAllHiddenApps()
}

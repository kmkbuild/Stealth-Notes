package com.stealthnotes.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

import androidx.datastore.preferences.core.booleanPreferencesKey

private val Context.appDataStore: DataStore<Preferences> by preferencesDataStore(name = "app_prefs")

class AppPreferences(private val context: Context) {

    private val THEME        = intPreferencesKey("THEME")      // 0=System, 1=Light, 2=Dark
    private val TEXT_SIZE    = intPreferencesKey("TEXT_SIZE")  // 0=Small,  1=Medium, 2=Large
    private val SORT_ORDER   = intPreferencesKey("SORT_ORDER") // 0=Date Modified, 1=Title, 2=Date Created
    private val PREVIEW_LEN  = intPreferencesKey("PREVIEW_LEN") // 0=Short, 1=Medium, 2=Full
    private val SHOW_CREATED = booleanPreferencesKey("SHOW_CREATED")
    private val SHOW_MODIFIED = booleanPreferencesKey("SHOW_MODIFIED")

    val themeFlow:        Flow<Int>     = context.appDataStore.data.map { it[THEME]         ?: 1 } // Default to Light (1)
    val textSizeFlow:     Flow<Int>     = context.appDataStore.data.map { it[TEXT_SIZE]     ?: 1 }
    val sortOrderFlow:    Flow<Int>     = context.appDataStore.data.map { it[SORT_ORDER]    ?: 0 }
    val previewLenFlow:   Flow<Int>     = context.appDataStore.data.map { it[PREVIEW_LEN]  ?: 1 }
    val showCreatedFlow:  Flow<Boolean> = context.appDataStore.data.map { it[SHOW_CREATED]  ?: false }
    val showModifiedFlow: Flow<Boolean> = context.appDataStore.data.map { it[SHOW_MODIFIED] ?: false } // Default to false

    suspend fun setTheme(theme: Int)         { context.appDataStore.edit { it[THEME]        = theme } }
    suspend fun setTextSize(size: Int)       { context.appDataStore.edit { it[TEXT_SIZE]    = size  } }
    suspend fun setSortOrder(order: Int)     { context.appDataStore.edit { it[SORT_ORDER]   = order } }
    suspend fun setPreviewLen(len: Int)      { context.appDataStore.edit { it[PREVIEW_LEN]  = len   } }
    suspend fun setShowCreated(v: Boolean)   { context.appDataStore.edit { it[SHOW_CREATED]  = v    } }
    suspend fun setShowModified(v: Boolean)  { context.appDataStore.edit { it[SHOW_MODIFIED] = v    } }
}

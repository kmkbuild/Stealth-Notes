package com.stealthnotes.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.stealthnotes.util.CryptoUtils
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "security_prefs")

class SecurityPreferences(private val context: Context) {

    private val PASSWORD_HASH = stringPreferencesKey("PASSWORD_HASH")
    private val RECOVERY_PIN_HASH = stringPreferencesKey("RECOVERY_PIN_HASH")
    private val RECOVERY_QUESTIONS_HASH = stringPreferencesKey("RECOVERY_QUESTIONS_HASH")
    private val RECOVERY_QUESTION_INDICES = stringPreferencesKey("RECOVERY_QUESTION_INDICES")

    private val IS_VAULT_SETUP = booleanPreferencesKey("IS_VAULT_SETUP")
    private val IS_NOTES_LOCK_ENABLED = booleanPreferencesKey("IS_NOTES_LOCK_ENABLED")
    private val AUTO_LOCK_TIMEOUT = longPreferencesKey("AUTO_LOCK_TIMEOUT")
    private val LAST_ACTIVE_TIME = longPreferencesKey("LAST_ACTIVE_TIME")
    private val IS_FIRST_LAUNCH = booleanPreferencesKey("IS_FIRST_LAUNCH")
    private val IS_BIOMETRIC_ENABLED = booleanPreferencesKey("IS_BIOMETRIC_ENABLED")

    val isVaultSetupFlow: Flow<Boolean> = context.dataStore.data.map { prefs -> prefs[IS_VAULT_SETUP] ?: false }
    val isNotesLockEnabledFlow: Flow<Boolean> = context.dataStore.data.map { prefs -> prefs[IS_NOTES_LOCK_ENABLED] ?: false }
    val autoLockTimeoutFlow: Flow<Long> = context.dataStore.data.map { prefs -> prefs[AUTO_LOCK_TIMEOUT] ?: 0L }
    val isBiometricEnabledFlow: Flow<Boolean> = context.dataStore.data.map { prefs -> prefs[IS_BIOMETRIC_ENABLED] ?: false }
    
    val hasRecoveryPinFlow: Flow<Boolean> = context.dataStore.data.map { prefs -> !prefs[RECOVERY_PIN_HASH].isNullOrEmpty() }
    val hasRecoveryQuestionsFlow: Flow<Boolean> = context.dataStore.data.map { prefs -> !prefs[RECOVERY_QUESTIONS_HASH].isNullOrEmpty() }
    val recoveryQuestionIndicesFlow: Flow<List<Int>> = context.dataStore.data.map { prefs -> 
        (prefs[RECOVERY_QUESTION_INDICES] ?: "").split(",").mapNotNull { it.toIntOrNull() } 
    }

    suspend fun setPassword(pin: String) {
        val hash = CryptoUtils.hashPassword(pin)
        context.dataStore.edit { prefs -> prefs[PASSWORD_HASH] = hash }
    }

    suspend fun verifyPassword(pin: String): Boolean {
        val hash = context.dataStore.data.first()[PASSWORD_HASH] ?: return false
        return CryptoUtils.verifyHash(pin, hash)
    }

    suspend fun setRecoveryPin(pin: String) {
        val hash = CryptoUtils.hashPassword(pin)
        context.dataStore.edit { prefs -> prefs[RECOVERY_PIN_HASH] = hash }
    }

    suspend fun verifyRecoveryPin(pin: String): Boolean {
        val hash = context.dataStore.data.first()[RECOVERY_PIN_HASH] ?: return false
        return CryptoUtils.verifyHash(pin, hash)
    }

    suspend fun setRecoveryQuestions(indices: String, answersHashInput: String) {
        val hash = CryptoUtils.hashPassword(answersHashInput)
        context.dataStore.edit { prefs ->
            prefs[RECOVERY_QUESTION_INDICES] = indices
            prefs[RECOVERY_QUESTIONS_HASH] = hash
        }
    }

    suspend fun getRecoveryQuestionIndices(): String {
        return context.dataStore.data.first()[RECOVERY_QUESTION_INDICES] ?: ""
    }

    suspend fun verifyRecoveryQuestions(answersHashInput: String): Boolean {
        val hash = context.dataStore.data.first()[RECOVERY_QUESTIONS_HASH] ?: return false
        return CryptoUtils.verifyHash(answersHashInput, hash)
    }

    suspend fun setVaultSetupComplete() {
        context.dataStore.edit { prefs -> prefs[IS_VAULT_SETUP] = true }
    }

    suspend fun isVaultSetup(): Boolean {
        return context.dataStore.data.first()[IS_VAULT_SETUP] ?: false
    }

    suspend fun setNotesLockEnabled(enabled: Boolean) {
        context.dataStore.edit { prefs -> prefs[IS_NOTES_LOCK_ENABLED] = enabled }
    }

    suspend fun isNotesLockEnabled(): Boolean {
         return context.dataStore.data.first()[IS_NOTES_LOCK_ENABLED] ?: false
    }

    suspend fun setAutoLockTimeout(timeout: Long) {
        context.dataStore.edit { prefs -> prefs[AUTO_LOCK_TIMEOUT] = timeout }
    }

    suspend fun getAutoLockTimeout(): Long {
        return context.dataStore.data.first()[AUTO_LOCK_TIMEOUT] ?: 0L
    }

    suspend fun setLastActiveTime(time: Long) {
        context.dataStore.edit { prefs -> prefs[LAST_ACTIVE_TIME] = time }
    }

    suspend fun getLastActiveTime(): Long {
        return context.dataStore.data.first()[LAST_ACTIVE_TIME] ?: 0L
    }
    
    suspend fun isFirstLaunch(): Boolean {
        return context.dataStore.data.first()[IS_FIRST_LAUNCH] ?: true
    }
    
    suspend fun setFirstLaunchComplete() {
        context.dataStore.edit { prefs -> prefs[IS_FIRST_LAUNCH] = false }
    }
    
    suspend fun setBiometricEnabled(enabled: Boolean) {
        context.dataStore.edit { prefs -> prefs[IS_BIOMETRIC_ENABLED] = enabled }
    }
    
    suspend fun isBiometricEnabled(): Boolean {
        return context.dataStore.data.first()[IS_BIOMETRIC_ENABLED] ?: false
    }

    // Recovery Lockout
    private val RECOVERY_LOCKOUT_TIME = longPreferencesKey("RECOVERY_LOCKOUT_TIME")
    private val RECOVERY_ATTEMPTS = intPreferencesKey("RECOVERY_ATTEMPTS")

    val recoveryLockoutTimeFlow: Flow<Long> = context.dataStore.data.map { prefs -> prefs[RECOVERY_LOCKOUT_TIME] ?: 0L }
    val recoveryAttemptsFlow: Flow<Int> = context.dataStore.data.map { prefs -> prefs[RECOVERY_ATTEMPTS] ?: 0 }

    suspend fun incrementRecoveryAttempts(): Int {
        var attempts = 0
        context.dataStore.edit { prefs ->
            attempts = (prefs[RECOVERY_ATTEMPTS] ?: 0) + 1
            prefs[RECOVERY_ATTEMPTS] = attempts
        }
        return attempts
    }

    suspend fun setRecoveryLockoutTime(time: Long) {
        context.dataStore.edit { prefs -> prefs[RECOVERY_LOCKOUT_TIME] = time }
    }

    suspend fun clearRecoveryAttempts() {
        context.dataStore.edit { prefs ->
            prefs[RECOVERY_ATTEMPTS] = 0
            prefs[RECOVERY_LOCKOUT_TIME] = 0L
        }
    }

    suspend fun clearAll() {
        context.dataStore.edit { prefs -> prefs.clear() }
    }
}

package com.stealthnotes.ui.screens.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.stealthnotes.StealthNotesApp
import com.stealthnotes.data.preferences.SecurityPreferences
import com.stealthnotes.data.repository.VaultRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class SettingsUiState(
    val isNotesLockEnabled: Boolean = false, // Represents Protected Apps Authentication enabled/disabled in new UI
    val autoLockTimeout: Long = 0L,
    val hiddenAppsCount: Int = 0,
    val isVaultSetup: Boolean = false,
    val isBiometricEnabled: Boolean = false,
    val hasRecoveryPin: Boolean = false,
    val hasRecoveryQuestions: Boolean = false
) {
    val hasRecoveryData get() = hasRecoveryPin || hasRecoveryQuestions
}

class SettingsViewModel(
    private val securityPreferences: SecurityPreferences,
    private val vaultRepository: VaultRepository
) : ViewModel() {

    val uiState: StateFlow<SettingsUiState> = combine(
        securityPreferences.isNotesLockEnabledFlow,
        securityPreferences.autoLockTimeoutFlow,
        vaultRepository.hiddenApps,
        securityPreferences.isVaultSetupFlow,
        securityPreferences.isBiometricEnabledFlow,
        securityPreferences.hasRecoveryPinFlow,
        securityPreferences.hasRecoveryQuestionsFlow
    ) { values ->
        SettingsUiState(
            isNotesLockEnabled = values[0] as Boolean,
            autoLockTimeout = values[1] as Long,
            hiddenAppsCount = (values[2] as List<*>).size,
            isVaultSetup = values[3] as Boolean,
            isBiometricEnabled = values[4] as Boolean,
            hasRecoveryPin = values[5] as Boolean,
            hasRecoveryQuestions = values[6] as Boolean
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), SettingsUiState())

    fun toggleNotesLock(enabled: Boolean) {
        viewModelScope.launch {
            securityPreferences.setNotesLockEnabled(enabled)
        }
    }

    fun setAutoLockTimeout(timeout: Long) {
        viewModelScope.launch {
            securityPreferences.setAutoLockTimeout(timeout)
        }
    }
    
    fun setBiometricEnabled(enabled: Boolean) {
        viewModelScope.launch {
            securityPreferences.setBiometricEnabled(enabled)
        }
    }



    suspend fun verifyPassword(pin: String): Boolean {
        return securityPreferences.verifyPassword(pin)
    }
    

    
    fun changePassword(pin: String) {
        viewModelScope.launch {
            securityPreferences.setPassword(pin)
        }
    }

    fun resetVault() {
        viewModelScope.launch {
            vaultRepository.clearAllHiddenApps()
            securityPreferences.clearAll()
        }
    }

    fun deleteAllHiddenApps() {
        viewModelScope.launch {
            vaultRepository.clearAllHiddenApps()
        }
    }

    fun factoryReset() {
        viewModelScope.launch {
            vaultRepository.clearAllHiddenApps()
            securityPreferences.clearAll()
        }
    }
}

class SettingsViewModelFactory : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (!modelClass.isAssignableFrom(SettingsViewModel::class.java)) {
            throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        }
        @Suppress("UNCHECKED_CAST")
        return SettingsViewModel(
            StealthNotesApp.securityPreferences,
            StealthNotesApp.vaultRepository
        ) as T
    }
}

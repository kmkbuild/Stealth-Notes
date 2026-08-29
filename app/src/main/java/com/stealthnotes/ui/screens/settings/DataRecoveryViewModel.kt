package com.stealthnotes.ui.screens.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.stealthnotes.StealthNotesApp
import com.stealthnotes.data.preferences.SecurityPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class DataRecoveryUiState(
    val isVerified: Boolean = false,
    val isSuccess: Boolean = false,
    val error: String? = null,
    val isLockedOut: Boolean = false,
    val lockoutRemainingMins: Int = 0,
    val hasRecoveryPin: Boolean = false,
    val hasRecoveryQuestions: Boolean = false,
    val activeMethod: Int = 0, // 0 = PIN, 1 = Questions
    val questionIndices: List<Int> = emptyList()
)

class DataRecoveryViewModel(
    private val securityPreferences: SecurityPreferences
) : ViewModel() {

    private val _uiState = MutableStateFlow(DataRecoveryUiState())
    val uiState: StateFlow<DataRecoveryUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            securityPreferences.hasRecoveryPinFlow.collect { hasPin ->
                _uiState.update { it.copy(hasRecoveryPin = hasPin, activeMethod = if (hasPin) 0 else 1) }
            }
        }
        viewModelScope.launch {
            securityPreferences.hasRecoveryQuestionsFlow.collect { hasQuestions ->
                _uiState.update { 
                    it.copy(
                        hasRecoveryQuestions = hasQuestions,
                        activeMethod = if (it.hasRecoveryPin) 0 else if (hasQuestions) 1 else 0
                    )
                }
            }
        }
        viewModelScope.launch {
            securityPreferences.recoveryQuestionIndicesFlow.collect { indices ->
                _uiState.update { it.copy(questionIndices = indices) }
            }
        }
        viewModelScope.launch {
            securityPreferences.recoveryLockoutTimeFlow.collect { lockoutTime ->
                val now = System.currentTimeMillis()
                if (lockoutTime > now) {
                    val remaining = ((lockoutTime - now) / 60000).toInt() + 1
                    _uiState.update { it.copy(isLockedOut = true, lockoutRemainingMins = remaining) }
                } else {
                    _uiState.update { it.copy(isLockedOut = false, lockoutRemainingMins = 0) }
                }
            }
        }
    }

    fun setActiveMethod(method: Int) {
        _uiState.update { it.copy(activeMethod = method, error = null) }
    }

    fun verifyIdentity(input: String) {
        if (_uiState.value.isLockedOut) return
        
        viewModelScope.launch {
            val processedInput = if (_uiState.value.activeMethod == 1) input.trim().lowercase() else input
            
            // Assuming SecurityPreferences has verifyRecoveryPin and verifyRecoveryQuestions
            val isValid = if (_uiState.value.activeMethod == 0) {
                securityPreferences.verifyRecoveryPin(processedInput)
            } else {
                securityPreferences.verifyRecoveryQuestions(processedInput)
            }

            if (isValid) {
                securityPreferences.clearRecoveryAttempts()
                _uiState.update { it.copy(isVerified = true, error = null) }
            } else {
                val attempts = securityPreferences.incrementRecoveryAttempts()
                if (attempts >= 5) {
                    val lockoutTime = System.currentTimeMillis() + (15 * 60 * 1000) // 15 mins
                    securityPreferences.setRecoveryLockoutTime(lockoutTime)
                } else {
                    _uiState.update { it.copy(error = "Incorrect answer. ${5 - attempts} attempts remaining.") }
                }
            }
        }
    }

    fun updateVaultPassword(newPin: String) {
        viewModelScope.launch {
            securityPreferences.setPassword(newPin)
            _uiState.update { it.copy(isSuccess = true) }
        }
    }

    fun clearError() {
        _uiState.update { it.copy(error = null) }
    }
}

class DataRecoveryViewModelFactory : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (!modelClass.isAssignableFrom(DataRecoveryViewModel::class.java)) {
            throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        }
        @Suppress("UNCHECKED_CAST")
        return DataRecoveryViewModel(StealthNotesApp.securityPreferences) as T
    }
}

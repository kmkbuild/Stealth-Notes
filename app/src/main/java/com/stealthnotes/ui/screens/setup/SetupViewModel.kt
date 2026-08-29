package com.stealthnotes.ui.screens.setup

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

val RECOVERY_QUESTIONS = listOf(
    "What nickname did your family use for you growing up?",
    "What was the first school you attended?",
    "What was your favorite subject in school?",
    "What was the name of your first teacher?",
    "What city were you born in?",
    "What was the name of your childhood best friend?"
)

data class SetupUiState(
    val recoveryPin: String = "",
    val questionIndex: Int = -1,
    val questionAnswer: String = "",
    val isComplete: Boolean = false
) {
    // True if at least one method is fully configured
    val isPinValid get() = recoveryPin.length >= 6 && recoveryPin.all { it.isDigit() }
    val isQuestionsValid get() = questionIndex != -1 && questionAnswer.isNotBlank()
    val canProceed get() = isPinValid || isQuestionsValid
}

class SetupViewModel(
    private val securityPreferences: SecurityPreferences
) : ViewModel() {

    private val _uiState = MutableStateFlow(SetupUiState())
    val uiState: StateFlow<SetupUiState> = _uiState.asStateFlow()

    fun setRecoveryPin(pin: String) {
        _uiState.update { it.copy(recoveryPin = pin.filter { char -> char.isDigit() }) }
    }

    fun setQuestionSelection(questionId: Int) {
        _uiState.update { state ->
            state.copy(questionIndex = questionId)
        }
    }

    fun setQuestionAnswer(answer: String) {
        _uiState.update { state ->
            state.copy(questionAnswer = answer)
        }
    }

    fun completeSetup(pin: String, onDone: () -> Unit) {
        viewModelScope.launch {
            val state = _uiState.value
            if (pin.isNotBlank() && state.canProceed) {
                securityPreferences.setPassword(pin)
                
                if (state.isPinValid) {
                    securityPreferences.setRecoveryPin(state.recoveryPin)
                }
                
                if (state.isQuestionsValid) {
                    val indicesString = state.questionIndex.toString()
                    val answersString = state.questionAnswer.trim().lowercase()
                    securityPreferences.setRecoveryQuestions(indicesString, answersString)
                }
                
                securityPreferences.setVaultSetupComplete()
                _uiState.update { it.copy(isComplete = true) }
                onDone()
            }
        }
    }
}

class SetupViewModelFactory : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (!modelClass.isAssignableFrom(SetupViewModel::class.java)) {
            throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        }
        @Suppress("UNCHECKED_CAST")
        return SetupViewModel(StealthNotesApp.securityPreferences) as T
    }
}

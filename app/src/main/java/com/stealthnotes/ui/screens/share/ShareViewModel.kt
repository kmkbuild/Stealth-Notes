package com.stealthnotes.ui.screens.share

import android.content.Context
import android.content.IntentSender
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.stealthnotes.StealthNotesApp
import com.stealthnotes.util.MediaVaultManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ShareUiState(
    val isProcessing: Boolean = false,
    val progressMessage: String = "",
    val deleteIntentSender: IntentSender? = null,
    val isComplete: Boolean = false,
    val error: String? = null
)

class ShareViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(ShareUiState())
    val uiState: StateFlow<ShareUiState> = _uiState.asStateFlow()

    fun processSharedUris(context: Context, uris: List<Uri>) {
        if (_uiState.value.isProcessing) return
        
        viewModelScope.launch {
            _uiState.update { it.copy(isProcessing = true, progressMessage = "Securing ${uris.size} items...", error = null) }
            try {
                val intentSender = MediaVaultManager.hideMedia(context, uris, StealthNotesApp.database)
                if (intentSender != null) {
                    _uiState.update { it.copy(isProcessing = false, deleteIntentSender = intentSender) }
                } else {
                    _uiState.update { it.copy(isProcessing = false, isComplete = true) }
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(isProcessing = false, error = e.localizedMessage ?: "Failed to process files") }
            }
        }
    }

    fun onDeletionComplete() {
        _uiState.update { it.copy(isComplete = true, deleteIntentSender = null) }
    }
}

class ShareViewModelFactory : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (!modelClass.isAssignableFrom(ShareViewModel::class.java)) {
            throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        }
        @Suppress("UNCHECKED_CAST")
        return ShareViewModel() as T
    }
}

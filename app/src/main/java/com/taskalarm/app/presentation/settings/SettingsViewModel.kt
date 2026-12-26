package com.taskalarm.app.presentation.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.taskalarm.app.data.remote.SupabaseClient
import com.taskalarm.app.data.repository.AlarmRepository
import io.github.jan.supabase.auth.auth
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

// ViewModel for managing settings actions like logout and clearing cache
class SettingsViewModel(
    private val repository: AlarmRepository
) : ViewModel() {

    private val _state = MutableStateFlow(SettingsUiState())
    val state: StateFlow<SettingsUiState> = _state.asStateFlow()

    // Sign out user account
    fun logout(onLoggedOut: () -> Unit) {
        viewModelScope.launch {
            try {
                SupabaseClient.client.auth.signOut()
                onLoggedOut()
            } catch (e: Exception) {
                _state.value = _state.value.copy(message = "Logout failed")
            }
        }
    }

    // Clear local Room database alarms cache
    fun clearLocalCache() {
        viewModelScope.launch {
            try {
                repository.clearLocalCache()
                _state.value = _state.value.copy(message = "Local cache cleared")
            } catch (e: Exception) {
                _state.value = _state.value.copy(message = "Failed to clear cache")
            }
        }
    }

    // Clear feedback message after displaying snackbar
    fun clearMessage() {
        _state.value = _state.value.copy(message = null)
    }
}

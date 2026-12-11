package com.taskalarm.app.presentation.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.taskalarm.app.data.repository.AlarmRepository
import com.taskalarm.app.data.remote.SupabaseClient
import io.github.jan.supabase.auth.auth
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class SettingsViewModel(
    private val repository: AlarmRepository
) : ViewModel() {

    private val _state =
        MutableStateFlow(SettingsUiState())

    val state: StateFlow<SettingsUiState> =
        _state.asStateFlow()

    fun logout(
        onLoggedOut: () -> Unit
    ) {

        viewModelScope.launch {

            try {

                SupabaseClient.client
                    .auth
                    .signOut()

                onLoggedOut()

            } catch (e: Exception) {

                _state.update {

                    it.copy(
                        message =
                            "Logout failed"
                    )
                }
            }
        }
    }

    fun clearLocalCache() {

        viewModelScope.launch {

            try {

                repository.clearLocalCache()

                _state.update {

                    it.copy(
                        message =
                            "Local cache cleared"
                    )
                }

            } catch (e: Exception) {

                _state.update {

                    it.copy(
                        message =
                            "Failed to clear cache"
                    )
                }
            }
        }
    }

    fun clearMessage() {

        _state.update {

            it.copy(message = null)
        }
    }
}
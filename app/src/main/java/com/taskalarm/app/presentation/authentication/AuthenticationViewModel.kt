package com.taskalarm.app.presentation.authentication

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.taskalarm.app.data.remote.SupabaseClient
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.providers.builtin.Email
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class AuthViewModel : ViewModel() {

    private val _state = MutableStateFlow(AuthState())
    val state: StateFlow<AuthState> = _state.asStateFlow()

    fun updateEmail(value: String) {
        _state.update {
            it.copy(email = value)
        }
    }

    fun updatePassword(value: String) {
        _state.update {
            it.copy(password = value)
        }
    }

    fun switchAuthType() {

        _state.update {

            it.copy(
                authType =
                    if (it.authType == AuthType.SignIn)
                        AuthType.SignUp
                    else
                        AuthType.SignIn,
                error = null
            )
        }
    }

    fun authenticate(
        onSuccess: () -> Unit
    ) {

        val currentState = _state.value

        if (!currentState.buttonEnabled) return

        viewModelScope.launch {

            _state.update {
                it.copy(loading = true)
            }

            try {

                when (currentState.authType) {

                    AuthType.SignIn -> signIn(currentState)

                    AuthType.SignUp -> signUp(currentState)
                }

                _state.update {
                    it.copy(loading = false)
                }

                onSuccess()

            } catch (e: Exception) {

                _state.update {
                    it.copy(
                        loading = false,
                        error = e.message ?: "Something went wrong"
                    )
                }
            }
        }
    }

    private suspend fun signIn(state: AuthState) {

        SupabaseClient.client.auth.signInWith(Email) {
            email = state.email
            password = state.password
        }
    }

    private suspend fun signUp(state: AuthState) {

        SupabaseClient.client.auth.signUpWith(Email) {
            email = state.email
            password = state.password
        }
    }

    fun clearError() {

        _state.update {
            it.copy(error = null)
        }
    }

    fun logout(
        onLogout: () -> Unit
    ) {

        viewModelScope.launch {

            SupabaseClient.client.auth.signOut()

            onLogout()
        }
    }
}
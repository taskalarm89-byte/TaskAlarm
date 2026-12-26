package com.taskalarm.app.presentation.authentication

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.taskalarm.app.data.remote.SupabaseClient
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.providers.builtin.Email
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

// ViewModel for handling user sign-in and sign-up logic
class AuthViewModel : ViewModel() {

    private val _state = MutableStateFlow(AuthState())
    val state: StateFlow<AuthState> = _state.asStateFlow()

    // Update email text field value
    fun updateEmail(value: String) {
        _state.value = _state.value.copy(email = value)
    }

    // Update password text field value
    fun updatePassword(value: String) {
        _state.value = _state.value.copy(password = value)
    }

    // Toggle between Sign In and Sign Up mode
    fun switchAuthType() {
        val currentType = _state.value.authType
        val newType = if (currentType == AuthType.SignIn) AuthType.SignUp else AuthType.SignIn
        _state.value = _state.value.copy(authType = newType, error = null)
    }

    // Authenticate user via Supabase
    fun authenticate(onSuccess: () -> Unit) {
        val currentState = _state.value
        if (!currentState.buttonEnabled) return

        viewModelScope.launch {
            _state.value = _state.value.copy(loading = true)
            try {
                if (currentState.authType == AuthType.SignIn) {
                    signIn(currentState)
                } else {
                    signUp(currentState)
                }
                _state.value = _state.value.copy(loading = false)
                onSuccess()
            } catch (e: Exception) {
                val errorMessage = e.message ?: "Authentication failed. Please try again."
                _state.value = _state.value.copy(loading = false, error = errorMessage)
            }
        }
    }

    // Helper method to sign in with email/password
    private suspend fun signIn(state: AuthState) {
        SupabaseClient.client.auth.signInWith(Email) {
            email = state.email
            password = state.password
        }
    }

    // Helper method to sign up with email/password
    private suspend fun signUp(state: AuthState) {
        SupabaseClient.client.auth.signUpWith(Email) {
            email = state.email
            password = state.password
        }
    }

    // Clear error message after displaying snackbar
    fun clearError() {
        _state.value = _state.value.copy(error = null)
    }

    // Sign out user
    fun logout(onLogout: () -> Unit) {
        viewModelScope.launch {
            SupabaseClient.client.auth.signOut()
            onLogout()
        }
    }
}

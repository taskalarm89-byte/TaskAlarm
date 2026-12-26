package com.taskalarm.app.presentation.authentication

import android.util.Patterns

// Authentication screen UI state model
data class AuthState(
    val email: String = "",
    val password: String = "",
    val authType: AuthType = AuthType.SignIn,
    val loading: Boolean = false,
    val error: String? = null
) {
    // Check if entered email matches standard email pattern
    val emailValid: Boolean
        get() = Patterns.EMAIL_ADDRESS.matcher(email).matches()

    // Check if password has minimum 6 characters
    val passwordValid: Boolean
        get() = password.length >= 6

    // Enable button only if email and password are valid and not currently loading
    val buttonEnabled: Boolean
        get() = emailValid && passwordValid && !loading
}

// Authentication modes
enum class AuthType {
    SignIn,
    SignUp
}

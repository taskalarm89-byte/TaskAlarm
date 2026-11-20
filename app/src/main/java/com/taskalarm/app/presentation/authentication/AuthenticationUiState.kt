package com.taskalarm.app.presentation.authentication

import android.util.Patterns

data class AuthState(
    val email: String = "",
    val password: String = "",
    val authType: AuthType = AuthType.SignIn,
    val loading: Boolean = false,
    val error: String? = null
) {

    val emailValid: Boolean
        get() = Patterns.EMAIL_ADDRESS.matcher(email).matches()

    val passwordValid: Boolean
        get() = password.length >= 6

    val buttonEnabled: Boolean
        get() = emailValid && passwordValid && !loading
}

enum class AuthType {
    SignIn,
    SignUp
}
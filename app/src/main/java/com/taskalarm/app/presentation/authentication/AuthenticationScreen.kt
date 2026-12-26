package com.taskalarm.app.presentation.authentication

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel

// Screen wrapper binding ViewModel state to AuthContent
@Composable
fun AuthScreen(
    viewModel: AuthViewModel = viewModel(),
    onAuthSuccess: () -> Unit
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    AuthContent(
        state = state,
        onEmailChange = { email -> viewModel.updateEmail(email) },
        onPasswordChange = { password -> viewModel.updatePassword(password) },
        onSubmit = {
            viewModel.authenticate(onAuthSuccess)
        },
        onToggleMode = { viewModel.switchAuthType() },
        onErrorShown = { viewModel.clearError() }
    )
}

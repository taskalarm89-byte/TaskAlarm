package com.taskalarm.app.presentation.authentication

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel

@Composable
fun AuthScreen(
    viewModel: AuthViewModel = viewModel(),
    onAuthSuccess: () -> Unit
) {

    val state by viewModel.state
        .collectAsStateWithLifecycle()

    AuthContent(
        state = state,
        onEmailChange = viewModel::updateEmail,
        onPasswordChange = viewModel::updatePassword,
        onSubmit = {
            viewModel.authenticate(onAuthSuccess)
        },
        onToggleMode = viewModel::switchAuthType,
        onErrorShown = viewModel::clearError
    )
}
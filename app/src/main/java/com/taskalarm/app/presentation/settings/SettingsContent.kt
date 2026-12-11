package com.taskalarm.app.presentation.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun SettingsContent(
    state: SettingsUiState,
    onLogout: () -> Unit,
    onClearCache: () -> Unit,
    onMessageShown: () -> Unit
) {

    val snackbarHostState =
        remember {
            SnackbarHostState()
        }

    LaunchedEffect(state.message) {

        state.message?.let {

            snackbarHostState.showSnackbar(it)

            onMessageShown()
        }
    }

    Scaffold(

        snackbarHost = {

            SnackbarHost(
                hostState =
                    snackbarHostState
            )
        }

    ) { padding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(24.dp),

            verticalArrangement =
                Arrangement.spacedBy(16.dp)
        ) {

            Text(
                text = "Settings",

                style = MaterialTheme
                    .typography
                    .headlineMedium
            )

            Button(
                onClick = onClearCache,

                modifier = Modifier.fillMaxWidth()
            ) {

                Text("Clear Local Alarm Cache")
            }

            Button(
                onClick = onLogout,

                modifier = Modifier.fillMaxWidth()
            ) {

                Text("Logout")
            }
        }
    }
}
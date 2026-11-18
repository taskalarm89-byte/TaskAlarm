package com.taskalarm.app.presentation.splash

import androidx.compose.runtime.*
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@Composable
fun SplashScreen(
    viewModel: SplashViewModel,
    onNavigateToHome: () -> Unit,
    onNavigateToAuth: () -> Unit
) {

    val startDestination by viewModel.startDestination
        .collectAsStateWithLifecycle()

    LaunchedEffect(startDestination) {

        when (startDestination) {

            SplashRoute.Home -> {
                onNavigateToHome()
            }

            SplashRoute.Auth -> {
                onNavigateToAuth()
            }

            null -> Unit
        }
    }

    SplashContent()
}
package com.taskalarm.app.presentation.splash

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle

// Screen wrapper for Splash view model and navigation triggers
@Composable
fun SplashScreen(
    viewModel: SplashViewModel,
    onNavigateToHome: () -> Unit,
    onNavigateToAuth: () -> Unit
) {
    val startDestination by viewModel.startDestination.collectAsStateWithLifecycle()

    // Navigate to Home or Auth once authentication check finishes
    LaunchedEffect(startDestination) {
        if (startDestination == SplashRoute.Home) {
            onNavigateToHome()
        } else if (startDestination == SplashRoute.Auth) {
            onNavigateToAuth()
        }
    }

    SplashContent()
}

package com.taskalarm.app.presentation.splash

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.taskalarm.app.data.remote.SupabaseClient
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.status.SessionStatus
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

// ViewModel for checking user authentication status on startup
class SplashViewModel : ViewModel() {

    private val _startDestination = MutableStateFlow<SplashRoute?>(null)
    val startDestination: StateFlow<SplashRoute?> = _startDestination

    init {
        checkAuthState()
    }

    // Check if user is already signed in
    private fun checkAuthState() {
        viewModelScope.launch {
            SupabaseClient.client.auth.sessionStatus.collect { status ->
                if (status is SessionStatus.Authenticated) {
                    delay(1000L)
                    _startDestination.value = SplashRoute.Home
                } else if (status is SessionStatus.NotAuthenticated) {
                    delay(1000L)
                    _startDestination.value = SplashRoute.Auth
                }
            }
        }
    }
}

// Navigation destination enum for Splash
enum class SplashRoute {
    Home,
    Auth
}

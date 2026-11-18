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

class SplashViewModel : ViewModel() {

    private val _startDestination =
        MutableStateFlow<SplashRoute?>(null)

    val startDestination: StateFlow<SplashRoute?> =
        _startDestination

    init {
        checkAuthState()
    }

    private fun checkAuthState() {

        viewModelScope.launch {

            SupabaseClient.client.auth.sessionStatus.collect { status ->

                when (status) {

                    is SessionStatus.Authenticated -> {

                        delay(SPLASH_DELAY)

                        _startDestination.value = SplashRoute.Home
                    }

                    is SessionStatus.NotAuthenticated -> {

                        delay(SPLASH_DELAY)

                        _startDestination.value = SplashRoute.Auth
                    }

                    else -> Unit
                }
            }
        }
    }

    companion object {
        private const val SPLASH_DELAY = 1000L
    }
}

enum class SplashRoute {
    Home,
    Auth
}
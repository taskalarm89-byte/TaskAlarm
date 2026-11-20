package com.taskalarm.app.navigation

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.taskalarm.app.presentation.authentication.AuthScreen
import com.taskalarm.app.presentation.home.HomeScreen
import com.taskalarm.app.presentation.splash.SplashScreen
import com.taskalarm.app.presentation.splash.SplashViewModel

@Composable
fun TaskAlarmNavGraph() {

    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = SplashRoute
    ) {

        composable<SplashRoute> {

            val splashViewModel: SplashViewModel = viewModel()

            SplashScreen(
                viewModel = splashViewModel,

                onNavigateToHome = {

                    navController.navigate(HomeRoute) {

                        popUpTo<SplashRoute> {
                            inclusive = true
                        }
                    }
                },

                onNavigateToAuth = {

                    navController.navigate(AuthRoute) {

                        popUpTo<SplashRoute> {
                            inclusive = true
                        }
                    }
                }
            )
        }

        composable<AuthRoute> {

            AuthScreen(

                onAuthSuccess = {

                    navController.navigate(HomeRoute) {

                        popUpTo<AuthRoute> {
                            inclusive = true
                        }
                    }
                }
            )
        }

        composable<HomeRoute> {

            HomeScreen()
        }
    }
}
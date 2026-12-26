package com.taskalarm.app.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.taskalarm.app.presentation.alarm.AlarmTaskScreen
import com.taskalarm.app.presentation.authentication.AuthScreen
import com.taskalarm.app.presentation.home.HomeScreen
import com.taskalarm.app.presentation.settings.SettingsScreen
import com.taskalarm.app.presentation.splash.SplashScreen
import com.taskalarm.app.presentation.splash.SplashViewModel
import com.taskalarm.app.presentation.task.TaskScreen

// Navigation Graph defining app screens and transitions
@Composable
fun TaskAlarmNavGraph(
    initialOpenAlarm: Boolean = false,
    openAlarmRequest: Int = 0,
    triggeringAlarmId: Int = -1,
    triggeringRepeatDaily: Boolean = true
) {
    val navController = rememberNavController()

    // Handle alarm trigger navigation dynamically
    LaunchedEffect(openAlarmRequest, triggeringAlarmId, triggeringRepeatDaily) {
        if (openAlarmRequest > 0) {
            val targetRoute = AlarmTaskRoute(
                alarmId = triggeringAlarmId,
                repeatDaily = triggeringRepeatDaily
            )
            navController.navigate(targetRoute) {
                launchSingleTop = true
            }
        }
    }

    // Determine initial screen route
    val startDestination: Any = if (initialOpenAlarm) {
        AlarmTaskRoute(
            alarmId = triggeringAlarmId,
            repeatDaily = triggeringRepeatDaily
        )
    } else {
        SplashRoute
    }

    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        // Splash Screen
        composable<SplashRoute> {
            val splashViewModel: SplashViewModel = viewModel()
            SplashScreen(
                viewModel = splashViewModel,
                onNavigateToHome = {
                    navController.navigate(HomeRoute) {
                        popUpTo<SplashRoute> { inclusive = true }
                    }
                },
                onNavigateToAuth = {
                    navController.navigate(AuthRoute) {
                        popUpTo<SplashRoute> { inclusive = true }
                    }
                }
            )
        }

        // Authentication Screen
        composable<AuthRoute> {
            AuthScreen(
                onAuthSuccess = {
                    navController.navigate(HomeRoute) {
                        popUpTo<AuthRoute> { inclusive = true }
                    }
                }
            )
        }

        // Home Screen
        composable<HomeRoute> {
            HomeScreen(
                onAddAlarm = {
                    navController.navigate(TaskRoute())
                },
                onAlarmClick = { alarmId ->
                    navController.navigate(TaskRoute(alarmId))
                },
                onNavigateToSettings = {
                    navController.navigate(SettingsRoute)
                }
            )
        }

        // Task Create / Edit Screen
        composable<TaskRoute> { backStackEntry ->
            val route = backStackEntry.toRoute<TaskRoute>()
            TaskScreen(
                alarmId = route.alarmId,
                onSaved = {
                    navController.popBackStack()
                }
            )
        }

        // Alarm Ringing Screen
        composable<AlarmTaskRoute> { backStackEntry ->
            val route = backStackEntry.toRoute<AlarmTaskRoute>()
            AlarmTaskScreen(
                alarmId = route.alarmId,
                repeatDaily = route.repeatDaily,
                onCompleted = {
                    navController.navigate(HomeRoute) {
                        popUpTo<AlarmTaskRoute> { inclusive = true }
                    }
                }
            )
        }

        // Settings Screen
        composable<SettingsRoute> {
            SettingsScreen(
                onLoggedOut = {
                    navController.navigate(AuthRoute) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }
    }
}

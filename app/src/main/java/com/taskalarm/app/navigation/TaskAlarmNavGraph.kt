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
import com.taskalarm.app.presentation.splash.SplashScreen
import com.taskalarm.app.presentation.splash.SplashViewModel
import com.taskalarm.app.presentation.task.TaskScreen
import com.taskalarm.app.presentation.settings.SettingsScreen

@Composable
fun TaskAlarmNavGraph(
    initialOpenAlarm: Boolean = false,
    openAlarmRequest: Int = 0,
    triggeringAlarmId: Int = -1,
    triggeringRepeatDaily: Boolean = true
) {

    val navController = rememberNavController()

    LaunchedEffect(openAlarmRequest, triggeringAlarmId, triggeringRepeatDaily) {
        if (openAlarmRequest > 0) {
            navController.navigate(
                AlarmTaskRoute(
                    alarmId = triggeringAlarmId,
                    repeatDaily = triggeringRepeatDaily
                )
            ) {
                launchSingleTop = true
            }
        }
    }

    val alarmStartRoute = AlarmTaskRoute(
        alarmId = triggeringAlarmId,
        repeatDaily = triggeringRepeatDaily
    )

    NavHost(
        navController = navController,

        startDestination =
            if (initialOpenAlarm)
                alarmStartRoute
            else
                SplashRoute
    )  {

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

            HomeScreen(

                onAddAlarm = {

                    navController.navigate(
                        TaskRoute()
                    )
                },

                onAlarmClick = { alarmId ->

                    navController.navigate(
                        TaskRoute(alarmId)
                    )
                },
                
                onNavigateToSettings = {
                    navController.navigate(SettingsRoute)
                }
            )
        }

        composable<TaskRoute> { backStackEntry ->

            val route =
                backStackEntry.toRoute<TaskRoute>()

            TaskScreen(

                alarmId = route.alarmId,

                onSaved = {
                    navController.popBackStack()
                }
            )
        }

        composable<AlarmTaskRoute> { backStackEntry ->

            val route = backStackEntry.toRoute<AlarmTaskRoute>()

            AlarmTaskScreen(
                alarmId = route.alarmId,
                repeatDaily = route.repeatDaily,

                onCompleted = {

                    navController.navigate(
                        HomeRoute
                    ) {

                        popUpTo<AlarmTaskRoute> {
                            inclusive = true
                        }
                    }
                }
            )
        }
        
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
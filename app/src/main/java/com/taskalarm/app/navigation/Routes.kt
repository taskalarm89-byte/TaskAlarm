package com.taskalarm.app.navigation

import kotlinx.serialization.Serializable

// Navigation route definitions for Jetpack Compose Navigation

@Serializable
object SplashRoute

@Serializable
object AuthRoute

@Serializable
object HomeRoute

@Serializable
data class TaskRoute(
    val alarmId: Int? = null
)

@Serializable
data class AlarmTaskRoute(
    val alarmId: Int = -1,
    val repeatDaily: Boolean = true
)

@Serializable
object SettingsRoute

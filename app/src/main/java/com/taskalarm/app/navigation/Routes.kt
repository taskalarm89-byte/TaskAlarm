package com.taskalarm.app.navigation

import kotlinx.serialization.Serializable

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
object AlarmTaskRoute

@Serializable
object SettingsRoute
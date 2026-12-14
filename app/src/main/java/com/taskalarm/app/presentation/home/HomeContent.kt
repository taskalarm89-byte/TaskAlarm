package com.taskalarm.app.presentation.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.taskalarm.app.data.local.AlarmEntity
import com.taskalarm.app.presentation.home.components.AlarmCard
import com.taskalarm.app.presentation.home.components.EmptyHome
import com.taskalarm.app.ui.theme.TaskAlarmTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeContent(
    state: HomeUiState,
    onAddAlarm: () -> Unit = {},
    onAlarmClick: (Int) -> Unit = {},
    onNavigateToSettings: () -> Unit = {},
    onToggleAlarm: (AlarmEntity, Boolean) -> Unit = { _, _ -> }
) {
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "TaskAlarm",
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                },
                actions = {
                    IconButton(onClick = onNavigateToSettings) {
                        Icon(
                            imageVector = Icons.Default.Settings,
                            contentDescription = "Settings",
                            tint = MaterialTheme.colorScheme.onBackground
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = onAddAlarm,
                shape = androidx.compose.foundation.shape.CircleShape,
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                elevation = FloatingActionButtonDefaults.elevation(
                    defaultElevation = 6.dp,
                    pressedElevation = 12.dp
                )
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = null,
                    modifier = Modifier.size(28.dp)
                )
            }
        }
    ) { padding ->
        if (state.alarms.isEmpty()) {
            EmptyHome()
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background),
                contentPadding = PaddingValues(
                    start = 16.dp,
                    end = 16.dp,
                    top = padding.calculateTopPadding() + 8.dp,
                    bottom = padding.calculateBottomPadding() + 88.dp
                ),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(
                    items = state.alarms,
                    key = { it.id }
                ) { alarm ->
                    AlarmCard(
                        alarm = alarm,
                        onClick = { onAlarmClick(alarm.id) },
                        onToggle = { enabled -> onToggleAlarm(alarm, enabled) }
                    )
                }
            }
        }
    }
}

@Preview(name = "Home Light")
@Composable
fun HomePreviewLight() {
    TaskAlarmTheme(darkTheme = false) {
        HomeContent(
            state = HomeUiState(
                alarms = listOf(
                    AlarmEntity(
                        id = 1,
                        hour = 7,
                        minute = 30,
                        repeatDaily = true,
                        taskType = "SHAKE",
                        enabled = true
                    ),
                    AlarmEntity(
                        id = 2,
                        hour = 8,
                        minute = 15,
                        repeatDaily = false,
                        taskType = "MATH",
                        enabled = false
                    ),
                    AlarmEntity(
                        id = 3,
                        hour = 22,
                        minute = 0,
                        repeatDaily = true,
                        taskType = "WALK",
                        enabled = true
                    )
                )
            )
        )
    }
}

@Preview(name = "Home Dark")
@Composable
fun HomePreviewDark() {
    TaskAlarmTheme(darkTheme = true) {
        HomeContent(
            state = HomeUiState(
                alarms = listOf(
                    AlarmEntity(
                        id = 1,
                        hour = 7,
                        minute = 30,
                        repeatDaily = true,
                        taskType = "SHAKE",
                        enabled = true
                    ),
                    AlarmEntity(
                        id = 2,
                        hour = 8,
                        minute = 15,
                        repeatDaily = false,
                        taskType = "MATH",
                        enabled = false
                    )
                )
            )
        )
    }
}

@Preview(name = "Empty Light")
@Composable
fun HomeEmptyPreviewLight() {
    TaskAlarmTheme(darkTheme = false) {
        HomeContent(
            state = HomeUiState(alarms = emptyList())
        )
    }
}
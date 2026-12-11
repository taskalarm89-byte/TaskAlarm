package com.taskalarm.app.presentation.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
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
    onNavigateToSettings: () -> Unit = {}
) {

    Scaffold(

        floatingActionButton = {

            FloatingActionButton(
                onClick = onAddAlarm
            ) {

                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = null
                )
            }
        },
        
        topBar = {
            TopAppBar(
                title = { Text("TaskAlarm") },
                actions = {
                    IconButton(onClick = onNavigateToSettings) {
                        Icon(imageVector = Icons.Default.Settings, contentDescription = "Settings")
                    }
                }
            )
        }

    ) { padding ->

        if (state.alarms.isEmpty()) {

            EmptyHome()

        } else {

            LazyColumn(
                modifier = Modifier.fillMaxSize(),

                contentPadding = PaddingValues(
                    start = 16.dp,
                    end = 16.dp,
                    top = padding.calculateTopPadding(),
                    bottom = 80.dp
                ),

                verticalArrangement =
                    Arrangement.spacedBy(12.dp)
            ) {

                items(state.alarms) { alarm ->

                    AlarmCard(
                        alarm = alarm,

                        onClick = {

                            onAlarmClick(alarm.id)
                        }
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun HomePreview() {

    TaskAlarmTheme {

        HomeContent(
            state = HomeUiState(
                alarms = listOf(

                    AlarmEntity(
                        id = 1,
                        hour = 7,
                        minute = 30,
                        repeatDaily = true,
                        taskType = "SHAKE"
                    ),

                    AlarmEntity(
                        id = 2,
                        hour = 8,
                        minute = 15,
                        repeatDaily = false,
                        taskType = "MATH"
                    )
                )
            )
        )
    }
}
package com.taskalarm.app.presentation.task

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.taskalarm.app.ui.theme.TaskAlarmTheme

@Composable
fun TaskContent(
    state: TaskUiState,
    onHourChange: (String) -> Unit,
    onMinuteChange: (String) -> Unit,
    onRepeatChange: (Boolean) -> Unit,
    onTaskTypeChange: (String) -> Unit,
    onSave: () -> Unit
) {

    Scaffold { padding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(24.dp),

            verticalArrangement =
                Arrangement.spacedBy(16.dp)
        ) {

            Text(
                text = "Alarm Settings",

                style = MaterialTheme
                    .typography
                    .headlineMedium
            )

            OutlinedTextField(
                value = state.hour.toString(),

                onValueChange = onHourChange,

                label = {
                    Text("Hour")
                },

                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = state.minute.toString(),

                onValueChange = onMinuteChange,

                label = {
                    Text("Minute")
                },

                modifier = Modifier.fillMaxWidth()
            )

            Column {

                Text("Repeat Daily")

                Spacer(modifier = Modifier.height(8.dp))

                Switch(
                    checked = state.repeatDaily,

                    onCheckedChange = onRepeatChange
                )
            }

            OutlinedTextField(
                value = state.taskType,

                onValueChange = onTaskTypeChange,

                label = {
                    Text("Task Type")
                },

                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = onSave,

                modifier = Modifier.fillMaxWidth()
            ) {

                Text("Save Alarm")
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun TaskPreview() {

    TaskAlarmTheme {

        TaskContent(
            state = TaskUiState(
                hour = 7,
                minute = 30,
                repeatDaily = true,
                taskType = "SHAKE"
            ),

            onHourChange = {},

            onMinuteChange = {},

            onRepeatChange = {},

            onTaskTypeChange = {},

            onSave = {}
        )
    }
}
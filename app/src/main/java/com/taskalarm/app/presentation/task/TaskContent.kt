package com.taskalarm.app.presentation.task

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.Scaffold
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.taskalarm.app.ui.theme.TaskAlarmTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TaskContent(
    state: TaskUiState,
    onHourChange: (String) -> Unit,
    onMinuteChange: (String) -> Unit,
    onRepeatChange: (Boolean) -> Unit,
    onTaskTypeChange: (String) -> Unit,
    onSave: () -> Unit,
    onDelete: () -> Unit
) {

    var showDeleteDialog by remember {

        mutableStateOf(false)
    }

    var showTimePicker by remember {
        mutableStateOf(false)
    }

    val timePickerState =
        rememberTimePickerState(
            initialHour = state.hour,
            initialMinute = state.minute,
            is24Hour = true
        )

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
                text =
                    if (state.isEditMode)
                        "Edit Alarm"
                    else
                        "Create Alarm",

                style = MaterialTheme
                    .typography
                    .headlineMedium
            )

            Button(
                onClick = {

                    showTimePicker = true
                },

                modifier = Modifier.fillMaxWidth()
            ) {

                Text(
                    text = String.format(
                        "%02d:%02d",
                        state.hour,
                        state.minute
                    )
                )
            }

            if (showTimePicker) {

                AlertDialog(

                    onDismissRequest = {

                        showTimePicker = false
                    },

                    confirmButton = {

                        TextButton(

                            onClick = {

                                onHourChange(
                                    timePickerState.hour.toString()
                                )

                                onMinuteChange(
                                    timePickerState.minute.toString()
                                )

                                showTimePicker = false
                            }
                        ) {

                            Text("OK")
                        }
                    },

                    dismissButton = {

                        TextButton(

                            onClick = {

                                showTimePicker = false
                            }
                        ) {

                            Text("Cancel")
                        }
                    },

                    text = {

                        TimePicker(
                            state = timePickerState
                        )
                    }
                )
            }

            Column {

                Text("Repeat Daily")

                Spacer(
                    modifier = Modifier.height(8.dp)
                )

                Switch(
                    checked = state.repeatDaily,

                    onCheckedChange =
                        onRepeatChange
                )
            }

            OutlinedTextField(
                value = state.taskType,

                onValueChange =
                    onTaskTypeChange,

                label = {
                    Text("Task Type")
                },

                modifier = Modifier.fillMaxWidth()
            )

            Spacer(
                modifier = Modifier.height(8.dp)
            )

            Text(
                text = "Alarm Preview",

                style = MaterialTheme
                    .typography
                    .headlineSmall
            )

            Text(
                text = String.format(
                    "%02d:%02d",
                    state.hour,
                    state.minute
                )
            )

            Text(
                text =
                    if (state.repeatDaily)
                        "Repeats Daily"
                    else
                        "One Time"
            )

            Text(
                text =
                    "Task: ${state.taskType}"
            )

            Spacer(
                modifier = Modifier.height(24.dp)
            )

            Button(
                onClick = onSave,

                modifier = Modifier.fillMaxWidth()
            ) {

                Text(
                    text =
                        if (state.isEditMode)
                            "Update Alarm"
                        else
                            "Save Alarm"
                )
            }

            if (state.isEditMode) {

                Spacer(
                    modifier = Modifier.height(12.dp)
                )

                Button(
                    onClick = {

                        showDeleteDialog = true
                    },

                    modifier = Modifier.fillMaxWidth()
                ) {

                    Text("Delete Alarm")
                }
            }
        }
    }

    if (showDeleteDialog) {

        AlertDialog(

            onDismissRequest = {

                showDeleteDialog = false
            },

            title = {

                Text("Delete Alarm")
            },

            text = {

                Text(
                    "Are you sure you want to delete this alarm?"
                )
            },

            confirmButton = {

                TextButton(

                    onClick = {

                        showDeleteDialog = false

                        onDelete()
                    }
                ) {

                    Text("Delete")
                }
            },

            dismissButton = {

                TextButton(

                    onClick = {

                        showDeleteDialog = false
                    }
                ) {

                    Text("Cancel")
                }
            }
        )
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

            onSave = {},

            onDelete = {}
        )
    }
}
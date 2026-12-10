package com.taskalarm.app.presentation.alarm

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.taskalarm.app.ui.theme.TaskAlarmTheme

@Composable
fun AlarmTaskContent(
    state: AlarmTaskUiState,
    onFakeProgress: () -> Unit,
    onGoHome: () -> Unit
) {

    Scaffold { padding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(24.dp),

            verticalArrangement =
                Arrangement.Center,

            horizontalAlignment =
                Alignment.CenterHorizontally
        ) {

            Text(
                text = "Alarm Ringing",

                style = MaterialTheme
                    .typography
                    .headlineLarge,

                fontWeight = FontWeight.Bold
            )

            Spacer(
                modifier = Modifier.height(16.dp)
            )

            Text(
                text =
                    "Complete the task to stop the alarm"
            )

            Spacer(
                modifier = Modifier.height(32.dp)
            )

            Text(
                text =
                    "Task Type: ${state.taskType}",

                style = MaterialTheme
                    .typography
                    .headlineSmall
            )

            Spacer(
                modifier = Modifier.height(24.dp)
            )

            LinearProgressIndicator(
                progress = { state.progress },

                modifier = Modifier
                    .fillMaxWidth()
            )

            Spacer(
                modifier = Modifier.height(12.dp)
            )

            Text(
                text =
                    "${(state.progress * 100).toInt()}% Completed"
            )

            Spacer(
                modifier = Modifier.height(40.dp)
            )

            if (!state.completed) {

                Button(
                    onClick = onFakeProgress
                ) {

                    Text("Simulate Task")
                }

            } else {

                Text(
                    text = "Task Completed",

                    color = MaterialTheme
                        .colorScheme
                        .primary,

                    style = MaterialTheme
                        .typography
                        .headlineSmall
                )
                
                Spacer(modifier = Modifier.height(16.dp))
                
                Button(onClick = onGoHome) {
                    Text("Go Home")
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun AlarmTaskPreview() {

    TaskAlarmTheme {

        AlarmTaskContent(
            state = AlarmTaskUiState(
                taskType = "SHAKE",
                progress = 0.5f
            ),
            onFakeProgress = {},
            onGoHome = {}
        )
    }
}
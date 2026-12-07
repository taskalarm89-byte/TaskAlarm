package com.taskalarm.app.presentation.home.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.taskalarm.app.data.local.AlarmEntity

@Composable
fun AlarmCard(
    alarm: AlarmEntity,
    onClick: () -> Unit,
    onToggle: (Boolean) -> Unit = {}
) {

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable {
                onClick()
            }
    ) {

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),

            horizontalArrangement =
                Arrangement.SpaceBetween
        ) {

            Column {

                Text(
                    text = String.format(
                        "%02d:%02d",
                        alarm.hour,
                        alarm.minute
                    ),

                    style = MaterialTheme
                        .typography
                        .headlineSmall,

                    fontWeight = FontWeight.Bold
                )

                Text(
                    text =
                        if (alarm.repeatDaily)
                            "Repeats Daily"
                        else
                            "One Time"
                )

                Text(
                    text =
                        "Task: ${alarm.taskType}"
                )
            }

            Switch(
                checked = alarm.enabled,

                onCheckedChange = { enabled ->

                    onToggle(enabled)
                }
            )
        }
    }
}
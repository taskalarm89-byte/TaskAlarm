package com.taskalarm.app.presentation.alarm

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel

@Composable
fun AlarmTaskScreen() {

    val viewModel: AlarmTaskViewModel =
        viewModel()

    val state by viewModel.state
        .collectAsState()

    AlarmTaskContent(
        state = state,

        onFakeProgress = {

            val newProgress =
                state.progress + 0.25f

            if (newProgress >= 1f) {

                viewModel.completeTask()

            } else {

                viewModel.updateProgress(
                    newProgress
                )
            }
        }
    )
}
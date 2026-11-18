package com.taskalarm.app.presentation.splash

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import com.taskalarm.app.ui.theme.TaskAlarmTheme

@Composable
fun SplashContent() {

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.Center
    ) {

        Column(
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Text(
                text = "TaskAlarm",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}

@Preview(name = "Light Mode", showBackground = true)
@Composable
fun SplashPreviewLight() {
    TaskAlarmTheme (darkTheme = false) {
        SplashContent()
    }
}

@Preview(name = "Dark Mode", showBackground = true)
@Composable
fun SplashPreviewDark() {
    TaskAlarmTheme (darkTheme = true) {
        SplashContent()
    }
}
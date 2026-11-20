package com.taskalarm.app.presentation.authentication

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.taskalarm.app.ui.theme.TaskAlarmTheme

@Composable
fun AuthContent(
    state: AuthState,
    onEmailChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onSubmit: () -> Unit,
    onToggleMode: () -> Unit,
    onErrorShown: () -> Unit
) {

    val snackbarHostState =
        remember { SnackbarHostState() }

    LaunchedEffect(state.error) {

        state.error?.let {

            snackbarHostState.showSnackbar(it)

            onErrorShown()
        }
    }

    Scaffold(
        snackbarHost = {
            SnackbarHost(snackbarHostState)
        }
    ) { padding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(24.dp),

            verticalArrangement = Arrangement.Center,

            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Text(
                text = "TaskAlarm",

                style = MaterialTheme.typography.headlineMedium,

                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text =
                    if (state.authType == AuthType.SignIn)
                        "Sign in to continue"
                    else
                        "Create your account"
            )

            Spacer(modifier = Modifier.height(32.dp))

            OutlinedTextField(
                value = state.email,

                onValueChange = onEmailChange,

                label = {
                    Text("Email")
                },

                singleLine = true,

                isError = !state.emailValid,

                modifier = Modifier.fillMaxWidth(),

                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Email,
                    imeAction = ImeAction.Next
                )
            )

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = state.password,

                onValueChange = onPasswordChange,

                label = {
                    Text("Password")
                },

                singleLine = true,

                isError = !state.passwordValid,

                visualTransformation =
                    PasswordVisualTransformation(),

                modifier = Modifier.fillMaxWidth(),

                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Password,
                    imeAction = ImeAction.Done
                )
            )

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = onSubmit,

                enabled = state.buttonEnabled,

                modifier = Modifier.fillMaxWidth()
            ) {

                if (state.loading) {

                    CircularProgressIndicator()

                } else {

                    Text(
                        text =
                            if (state.authType == AuthType.SignIn)
                                "Sign In"
                            else
                                "Register"
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            TextButton(
                onClick = onToggleMode
            ) {

                Text(
                    text =
                        if (state.authType == AuthType.SignIn)
                            "Don't have an account? Register"
                        else
                            "Already have an account? Sign In"
                )
            }
        }
    }
}

@Preview(name = "Sign In Light", showBackground = true)
@Composable
fun SignInPreviewLight() {

    TaskAlarmTheme(darkTheme = false) {

        AuthContent(
            state = AuthState(
                email = "test@test.com",
                password = "123456",
                authType = AuthType.SignIn
            ),
            onEmailChange = {},
            onPasswordChange = {},
            onSubmit = {},
            onToggleMode = {},
            onErrorShown = {}
        )
    }
}

@Preview(name = "Sign In Dark", showBackground = true)
@Composable
fun SignInPreviewDark() {

    TaskAlarmTheme(darkTheme = true) {

        AuthContent(
            state = AuthState(
                email = "test@test.com",
                password = "123456",
                authType = AuthType.SignIn
            ),
            onEmailChange = {},
            onPasswordChange = {},
            onSubmit = {},
            onToggleMode = {},
            onErrorShown = {}
        )
    }
}

@Preview(name = "Sign Up Light", showBackground = true)
@Composable
fun SignUpPreviewLight() {

    TaskAlarmTheme(darkTheme = false) {

        AuthContent(
            state = AuthState(
                email = "",
                password = "",
                authType = AuthType.SignUp
            ),
            onEmailChange = {},
            onPasswordChange = {},
            onSubmit = {},
            onToggleMode = {},
            onErrorShown = {}
        )
    }
}

@Preview(name = "Sign Up Dark", showBackground = true)
@Composable
fun SignUpPreviewDark() {

    TaskAlarmTheme(darkTheme = true) {

        AuthContent(
            state = AuthState(
                email = "",
                password = "",
                authType = AuthType.SignUp
            ),
            onEmailChange = {},
            onPasswordChange = {},
            onSubmit = {},
            onToggleMode = {},
            onErrorShown = {}
        )
    }
}
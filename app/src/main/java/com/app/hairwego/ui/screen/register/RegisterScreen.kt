package com.app.hairwego.ui.screen.register

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.ahmetocak.shoppingapp.presentation.designsystem.components.AuthEnterEmailOtf
import com.ahmetocak.shoppingapp.presentation.designsystem.components.AuthEnterPasswordOtf
import com.app.hairwego.ui.components.AuthBackgroundRegister
import com.app.hairwego.ui.components.AuthEnterUsernameOtf
import com.app.hairwego.ui.components.HairWeGoScaffold
import com.app.hairwego.ui.components.MyButton
import com.app.hairwego.ui.components.WelcomeText
import com.app.hairwego.R
import com.app.hairwego.ViewModelFactory
import com.app.hairwego.ui.components.AuthEnterFullnameOtf
import com.app.hairwego.ui.theme.AccentGold

@Composable
fun RegisterScreen(navController: NavController) {
    val context = LocalContext.current
    val viewModel: RegisterViewModel = viewModel(
        factory = ViewModelFactory(context)
    )

    var fullname by remember { mutableStateOf("") }
    var username by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }

    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(uiState.successMessage) {
        uiState.successMessage?.let {
            Toast.makeText(context, it, Toast.LENGTH_LONG).show()
            navController.navigate("login")
        }
    }

    HairWeGoScaffold(modifier = Modifier) { paddingValues ->
        AuthBackgroundRegister()
        RegisterScreenContent(
            fullname = fullname,
            onFullnameChange = {
                fullname = it
                viewModel.onFullnameChanged(it)
            },
            username = username,
            onUsernameChange = {
                username = it
                viewModel.onUsernameChanged(it)
            },
            email = email,
            onEmailChange = {
                email = it
                viewModel.onEmailChanged(it)
            },
            password = password,
            onPasswordChange = {
                password = it
                viewModel.onPasswordChanged(it)
                viewModel.onConfirmPasswordChanged(password, confirmPassword)
            },
            confirmPassword = confirmPassword,
            onConfirmPasswordChange = {
                confirmPassword = it
                viewModel.onConfirmPasswordChanged(password, it)
            },
            onRegisterClick = {
                viewModel.registerUser(
                    fullname,
                    username,
                    email,
                    password,
                    confirmPassword
                )
            },
            onLoginClick = {
                navController.navigate("login")
            },
            uiState = uiState
        )
    }
}


@Composable
fun RegisterScreenContent(
    fullname: String,
    onFullnameChange: (String) -> Unit,
    username: String,
    onUsernameChange: (String) -> Unit,
    email: String,
    onEmailChange: (String) -> Unit,
    password: String,
    onPasswordChange: (String) -> Unit,
    confirmPassword: String,
    onConfirmPasswordChange: (String) -> Unit,
    onRegisterClick: () -> Unit,
    onLoginClick: () -> Unit,
    uiState: RegisterUiState
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = dimensionResource(id = R.dimen.two_level_margin))
            .padding(bottom = dimensionResource(id = R.dimen.eight_level_margin)),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Bottom
    ) {
        WelcomeText(text = "Register")

        AuthEnterFullnameOtf(
            value = fullname,
            onValueChange = onFullnameChange,
            isError = uiState.fullnameError != null,
            labelText = "Full Name"
        )
        if (uiState.fullnameError != null) {
            Text(
                text = uiState.fullnameError ?: "",
                color = MaterialTheme.colorScheme.error,
                fontSize = 12.sp,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 5.dp)
            )
        }

        AuthEnterUsernameOtf(
            value = username,
            onValueChange = onUsernameChange,
            isError = uiState.usernameError != null,
            labelText = "Username"
        )
        if (uiState.usernameError != null) {
            Text(
                text = uiState.usernameError ?: "",
                color = MaterialTheme.colorScheme.error,
                fontSize = 12.sp,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 5.dp)
            )
        }

        AuthEnterEmailOtf(
            value = email,
            onValueChange = onEmailChange,
            isError = uiState.emailError != null,
            labelText = "Email"
        )

        if (uiState.emailError != null) {
            Text(
                text = uiState.emailError ?: "",
                color = MaterialTheme.colorScheme.error,
                fontSize = 12.sp,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 5.dp)
            )
        }

        AuthEnterPasswordOtf(
            value = password,
            onValueChange = onPasswordChange,
            isError = uiState.passwordError != null,
            labelText = "Password"
        )

        if (uiState.passwordError != null) {
            Text(
                text = uiState.passwordError ?: "",
                color = MaterialTheme.colorScheme.error,
                fontSize = 12.sp,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 5.dp)
            )
        }

        AuthEnterPasswordOtf(
            value = confirmPassword,
            onValueChange = onConfirmPasswordChange,
            isError = uiState.confirmPasswordError != null,
            labelText = "Confirm Password"
        )

        if (uiState.confirmPasswordError != null) {
            Text(
                text = uiState.confirmPasswordError ?: "",
                color = MaterialTheme.colorScheme.error,
                fontSize = 12.sp,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 5.dp)
            )
        }

        MyButton(buttonText = "Register", onClick = onRegisterClick)

        Row(
            modifier = Modifier
                .padding(top = dimensionResource(id = R.dimen.two_level_margin)),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Already have an account?",
                color = MaterialTheme.colorScheme.onBackground
            )
            TextButton(onClick = onLoginClick) {
                Text(
                    text = "Login",
                    color = AccentGold
                )
            }
        }

        if (uiState.isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background.copy(alpha = 0.6f)),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(
                    color = AccentGold
                )
            }
        }
    }
}

@Composable
@Preview(showBackground = true)
fun previewRegister(){
    RegisterScreenContent(
        fullname = "",
        onFullnameChange = {},
        username = "",
        onUsernameChange = {},
        email = "",
        onEmailChange = {},
        password = "",
        onPasswordChange = {},
        confirmPassword = "",
        onConfirmPasswordChange = {},
        onRegisterClick = {},
        onLoginClick = {},
        uiState = RegisterUiState()
    )
}
package com.example.rydopilot.screens

import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.rydopilot.R
import com.example.rydopilot.components.Resource
import com.example.rydopilot.ui.theme.Poppins
import com.example.rydopilot.ui.theme.green
import com.example.rydopilot.viewmodel.LoginViewModel
import kotlinx.coroutines.launch

@Composable
fun LoginScreen(
    viewModel: LoginViewModel = hiltViewModel(),
    onNavigateHome: () -> Unit = {}
) {

    val loginState by viewModel.loginState.collectAsState()

    var driverId by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }

    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()

    // Navigate on login success
    LaunchedEffect(loginState) {
        if (loginState is Resource.Success) {
            onNavigateHome()
        }

        if (loginState is Resource.Error) {
            coroutineScope.launch {
                snackbarHostState.showSnackbar(
                    (loginState as Resource.Error).message ?: "Login failed"
                )
            }
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(padding)
                .padding(16.dp)
        ) {

            Text(
                text = "Welcome back!",
                fontFamily = Poppins,
                fontWeight = FontWeight.Bold,
                fontSize = 26.sp
            )

            Text(
                text = "Login with verified profile to get access.",
                fontFamily = Poppins,
                fontSize = 14.sp,
                color = Color.Gray,
                modifier = Modifier.padding(bottom = 32.dp)
            )

            // DRIVER ID
            Text("Driver ID", fontFamily = Poppins, fontWeight = FontWeight.Medium)

            OutlinedTextField(
                value = driverId,
                onValueChange = { driverId = it },
                label = { Text("Driver ID") },
                leadingIcon = {
                    Icon(
                        painter = painterResource(R.drawable.rydo_userid_ic),
                        contentDescription = ""
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                shape = RoundedCornerShape(8.dp),
                singleLine = true
            )

            // PASSWORD
            Text("Password", fontFamily = Poppins, fontWeight = FontWeight.Medium)

            OutlinedTextField(
                value = password,
                onValueChange = { password = it },
                label = { Text("Password") },
                leadingIcon = {
                    Icon(
                        painter = painterResource(R.drawable.rydo_password_ic),
                        contentDescription = ""
                    )
                },
                trailingIcon = {
                    IconButton(onClick = { passwordVisible = !passwordVisible }) {
                        Icon(
                            painter = painterResource(
                                if (passwordVisible) R.drawable.rydo_visibility_ic
                                else R.drawable.rydo_visibility_off_ic
                            ),
                            contentDescription = ""
                        )
                    }
                },
                visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 24.dp),
                shape = RoundedCornerShape(8.dp),
                singleLine = true
            )

            // SIGN-IN BUTTON
            Button(
                onClick = {
                    if (driverId.isNotBlank() && password.isNotBlank()) {
                        viewModel.login(driverId, password)
                    } else {
                        coroutineScope.launch {
                            snackbarHostState.showSnackbar("Please fill all fields")
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(50),
                colors = ButtonDefaults.buttonColors(green),
                enabled = loginState !is Resource.Loading
            ) {

                if (loginState is Resource.Loading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(24.dp),
                        color = Color.White,
                        strokeWidth = 2.dp
                    )
                } else {
                    Text(
                        text = "Sign in",
                        fontFamily = Poppins,
                        fontSize = 16.sp,
                        color = Color.White
                    )
                }
            }
        }
    }

}

//@Composable
//fun LoginScreen(
//    viewModel: LoginViewModel = hiltViewModel(),
//    onNavigateHome: () -> Unit = {}
//) {
//    val loginState by viewModel.loginState.collectAsState()
//
//    var driverId by remember { mutableStateOf("") }
//    var password by remember { mutableStateOf("") }
//    var passwordVisible by remember { mutableStateOf(false) }
//
//    // Observe login success and navigate when done
//    LaunchedEffect(loginState) {
//        if (loginState is Resource.Success) {
//            onNavigateHome()
//        }
//    }
//
//    Box(
//        modifier = Modifier
//            .fillMaxSize()
//            .statusBarsPadding()
//            .padding(16.dp),
//        contentAlignment = Alignment.Center
//    ) {
//
//        Column(
//            modifier = Modifier.fillMaxWidth(),
//            horizontalAlignment = Alignment.Start
//        ) {
//            // Header
//            Text(
//                text = "Welcome back!",
//                fontFamily = Poppins,
//                fontWeight = FontWeight.Bold,
//                fontSize = 26.sp,
//                color = MaterialTheme.colorScheme.onBackground
//            )
//
//            Text(
//                text = "Login with verified profile to get access.",
//                fontFamily = Poppins,
//                fontWeight = FontWeight.Normal,
//                fontSize = 14.sp,
//                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f),
//                modifier = Modifier.padding(top = 4.dp, bottom = 32.dp)
//            )
//
//            // Driver ID Field
//            Text(
//                text = "Driver ID",
//                fontFamily = Poppins,
//                fontWeight = FontWeight.Medium,
//                fontSize = 14.sp
//            )
//
//            OutlinedTextField(
//                value = driverId,
//                onValueChange = { driverId = it },
//                label = { Text("Driver ID") },
//                leadingIcon = {
//                    Icon(
//                        painter = painterResource(R.drawable.rydo_userid_ic),
//                        contentDescription = "Driver ID Icon"
//                    )
//                },
//                modifier = Modifier
//                    .fillMaxWidth()
//                    .padding(top = 6.dp, bottom = 24.dp),
//                shape = RoundedCornerShape(8.dp),
//                singleLine = true
//            )
//
//            // Password Field
//            Text(
//                text = "Password",
//                fontFamily = Poppins,
//                fontWeight = FontWeight.Medium,
//                fontSize = 14.sp
//            )
//
//            OutlinedTextField(
//                value = password,
//                onValueChange = { password = it },
//                label = { Text("Password") },
//                leadingIcon = {
//                    Icon(
//                        painter = painterResource(R.drawable.rydo_password_ic),
//                        contentDescription = "Password Icon"
//                    )
//                },
//                trailingIcon = {
//                    val icon =
//                        if (passwordVisible) R.drawable.rydo_visibility_ic
//                        else R.drawable.rydo_visibility_off_ic
//                    IconButton(onClick = { passwordVisible = !passwordVisible }) {
//                        Icon(
//                            painter = painterResource(icon),
//                            contentDescription = if (passwordVisible) "Hide Password" else "Show Password"
//                        )
//                    }
//                },
//                visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
//                modifier = Modifier
//                    .fillMaxWidth()
//                    .padding(top = 6.dp, bottom = 24.dp),
//                shape = RoundedCornerShape(8.dp),
//                singleLine = true
//            )
//
//            Spacer(modifier = Modifier.height(22.dp))
//
//            // Sign-in Button
//            Button(
//                onClick = {
//                    if (driverId.isNotBlank() && password.isNotBlank()) {
//                        Log.d("app","Login button clicked")
//                        Log.d("app","driverId: $driverId, password: $password")
//                        viewModel.login((driverId.toIntOrNull() ?: 0).toString(), password)
//                    }
//                },
//                modifier = Modifier
//                    .fillMaxWidth()
//                    .height(52.dp),
//                shape = RoundedCornerShape(50),
//                colors = ButtonDefaults.buttonColors(
//                    containerColor = green,
//                    contentColor = Color.White
//                )
//            ) {
//                Text(
//                    text = "Sign in",
//                    fontFamily = Poppins,
//                    fontWeight = FontWeight.SemiBold,
//                    fontSize = 16.sp
//                )
//            }
//
//            Spacer(modifier = Modifier.height(16.dp))
//
//            // Error Message
//            if (loginState is Resource.Error) {
//                Text(
//                    text = (loginState as Resource.Error).message,
//                    color = MaterialTheme.colorScheme.error,
//                    modifier = Modifier.padding(top = 8.dp)
//                )
//            }
//        }
//
//        // Show loading overlay
//        if (loginState is Resource.Loading) {
//            Box(
//                Modifier
//                    .fillMaxSize()
//                    .background(Color.Black.copy(alpha = 0.3f)),
//                contentAlignment = Alignment.Center
//            ) {
//                CircularProgressIndicator(color = green)
//            }
//        }
//    }
//}

//@Preview(showBackground = true, showSystemUi = true,apiLevel = 33)
//@Composable
//fun LoginScreenPreview() {
//    LoginScreen()
//}
package com.example.rydopilot.screens

import android.window.SplashScreen
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.rydopilot.data.local.PrefsManager
import com.example.rydopilot.ui.theme.Poppins
import kotlinx.coroutines.delay


@Composable
fun SplashScreen(
    isPreview: Boolean = false,
    onSplashFinished: (Boolean) -> Unit = {} // 👈 now returns whether user is logged in
) {
    var visible by remember { mutableStateOf(isPreview) }
    val context = LocalContext.current
    val prefsManager = remember { PrefsManager(context) }

    if (!isPreview) {
        LaunchedEffect(Unit) {
            delay(300)
            visible = true
            delay(2500)

            // ✅ Check login status
            val isLoggedIn = prefsManager.isLoggedIn()
            onSplashFinished(isLoggedIn)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White),
        contentAlignment = Alignment.Center
    ) {
        AnimatedVisibility(
            visible = visible,
            enter = fadeIn(animationSpec = tween(1200)) +
                    slideInVertically(initialOffsetY = { it / 2 }, animationSpec = tween(1200))
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "Rydo Pilot",
                    fontFamily = Poppins,
                    fontWeight = FontWeight.Bold,
                    fontSize = 36.sp,
                    color = Color.Black
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Drive smart. Drive connected.",
                    fontFamily = Poppins,
                    fontWeight = FontWeight.Medium,
                    fontSize = 16.sp,
                    color = Color.Gray
                )
            }
        }
    }
}


//@Preview(showBackground = true, showSystemUi = true,apiLevel = 33)
//@Composable
//fun SplashScreenPreview() {
//    SplashScreen(isPreview = true)
//}
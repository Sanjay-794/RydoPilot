package com.example.rydopilot.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.rydopilot.R
import com.example.rydopilot.data.local.PrefsManager
import com.example.rydopilot.ui.theme.Poppins
import com.example.rydopilot.ui.theme.green

@Composable
fun ProfileScreen(
    onBackClick: () -> Unit
) {
    val context = LocalContext.current
    val prefsManager = remember { PrefsManager(context) }

    val user = User(
        id = prefsManager.getDriverId() ?: "N/A",
        name = prefsManager.getDriverName() ?: "N/A",
        email = prefsManager.getDriverEmail() ?: "N/A",
        phone = prefsManager.getDriverPhone() ?: "N/A",
        driverId = prefsManager.getDriverId() ?: "N/A",
        busId = prefsManager.getDriverBusId() ?: "N/A",
        busNumber = prefsManager.getDriverBusNumber() ?: "N/A"
    )

    Scaffold { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(horizontal = 8.dp)
                .padding(padding)
//                .padding(12.dp)

        ) {

            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(R.drawable.rydo_arrowback_ic),
                    contentDescription = "Back",
                    tint = green,
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .clickable { onBackClick() }
                        .padding(8.dp)
                )

                Text(
                    text = "Profile",
                    fontFamily = Poppins,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 18.sp
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Avatar section
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Image(
                    painter = painterResource(R.drawable.profile_sixteen),
                    contentDescription = "",
                    modifier = Modifier
                        .size(90.dp)
                        .clip(CircleShape)
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "ID: ${user.id}",
                    fontFamily = Poppins,
                    color = Color.Gray
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Profile Cards
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                ProfileInfoCard("Name", user.name)
                ProfileInfoCard("Email", user.email)
                ProfileInfoCard("Phone", user.phone)
                ProfileInfoCard("Driver ID", user.driverId)
                ProfileInfoCard("Bus ID", user.busId)
                ProfileInfoCard("Bus Number", user.busNumber)
            }
        }
    }
}

//@Composable
//fun ProfileScreen(
//    onBackClick: () -> Unit
//)
//{
//
//    val context = LocalContext.current
//    val prefsManager = remember { PrefsManager(context) }
//
//    // ✅ Load saved user data from SharedPreferences
//    val user = User(
//        id = prefsManager.getDriverId() ?: "N/A",
//        name = prefsManager.getDriverName() ?: "N/A",
//        email = prefsManager.getDriverEmail() ?: "N/A", // You can store email later if your API provides it
//        phone = prefsManager.getDriverPhone() ?: "N/A",
//        driverId = prefsManager.getDriverId() ?: "N/A",
//        busId = prefsManager.getDriverBusId() ?: "N/A",
//        busNumber = prefsManager.getDriverBusNumber() ?: "N/A"
//    )
//
//    Column(
//        modifier = Modifier
//            .fillMaxSize()
//            .statusBarsPadding()
//            .padding(horizontal = 8.dp)
//    ) {
//        // 🔹 Custom Top Bar
//        Box(
//            modifier = Modifier
//                .fillMaxWidth(),
//            contentAlignment = Alignment.Center
//        ) {
//            // Back button
//            Box(
//                modifier = Modifier
//                    .align(Alignment.CenterStart)
//                    .size(40.dp)
//                    .clickable { onBackClick() },
//                contentAlignment = Alignment.Center
//            ) {
//                Icon(
//                    imageVector = Icons.Default.ArrowBack,
//                    contentDescription = "Back",
//                    tint = Color(0xFF2E7D32)
//                )
//            }
//
//            // Title
//            Text(
//                text = "Profile",
//                fontFamily = Poppins,
//                fontWeight = FontWeight.SemiBold,
//                fontSize = 18.sp,
//                color = Color.Black,
//                textAlign = TextAlign.Center
//            )
//        }
//
//        Spacer(modifier = Modifier.height(24.dp))
//
//        // 🔹 Avatar + User ID
//        Column(
//            modifier = Modifier.fillMaxWidth(),
//            horizontalAlignment = Alignment.CenterHorizontally
//        ) {
//            Image(
//                painter = painterResource(id = R.drawable.profile_sixteen),
//                contentDescription = "Profile Avatar",
//                modifier = Modifier
//                    .size(90.dp)
//                    .clip(CircleShape)
//                    .background(Color(0xFFE0E0E0)),
//                contentScale = ContentScale.Crop
//            )
//
//            Spacer(modifier = Modifier.height(8.dp))
//
//            Text(
//                text = user.id,
//                fontFamily = Poppins,
//                fontWeight = FontWeight.Medium,
//                fontSize = 14.sp,
//                color = Color.Gray
//            )
//        }
//
//        Spacer(modifier = Modifier.height(24.dp))
//
//        // 🔹 Profile Info Cards
//        Column(
//            modifier = Modifier
//                .fillMaxWidth(),
//            verticalArrangement = Arrangement.spacedBy(12.dp)
//        ) {
//            ProfileInfoCard(title = "Name", value = user.name)
//            ProfileInfoCard(title = "Email", value = user.email)
//            ProfileInfoCard(title = "Phone Number", value = user.phone)
//            ProfileInfoCard(title = "Driver ID", value = user.driverId)
//            ProfileInfoCard(title = "Assigned Bus ID", value = user.busId)
//            ProfileInfoCard(title = "Assigned Bus Number", value = user.busNumber)
//        }
//    }
//}

// 🔸 Reusable info card
@Composable
fun ProfileInfoCard(title: String, value: String) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        shadowElevation = 1.dp,
        color = Color.White,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                text = title,
                fontFamily = Poppins,
                fontWeight = FontWeight.Medium,
                fontSize = 14.sp,
                color = Color(0xFF4CAF50)
            )
            Text(
                text = value,
                fontFamily = Poppins,
                fontWeight = FontWeight.Normal,
                fontSize = 14.sp,
                color = Color.Black
            )
        }
    }
}

data class User(
    val id: String,
    val name: String,
    val email: String,
    val phone: String,
    val driverId: String,
    val busId: String,
    val busNumber: String
)
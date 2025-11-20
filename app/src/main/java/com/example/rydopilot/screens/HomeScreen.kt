package com.example.rydopilot.screens

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.rydopilot.R
import com.example.rydopilot.components.Resource
import com.example.rydopilot.model.Trip
import com.example.rydopilot.service.LocationTrackingService
import com.example.rydopilot.ui.theme.Poppins
import com.example.rydopilot.ui.theme.green
import com.example.rydopilot.viewmodel.HomeViewModel
import com.google.android.gms.common.util.CollectionUtils.listOf
import kotlinx.coroutines.launch
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Calendar

@Composable
fun HomeScreen(
    viewModel: HomeViewModel = hiltViewModel(),
    onProfileClick: () -> Unit
)
{

    val context = LocalContext.current

    val greeting = remember { getGreetingMessage() }

    val tripsState by viewModel.tripsState.collectAsState()
    val selectedTrip by viewModel.selectedTrip.collectAsState()
    val startTripState by viewModel.startTripState.collectAsState()
    val endTripState by viewModel.endTripState.collectAsState()

    val scaffoldState = remember { SnackbarHostState() }
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()

    // Permission launcher (request both fine & coarse)
    var permissionsGranted by remember { mutableStateOf(false) }
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { perms ->
        permissionsGranted = perms[Manifest.permission.ACCESS_FINE_LOCATION] == true
                || perms[Manifest.permission.ACCESS_COARSE_LOCATION] == true
    }

    // Helper to check currently granted
    LaunchedEffect(Unit) {
        permissionsGranted = context.checkSelfPermissionSafe(Manifest.permission.ACCESS_FINE_LOCATION) ||
                context.checkSelfPermissionSafe(Manifest.permission.ACCESS_COARSE_LOCATION)
    }

    // Keep an intent pending if we need to start service after permission granted
    var pendingStartServiceAfterPermission by remember { mutableStateOf(false) }

    // Start Trip result: show snackbar and start service (if permissions ok)
    LaunchedEffect(startTripState) {
        when (startTripState) {
            is Resource.Success -> {

                coroutineScope.launch {
                    scaffoldState.showSnackbar("Trip started successfully")
                }

                // ✔ Use selectedTrip, NOT trip
                selectedTrip?.let { trip ->

                    if (permissionsGranted) {
                        startLocationService(context, trip.id.toLong())
                    } else {
                        pendingStartServiceAfterPermission = true
                        permissionLauncher.launch(
                            arrayOf(
                                Manifest.permission.ACCESS_FINE_LOCATION,
                                Manifest.permission.ACCESS_COARSE_LOCATION
                            )
                        )
                    }
                }

                viewModel.clearSelectedTrip()
                viewModel.clearStartTripState()
            }

            is Resource.Error -> {
                coroutineScope.launch {
                    scaffoldState.showSnackbar(
                        (startTripState as Resource.Error).message ?: "Start failed"
                    )
                }
                viewModel.clearStartTripState()
            }

            else -> {}
        }
    }


    // If permission granted after launcher, and pending = true -> start service
    LaunchedEffect(permissionsGranted) {
        if (permissionsGranted && pendingStartServiceAfterPermission) {

            selectedTrip?.let { trip ->
                startLocationService(context, trip.id.toLong())
            }

            pendingStartServiceAfterPermission = false
        }
    }


    // End Trip result -> stop service
    LaunchedEffect(endTripState) {
        when (endTripState) {
            is Resource.Success -> {
                coroutineScope.launch {
                    scaffoldState.showSnackbar("Trip ended successfully")
                }
                stopLocationService(context)
                viewModel.clearSelectedTrip()
                viewModel.clearEndTripState()
            }
            is Resource.Error -> {
                coroutineScope.launch {
                    scaffoldState.showSnackbar((endTripState as Resource.Error).message ?: "End failed")
                }
                viewModel.clearEndTripState()
            }
            else -> {}
        }
    }



    val trips = when (tripsState) {
        is Resource.Success -> (tripsState as Resource.Success).data.data.orEmpty()
        else -> emptyList()
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) }
    )
    { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(horizontal = 8.dp)
                .padding(padding)
        ) {
            // ---------- Header ----------
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Hello Captain!",
                        fontFamily = Poppins,
                        fontWeight = FontWeight.Bold,
                        fontSize = 22.sp
                    )
                    Text(
                        text = greeting,
                        fontFamily = Poppins,
                        fontWeight = FontWeight.Medium,
                        fontSize = 16.sp
                    )
                }
                Icon(
                    painter = painterResource(R.drawable.rydo_profile_ic),
                    contentDescription = "Profile",
                    tint = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier
                        .size(40.dp)
                        .clickable { onProfileClick() }
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // ---------- Title ----------
            Text(
                text = "Today's trips",
                fontFamily = Poppins,
                fontWeight = FontWeight.SemiBold,
                fontSize = 18.sp
            )

            Spacer(modifier = Modifier.height(12.dp))

            // ---------- Trip List ----------
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.weight(1f)
            ) {
                items(trips) { trip ->
                    TripCard(
                        trip = trip,
                        isSelected = selectedTrip?.id == trip.id,
                        onClick = { viewModel.selectTrip(trip) }
                    )
                }
            }

            // ACTION BUTTONS ----------------------------
            selectedTrip?.let { trip ->

                val startLoading = startTripState is Resource.Loading
                val endLoading = endTripState is Resource.Loading

                Row(
                    Modifier
                        .fillMaxWidth()
                        .padding(bottom = 18.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {

                    // START TRIP BUTTON
                    Button(
                        onClick = { viewModel.startTrip(trip.id) },
                        enabled = !startLoading && !endLoading,
                        modifier = Modifier.weight(1f).height(52.dp).padding(end = 8.dp),
                        shape = RoundedCornerShape(50),
                        colors = ButtonDefaults.buttonColors(containerColor = green)
                    ) {
                        if (startLoading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(24.dp),
                                color = Color.White,
                                strokeWidth = 2.dp
                            )
                        } else Text("Start trip", color = Color.White)
                    }

                    // END TRIP BUTTON
                    Button(
                        onClick = { viewModel.endTrip(trip.id) },
                        enabled = !startLoading && !endLoading,
                        modifier = Modifier.weight(1f).height(52.dp).padding(start = 8.dp),
                        shape = RoundedCornerShape(50),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE53935))
                    ) {
                        if (endLoading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(24.dp),
                                color = Color.White,
                                strokeWidth = 2.dp
                            )
                        } else Text("End trip", color = Color.White)
                    }
                }
            }
        }
    }
}

// Helper extension to check permission
private fun Context.checkSelfPermissionSafe(permission: String): Boolean {
    return try {
        androidx.core.content.ContextCompat.checkSelfPermission(this, permission) == PackageManager.PERMISSION_GRANTED
    } catch (ex: Exception) {
        false
    }
}

private fun startLocationService(context: Context, tripId: Long) {
    val i = Intent(context, LocationTrackingService::class.java)
    i.putExtra("tripId", tripId)

    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        context.startForegroundService(i)
    } else context.startService(i)
}

fun getGreetingMessage(): String {
    val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)

    return when (hour) {
        in 5..11 -> "Good Morning"
        in 12..16 -> "Good Afternoon"
        in 17..20 -> "Good Evening"
        else -> "Good Night"
    }
}

private fun stopLocationService(context: Context) {
    val intent = Intent(context, LocationTrackingService::class.java)
    context.stopService(intent)
}

@Composable
fun TripCard(
    trip: Trip,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val statusColor = when {
        trip.status.equals("Active", ignoreCase = true) -> Color(0xFF4CAF50)
        else -> Color(0xFFE53935)
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(12.dp),
        shadowElevation = if (isSelected) 8.dp else 3.dp,
        color = if (isSelected) Color(0xFFE0F7FA) else Color.White
    )
    {
        Column(modifier = Modifier.padding(12.dp)) {
            // Source/Destination + Time
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column {
                    Text(trip.route.source, fontFamily = Poppins, fontWeight = FontWeight.Medium, fontSize = 16.sp)
                    Text("to", fontFamily = Poppins, fontWeight = FontWeight.Normal, fontSize = 14.sp, color = Color.Gray)
                    Text(trip.route.destination, fontFamily = Poppins, fontWeight = FontWeight.Medium, fontSize = 16.sp)
                }
                Text(formatTripDateTime(trip.startTime) ?: "Not started", fontFamily = Poppins, fontSize = 14.sp, color = Color.Gray, modifier = Modifier.align(Alignment.Top))
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Status
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                Text(trip.status, fontFamily = Poppins, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, color = statusColor)
            }
        }
    }


}

fun formatTripDateTime(raw: String?): String {
    if (raw.isNullOrBlank()) return "Not started"

    return try {
        val parsed = LocalDateTime.parse(raw)
        val formatter = DateTimeFormatter.ofPattern("dd MMM yyyy, hh:mm:ss a")
        parsed.format(formatter)
    } catch (e: Exception) {
        "Invalid time"
    }
}


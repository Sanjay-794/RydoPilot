package com.example.rydopilot.service

import android.annotation.SuppressLint
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Intent
import android.location.Location
import android.os.Build
import android.os.IBinder
import android.util.Log
import androidx.core.app.NotificationCompat
import com.example.rydopilot.R
import com.example.rydopilot.repository.HomeRepository
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationCallback
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationResult
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import javax.inject.Inject


@AndroidEntryPoint
class LocationTrackingService : Service() {

    @Inject lateinit var repository: HomeRepository

    private lateinit var fusedClient: FusedLocationProviderClient
    private var tripId: Long = -1L
    private var callback: LocationCallback? = null

    override fun onCreate() {
        super.onCreate()
        fusedClient = LocationServices.getFusedLocationProviderClient(this)
        createChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {

        tripId = intent?.getLongExtra("tripId", -1L) ?: -1L
        if (tripId == -1L) {
            stopSelf()
            return START_NOT_STICKY
        }

        startForeground(101, getNotification())
        startUpdates()

        return START_STICKY
    }

    @SuppressLint("MissingPermission")
    private fun startUpdates() {

        if (callback != null) return

        val req =
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                LocationRequest.Builder(4000)
                    .setMinUpdateIntervalMillis(4000)
                    .setPriority(Priority.PRIORITY_HIGH_ACCURACY)
                    .build()
            } else {
                LocationRequest.create().apply {
                    interval = 4000
                    fastestInterval = 2000
                    priority = LocationRequest.PRIORITY_HIGH_ACCURACY
                }
            }

        callback = object : LocationCallback() {
            override fun onLocationResult(result: LocationResult) {
                for (loc: Location in result.locations) {

                    Log.d("Service", "Lat=${loc.latitude}, Lng=${loc.longitude}")

                    // 🔥 send to backend
                    CoroutineScope(Dispatchers.IO).launch {
                        repository.updateLocation(
                            tripId,
                            loc.latitude,
                            loc.longitude
                        )
                    }
                }
            }
        }

        fusedClient.requestLocationUpdates(req, callback!!, mainLooper)
    }

    private fun getNotification(): Notification {
        return NotificationCompat.Builder(this, "track_channel")
            .setContentTitle("Trip Active")
            .setContentText("Tracking location...")
            .setSmallIcon(R.drawable.ic_location_on)
            .setOngoing(true)
            .build()
    }

    private fun createChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val ch = NotificationChannel(
                "track_channel",
                "Trip Tracking",
                NotificationManager.IMPORTANCE_LOW
            )
            getSystemService(NotificationManager::class.java)
                ?.createNotificationChannel(ch)
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        callback?.let { fusedClient.removeLocationUpdates(it) }
        callback = null
    }

    override fun onBind(intent: Intent?): IBinder? = null
}
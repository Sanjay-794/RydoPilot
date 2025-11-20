package com.example.rydopilot.model


data class Trip(
    val id: Int,
    val startTime: String,
    val endTime: String,
    val status: String,
    val route: Route
)

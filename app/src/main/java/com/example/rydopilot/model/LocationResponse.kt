package com.example.rydopilot.model

import java.time.LocalDateTime

data class LocationResponse(
    val id:Long,
    val latitude:Double,
    val longitude:Double,
    val timestamp:LocalDateTime
)

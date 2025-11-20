package com.example.rydopilot.model

data class User(
    val id: Int,
    val name: String,
    val email: String,
    val password:String,
    val phone: Long,
    val role: String
)

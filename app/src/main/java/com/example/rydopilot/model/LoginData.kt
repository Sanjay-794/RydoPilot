package com.example.rydopilot.model

import com.example.rydopilot.screens.User

data class LoginData(

    val token: String,
    val user: User,
    val busId:Long,
    val busNumber:String

)

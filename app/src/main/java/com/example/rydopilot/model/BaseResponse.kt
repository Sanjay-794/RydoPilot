package com.example.rydopilot.model

data class BaseResponse<T>(
    val message: String,
    val data: T?
)

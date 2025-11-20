package com.example.rydopilot.api

import com.example.rydopilot.data.local.PrefsManager
import okhttp3.Interceptor
import okhttp3.Response

class AuthInterceptor(private val prefsManager: PrefsManager) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val requestBuilder = chain.request().newBuilder()

        prefsManager.getToken()?.let { token ->
            requestBuilder.addHeader("Authorization", "Bearer $token")
        }

        return chain.proceed(requestBuilder.build())
    }
}
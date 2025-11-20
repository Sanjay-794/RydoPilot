package com.example.rydopilot.repository

import android.util.Log
import com.example.rydopilot.api.ApiService
import com.example.rydopilot.components.Resource
import com.example.rydopilot.data.local.PrefsManager
import com.example.rydopilot.model.LoginRequest
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject

class AuthRepository @Inject constructor(
    private val apiService: ApiService,
    private val prefsManager: PrefsManager
)
{

    suspend fun login(userId: Int, password: String): Resource<String> = withContext(Dispatchers.IO) {
        try {
            Log.d("app","login function called in repo")
            Log.d("app","Loginrequest sent: $userId, $password")
            val response = apiService.loginUser(LoginRequest(userId, password))

            if (response.isSuccessful && response.body() != null) {
                val data = response.body()!!.data
                val token = data?.token ?: return@withContext Resource.Error("No token in response")

                // Save user details + token in shared prefs
                prefsManager.saveUser(
                    driverId = data.user.id.toString(),
                    name = data.user.name,
                    token = data.token,
                    phone = data.user.phone.toString(),
                    email = data.user.email,
                    busId = data.busId.toString(),
                    busNumber = data.busNumber
                )
                Log.d("app","response successful")

                Log.d("app", response.body()!!.message)
                Resource.Success(response.body()!!.message)
            } else {
                Log.d("app","response not successful")
                Resource.Error(response.message())
            }
        } catch (e: Exception) {
            Log.d("app","exception arised")
            Resource.Error(e.localizedMessage ?: "Something went wrong")
        }
    }
}

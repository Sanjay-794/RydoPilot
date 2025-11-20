package com.example.rydopilot.repository

import android.util.Log
import com.example.rydopilot.api.ApiService
import com.example.rydopilot.components.Resource
import com.example.rydopilot.model.BaseResponse
import com.example.rydopilot.model.LocationResponse
import com.example.rydopilot.model.Trip
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject

class HomeRepository @Inject constructor(
    private val apiService: ApiService
) {

    suspend fun getTrips(busId: Int): Resource<BaseResponse<List<Trip>>> = withContext(Dispatchers.IO) {

        try {
            Log.d("app", "Fetching trips for Bus ID: $busId")

            val response = apiService.getTripsByBusId(busId)

            if (response.isSuccessful && response.body() != null) {

                Log.d("app", "Trips fetched successfully")
                Log.d("app", "Response: ${response.body()}")

                Resource.Success(response.body()!!)
            } else {
                Log.d("app", "Failed to fetch trips: ${response.code()}")

                Resource.Error("Failed: ${response.message()}")
            }

        } catch (e: Exception) {
            Log.d("app", "Exception occurred while fetching trips: ${e.localizedMessage}")

            Resource.Error(e.localizedMessage ?: "Unknown error occurred")
        }
    }



    suspend fun startTrip(tripId: Int): Resource<BaseResponse<Trip>> =
        withContext(Dispatchers.IO) {
            try {
                val response = apiService.startTrip(tripId)

                if (response.isSuccessful && response.body() != null) {
                    Resource.Success(response.body()!!)
                } else {
                    Resource.Error("Failed: ${response.message()}")
                }

            } catch (e: Exception) {
                Resource.Error(e.localizedMessage ?: "Unknown Error")
            }
        }


    suspend fun endTrip(tripId: Int): Resource<BaseResponse<Trip>> =
        withContext(Dispatchers.IO) {
            try {
                val response = apiService.endTrip(tripId)

                if (response.isSuccessful && response.body() != null) {
                    Resource.Success(response.body()!!)
                } else {
                    Resource.Error("Failed: ${response.message()}")
                }

            } catch (e: Exception) {
                Resource.Error(e.localizedMessage ?: "Unknown Error")
            }
        }


    suspend fun updateLocation(
        tripId: Long,
        lat: Double,
        lng: Double
    ): Resource<BaseResponse<LocationResponse>> =
        withContext(Dispatchers.IO) {
            try {
                val res = apiService.updateLocation(tripId, lat, lng)
                if (res.isSuccessful && res.body() != null) {
                    Resource.Success(res.body()!!)
                } else Resource.Error("Failed: ${res.message()}")
            } catch (e: Exception) {
                Resource.Error(e.localizedMessage ?: "Unknown error")
            }
        }




}
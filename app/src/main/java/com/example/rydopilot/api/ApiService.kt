package com.example.rydopilot.api

import com.example.rydopilot.model.BaseResponse
import com.example.rydopilot.model.LocationResponse
import com.example.rydopilot.model.LoginData
import com.example.rydopilot.model.LoginRequest
import com.example.rydopilot.model.Trip
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

interface ApiService {

    @POST("api/auth/login")
    suspend fun loginUser(
        @Body request: LoginRequest
    ): Response<BaseResponse<LoginData>>

    @GET("api/driver/bus/{busId}/trips")
    suspend fun getTripsByBusId(
        @Path("busId") busId: Int
    ): Response<BaseResponse<List<Trip>>>

    @POST("api/driver/trips/{tripId}/start")
    suspend fun startTrip(
        @Path("tripId") tripId: Int
    ): Response<BaseResponse<Trip>>

    @POST("api/driver/trips/{tripId}/end")
    suspend fun endTrip(
        @Path("tripId") tripId: Int
    ): Response<BaseResponse<Trip>>

    // ⭐ NEW - Update driver location during trip
    @POST("api/driver/trips/{tripId}/location")
    suspend fun updateLocation(
        @Path("tripId") tripId: Long,
        @Query("latitude") latitude: Double,
        @Query("longitude") longitude: Double
    ): Response<BaseResponse<LocationResponse>>


}
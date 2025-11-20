package com.example.rydopilot.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.rydopilot.components.Resource
import com.example.rydopilot.data.local.PrefsManager
import com.example.rydopilot.model.BaseResponse
import com.example.rydopilot.model.Trip
import com.example.rydopilot.repository.HomeRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val homeRepository: HomeRepository,
    private val prefsManager: PrefsManager
) : ViewModel()

{

    private val _selectedTrip = MutableStateFlow<Trip?>(null)
    val selectedTrip = _selectedTrip.asStateFlow()

    fun selectTrip(trip: Trip) {
        _selectedTrip.value = trip
    }

    fun clearSelectedTrip() {
        _selectedTrip.value = null
    }

    private val _tripsState = MutableStateFlow<Resource<BaseResponse<List<Trip>>>>(Resource.Idle)
    val tripsState = _tripsState.asStateFlow()


    private val _startTripState = MutableStateFlow<Resource<BaseResponse<Trip>>>(Resource.Idle)
    val startTripState = _startTripState

    private val _endTripState = MutableStateFlow<Resource<BaseResponse<Trip>>>(Resource.Idle)
    val endTripState = _endTripState


    init {
        loadTrips()
    }

    fun loadTrips() {
        viewModelScope.launch {
            _tripsState.value = Resource.Loading

            try {
                val busId = prefsManager.getDriverBusId()?.toIntOrNull()

                if (busId == null) {
                    _tripsState.value = Resource.Error("Bus ID not found")
                    return@launch
                }

                val result = homeRepository.getTrips(busId)

                when (result) {
                    is Resource.Success -> {
                        _tripsState.value = Resource.Success(result.data)
                    }

                    is Resource.Error -> {
                        _tripsState.value = Resource.Error(result.message)
                    }

                    else -> Unit
                }

            } catch (e: Exception) {
                _tripsState.value =
                    Resource.Error(e.localizedMessage ?: "Unexpected error")
            }
        }
    }


    fun startTrip(tripId: Int) {
        viewModelScope.launch {
            _startTripState.value = Resource.Loading

            try {
                val response = homeRepository.startTrip(tripId)

                _startTripState.value = response  // ✅ assign directly

                // 🔄 Refresh today's trips so UI updates
                loadTrips()

            } catch (e: Exception) {
                _startTripState.value = Resource.Error(e.localizedMessage ?: "Unknown error")
            }
        }
    }



    fun endTrip(tripId: Int) {
        viewModelScope.launch {
            _endTripState.value = Resource.Loading

            try {
                val response = homeRepository.endTrip(tripId)

                _endTripState.value = response  // ✅ assign directly

                // 🔄 Refresh today's trips so UI updates
                loadTrips()

            } catch (e: Exception) {
                _endTripState.value = Resource.Error(e.localizedMessage ?: "Unknown error")
            }
        }
    }

    fun updateLocation(tripId: Long, lat: Double, lng: Double) {
        viewModelScope.launch {
            homeRepository.updateLocation(tripId, lat, lng)
        }
    }




    fun clearStartTripState() {
        _startTripState.value = Resource.Idle
    }

    fun clearEndTripState() {
        _endTripState.value = Resource.Idle
    }




}
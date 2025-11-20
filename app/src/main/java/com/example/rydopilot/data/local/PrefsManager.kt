package com.example.rydopilot.data.local

import android.content.Context
import android.content.SharedPreferences

class PrefsManager(context: Context) {

    companion object {
        private const val PREF_NAME = "rydo_pilot_prefs"
        private const val KEY_DRIVER_ID = "driver_id"
        private const val KEY_DRIVER_NAME = "driver_name"
        private const val KEY_DRIVER_PHONE = "driver_phone"
        private const val KEY_DRIVER_EMAIL = "driver_email"
        private const val KEY_DRIVER_BUS_ID = "driver_bus_id"
        private const val KEY_DRIVER_BUS_NUMBER = "driver_bus_number"
        private const val KEY_TOKEN = "jwt_token"
    }

    private val prefs: SharedPreferences =
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)

    fun saveUser(driverId: String, name: String, token: String, phone: String,email: String, busId: String,busNumber:String) {
        prefs.edit()
            .putString(KEY_DRIVER_ID, driverId)
            .putString(KEY_DRIVER_NAME, name)
            .putString(KEY_TOKEN, token)
            .putString(KEY_DRIVER_PHONE, phone)
            .putString(KEY_DRIVER_EMAIL, email)
            .putString(KEY_DRIVER_BUS_ID, busId)
            .putString(KEY_DRIVER_BUS_NUMBER, busNumber)
            .apply()
    }

    fun getDriverId(): String? = prefs.getString(KEY_DRIVER_ID, null)

    fun getDriverPhone(): String? = prefs.getString(KEY_DRIVER_PHONE, null)

    fun getDriverEmail(): String? = prefs.getString(KEY_DRIVER_EMAIL, null)

    fun getDriverBusId(): String? = prefs.getString(KEY_DRIVER_BUS_ID, null)

    fun getDriverBusNumber(): String? = prefs.getString(KEY_DRIVER_BUS_NUMBER, null)

    fun getDriverName(): String? = prefs.getString(KEY_DRIVER_NAME, null)

    fun getToken(): String? = prefs.getString(KEY_TOKEN, null)

    fun isLoggedIn(): Boolean = !getToken().isNullOrEmpty()

    fun clear() {
        prefs.edit().clear().apply()
    }
}
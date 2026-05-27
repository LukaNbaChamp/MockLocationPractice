package com.example.myapplication

import android.content.Context
import android.location.Location
import android.location.LocationManager
import android.location.provider.ProviderProperties
import android.os.SystemClock
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import android.util.Log

class MockLocationController(private val context: Context) {

    private val locationManager =
        context.getSystemService(Context.LOCATION_SERVICE) as LocationManager

    private val provider = LocationManager.GPS_PROVIDER

    private var mockJob: Job? = null

    private fun setupMockProvider() {
        try {
            locationManager.removeTestProvider(provider)
        } catch (_: Exception) {
            // 沒有 provider 時可忽略
        }

        val properties = ProviderProperties.Builder()
            .setAccuracy(ProviderProperties.ACCURACY_FINE)
            .setPowerUsage(ProviderProperties.POWER_USAGE_LOW)
            .setHasAltitudeSupport(true)
            .setHasSpeedSupport(true)
            .setHasBearingSupport(true)
            .build()

        locationManager.addTestProvider(provider, properties)
        locationManager.setTestProviderEnabled(provider, true)
    }

    fun startMockLocation(
        latitude: Double,
        longitude: Double,
        intervalMillis: Long = 2000L
    ) {
        stopMockLocation()

        setupMockProvider()

        mockJob = CoroutineScope(Dispatchers.Default).launch {
            while (isActive) {
                setMockLocationOnce(latitude, longitude)
                delay(intervalMillis)
            }
        }
    }

    private fun setMockLocationOnce(latitude: Double, longitude: Double) {
        val location = Location(provider).apply {
            this.latitude = latitude
            this.longitude = longitude
            this.accuracy = 5f
            this.altitude = 0.0
            this.speed = 0f
            this.bearing = 0f
            this.time = System.currentTimeMillis()
            this.elapsedRealtimeNanos = SystemClock.elapsedRealtimeNanos()
        }
        locationManager.setTestProviderLocation(provider, location)
        Log.d("MockLocation", "send location: $latitude, $longitude")
    }

    fun stopMockLocation() {
        mockJob?.cancel()
        mockJob = null

        try {
            locationManager.removeTestProvider(provider)
        } catch (_: Exception) {
            // 如果 provider 沒有被加入過，先忽略
        }
    }
}
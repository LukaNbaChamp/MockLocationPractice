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

import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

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

    fun setMockLocation(latitude: Double, longitude: Double) {
        setupMockProvider()
        setMockLocationOnce(latitude, longitude)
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

    fun startWalkingSimulation(
        startLatitude: Double,
        startLongitude: Double,
        endLatitude: Double,
        endLongitude: Double,
        speedMetersPerSecond: Double,
        intervalMillis: Long = 2000L,
        onLocationUpdated: ((Double, Double) -> Unit)? = null,
        onArrived: (() -> Unit)? = null
    ) {
        stopMockLocation()

        setupMockProvider()

        val totalDistance = distanceInMeters(
            startLatitude,
            startLongitude,
            endLatitude,
            endLongitude
        )

        if (totalDistance <= 0.5) {
            setMockLocationOnce(endLatitude, endLongitude)
            onLocationUpdated?.invoke(endLatitude, endLongitude)
            onArrived?.invoke()
            return
        }

        val stepDistance = speedMetersPerSecond * (intervalMillis / 1000.0)
        var traveledDistance = 0.0

        mockJob = CoroutineScope(Dispatchers.Default).launch {
            while (isActive && traveledDistance < totalDistance) {
                val progress = (traveledDistance / totalDistance).coerceIn(0.0, 1.0)

                val currentLatitude = startLatitude + (endLatitude - startLatitude) * progress
                val currentLongitude = startLongitude + (endLongitude - startLongitude) * progress

                setMockLocationOnce(currentLatitude, currentLongitude)
                onLocationUpdated?.invoke(currentLatitude, currentLongitude)

                if (progress >= 1.0) {
                    onArrived?.invoke()
                    stopMockLocation()
                    break
                }

                delay(intervalMillis)
                traveledDistance += stepDistance
            }
        }
    }

    private fun distanceInMeters(
        lat1: Double,
        lon1: Double,
        lat2: Double,
        lon2: Double
    ): Double {
        val result = FloatArray(1)
        Location.distanceBetween(
            lat1,
            lon1,
            lat2,
            lon2,
            result
        )
        return result[0].toDouble()
    }

    private fun setMockLocationOnce(latitude: Double, longitude: Double) {
        try {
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
        }catch (e: IllegalArgumentException){
            // gps provider 已經不是 test provider，通常是停止後 coroutine 還在送位置
            stopMockLocation()
        }
        catch (e: SecurityException) {
            // 沒有 mock location 權限或未選此 App 為模擬位置 App
            stopMockLocation()
        }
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
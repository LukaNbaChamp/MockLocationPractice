package com.example.myapplication.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import androidx.core.app.ServiceCompat
import com.example.myapplication.MockLocationController

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.currentCoroutineContext


class MockLocationService : Service() {

    private var serviceJob: Job? = null
    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    private lateinit var mockLocationController: MockLocationController
    private var isForegroundStarted = false
    override fun onCreate() {
        super.onCreate()
        mockLocationController = MockLocationController(this)
        createNotificationChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_START_POINT -> {
                val latitude = intent.getDoubleExtra(EXTRA_LATITUDE, Double.NaN)
                val longitude = intent.getDoubleExtra(EXTRA_LONGITUDE, Double.NaN)
                val intervalMillis = intent.getLongExtra(EXTRA_INTERVAL_MILLIS, 2000L)

                if (latitude.isNaN() || longitude.isNaN()) {
                    stopSelf()
                    return START_NOT_STICKY
                }

                try {
                    if (!isForegroundStarted) {
                        startAsForegroundService()
                        isForegroundStarted = true
                    }

                    mockLocationController.startMockLocation(
                        latitude = latitude,
                        longitude = longitude,
                        intervalMillis = intervalMillis
                    )
                } catch (e: Exception) {
                    mockLocationController.stopMockLocation()
                    stopSelf()
                    return START_NOT_STICKY
                }
            }
            ACTION_START_WALKING -> {
                val startLatitude = intent.getDoubleExtra(EXTRA_START_LATITUDE, Double.NaN)
                val startLongitude = intent.getDoubleExtra(EXTRA_START_LONGITUDE, Double.NaN)
                val endLatitude = intent.getDoubleExtra(EXTRA_END_LATITUDE, Double.NaN)
                val endLongitude = intent.getDoubleExtra(EXTRA_END_LONGITUDE, Double.NaN)
                val speedMetersPerSecond = intent.getDoubleExtra(EXTRA_SPEED_METERS_PER_SECOND, 0.0)
                val intervalMillis = intent.getLongExtra(EXTRA_INTERVAL_MILLIS, 2000L)
                val isRoundTrip = intent.getBooleanExtra(EXTRA_IS_ROUND_TRIP, false)

                if (
                    startLatitude.isNaN() ||
                    startLongitude.isNaN() ||
                    endLatitude.isNaN() ||
                    endLongitude.isNaN() ||
                    speedMetersPerSecond <= 0.0
                ) {
                    stopSelf()
                    return START_NOT_STICKY
                }

                if (!isForegroundStarted) {
                    startAsForegroundService()
                    isForegroundStarted = true
                }

                startWalkingInService(
                    startLatitude = startLatitude,
                    startLongitude = startLongitude,
                    endLatitude = endLatitude,
                    endLongitude = endLongitude,
                    speedMetersPerSecond = speedMetersPerSecond,
                    intervalMillis = intervalMillis,
                    isRoundTrip = isRoundTrip
                )
            }
        }

        return START_STICKY
    }

    private fun distanceInMeters(
        startLatitude: Double,
        startLongitude: Double,
        endLatitude: Double,
        endLongitude: Double
    ): Float {
        val results = FloatArray(1)

        android.location.Location.distanceBetween(
            startLatitude,
            startLongitude,
            endLatitude,
            endLongitude,
            results
        )

        return results[0]
    }
    private suspend fun walkOneSegment(
        startLatitude: Double,
        startLongitude: Double,
        endLatitude: Double,
        endLongitude: Double,
        speedMetersPerSecond: Double,
        intervalMillis: Long
    ) {
        val totalDistance = distanceInMeters(
            startLatitude,
            startLongitude,
            endLatitude,
            endLongitude
        )

        if (totalDistance <= 0.0) {
            mockLocationController.setMockLocation(endLatitude, endLongitude)
            return
        }

        val stepDistance = speedMetersPerSecond * (intervalMillis / 1000.0)
        var traveledDistance = 0.0

        while (currentCoroutineContext().isActive && traveledDistance < totalDistance) {
            val progress = (traveledDistance / totalDistance).coerceIn(0.0, 1.0)

            val currentLatitude =
                startLatitude + (endLatitude - startLatitude) * progress

            val currentLongitude =
                startLongitude + (endLongitude - startLongitude) * progress

            mockLocationController.setMockLocation(currentLatitude, currentLongitude)

            delay(intervalMillis)

            traveledDistance += stepDistance
        }

        mockLocationController.setMockLocation(endLatitude, endLongitude)
    }
    private fun startWalkingInService(
        startLatitude: Double,
        startLongitude: Double,
        endLatitude: Double,
        endLongitude: Double,
        speedMetersPerSecond: Double,
        intervalMillis: Long,
        isRoundTrip: Boolean
    ) {
        serviceJob?.cancel()

        serviceJob = serviceScope.launch {
            var currentStartLat = startLatitude
            var currentStartLng = startLongitude
            var currentEndLat = endLatitude
            var currentEndLng = endLongitude

            while (isActive) {
                walkOneSegment(
                    startLatitude = currentStartLat,
                    startLongitude = currentStartLng,
                    endLatitude = currentEndLat,
                    endLongitude = currentEndLng,
                    speedMetersPerSecond = speedMetersPerSecond,
                    intervalMillis = intervalMillis
                )

                if (!isRoundTrip) {
                    stopMockLocationService()
                    break
                }

                val nextStartLat = currentEndLat
                val nextStartLng = currentEndLng
                val nextEndLat = currentStartLat
                val nextEndLng = currentStartLng

                currentStartLat = nextStartLat
                currentStartLng = nextStartLng
                currentEndLat = nextEndLat
                currentEndLng = nextEndLng
            }
        }
    }

    private fun startAsForegroundService() {
        val notification = buildNotification()

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            ServiceCompat.startForeground(
                this,
                NOTIFICATION_ID,
                notification,
                ServiceInfo.FOREGROUND_SERVICE_TYPE_LOCATION
            )
        } else {
            ServiceCompat.startForeground(
                this,
                NOTIFICATION_ID,
                notification,
                0
            )
        }
    }

    private fun buildNotification(): Notification {
        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_menu_mylocation)
            .setContentTitle("Mock Location 執行中")
            .setContentText("正在背景持續模擬單點位置")
            .setOngoing(true)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .build()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Mock Location",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Mock Location 背景執行通知"
            }

            val notificationManager = getSystemService(NotificationManager::class.java)
            notificationManager.createNotificationChannel(channel)
        }
    }

    private fun stopMockLocationService() {
        serviceJob?.cancel()
        serviceJob = null

        mockLocationController.stopMockLocation()
        isForegroundStarted = false
        stopForeground(STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    override fun onDestroy() {
        serviceJob?.cancel()
        serviceJob = null
        mockLocationController.stopMockLocation()
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    companion object {
        const val ACTION_START_POINT = "com.example.myapplication.action.START_POINT"
        const val ACTION_STOP = "com.example.myapplication.action.STOP"

        const val EXTRA_LATITUDE = "extra_latitude"
        const val EXTRA_LONGITUDE = "extra_longitude"
        const val EXTRA_INTERVAL_MILLIS = "extra_interval_millis"

        private const val CHANNEL_ID = "mock_location_channel"
        private const val NOTIFICATION_ID = 1001
        const val ACTION_START_WALKING = "com.example.myapplication.action.START_WALKING"

        const val EXTRA_START_LATITUDE = "extra_start_latitude"
        const val EXTRA_START_LONGITUDE = "extra_start_longitude"
        const val EXTRA_END_LATITUDE = "extra_end_latitude"
        const val EXTRA_END_LONGITUDE = "extra_end_longitude"
        const val EXTRA_SPEED_METERS_PER_SECOND = "extra_speed_meters_per_second"
        const val EXTRA_IS_ROUND_TRIP = "extra_is_round_trip"
    }
}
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

class MockLocationService : Service() {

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
        }

        return START_STICKY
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
        mockLocationController.stopMockLocation()
        isForegroundStarted = false
        stopForeground(STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    override fun onDestroy() {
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
    }
}
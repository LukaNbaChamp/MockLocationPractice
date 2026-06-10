package com.example.myapplication.ui

import android.content.ClipboardManager
import android.content.Context
import android.os.Handler
import android.os.Looper

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll

import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue

import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp


import com.example.myapplication.MockLocationController
import com.example.myapplication.model.SimulationMode
import com.example.myapplication.parser.CoordinateParser

import android.content.Intent
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import com.example.myapplication.service.MockLocationService
/*
- simulationMode
- coordinateText
- startCoordinateText
- endCoordinateText
- speedText
- selectedIntervalMillis
- mockStateText
- currentMockCoordinateText
- statusText
- 模式切換按鈕
- 停止模擬按鈕
- getClipboardText()
- 呼叫 PointModeContent / WalkingModeContent
*/

@Composable
fun MockLocationScreen(
    mockLocationController: MockLocationController
) {
    var coordinateText by remember { mutableStateOf("24.7941252, 121.0130877") }
    var statusText by remember { mutableStateOf("請輸入座標") }
    var mockStateText by remember { mutableStateOf("已停止") }
    var currentMockCoordinateText by remember { mutableStateOf("-") }
    var selectedIntervalMillis by remember { mutableStateOf(2000L) }

    var simulationMode by remember { mutableStateOf(SimulationMode.POINT) }
    var startCoordinateText by remember { mutableStateOf("24.7941252, 121.0130877") }
    var endCoordinateText by remember { mutableStateOf("24.7891350, 121.0109270") }
    var speedText by remember { mutableStateOf("19") }
    var isRoundTrip by remember { mutableStateOf(false) }
    val context = LocalContext.current
    val mainHandler = remember { Handler(Looper.getMainLooper()) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp, vertical = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // 原本 Column 裡面的 UI
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "Mock Location Practice",
                style = MaterialTheme.typography.titleLarge
            )

            Text(text = "目前狀態：$mockStateText")
            Text(text = "目前座標：$currentMockCoordinateText")
            Text(text = "更新頻率：每 ${selectedIntervalMillis / 1000} 秒")

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = { simulationMode = SimulationMode.POINT },
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp)
                ) {
                    Text("單點模擬")
                }

                Button(
                    onClick = { simulationMode = SimulationMode.WALKING },
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp)
                ) {
                    Text("直線步行")
                }
            }

            when (simulationMode) {
                SimulationMode.POINT -> {
                    PointModeContent(
                        coordinateText = coordinateText,
                        onCoordinateTextChange = { coordinateText = it },
                        onClearCoordinateText = {
                            coordinateText = ""
                            statusText = "已清除座標輸入"
                        },
                        selectedIntervalMillis = selectedIntervalMillis,
                        onIntervalSelected = { selectedIntervalMillis = it },
                        onPasteClick = {
                            val clipboardText = getClipboardText(context)

                            if (clipboardText == null) {
                                statusText = "剪貼簿沒有文字"
                            } else {
                                val result = CoordinateParser.parseCoordinate(clipboardText)

                                if (result == null) {
                                    statusText = "剪貼簿格式錯誤，請使用：25.001,120.002"
                                } else {
                                    val latitude = result.first
                                    val longitude = result.second

                                    coordinateText = CoordinateParser.formatCoordinate(latitude, longitude)
                                    statusText = "已貼上座標"
                                }
                            }
                        },
                        onStartClick = {

                            val result = CoordinateParser.parseCoordinate(coordinateText)

                            if (result == null) {
                                statusText = "格式錯誤，請輸入：25.001,120.002"
                            } else {
                                val latitude = result.first
                                val longitude = result.second

                                try {
                                    val formatted = CoordinateParser.formatCoordinate(latitude, longitude)

                                    val intent = Intent(context, MockLocationService::class.java).apply {
                                        action = MockLocationService.ACTION_START_POINT
                                        putExtra(MockLocationService.EXTRA_LATITUDE, latitude)
                                        putExtra(MockLocationService.EXTRA_LONGITUDE, longitude)
                                        putExtra(MockLocationService.EXTRA_INTERVAL_MILLIS, selectedIntervalMillis)
                                    }

                                    ContextCompat.startForegroundService(context, intent)

                                    mockStateText = "背景模擬中"
                                    currentMockCoordinateText = formatted
                                    statusText = "開始單點模擬：$formatted，每 ${selectedIntervalMillis / 1000} 秒更新一次"

                                } catch (e: SecurityException) {
                                    statusText = "權限錯誤：請先在開發人員選項選擇此 App 作為模擬位置 App"
                                } catch (e: Exception) {
                                    statusText = "設定失敗：${e.message}"
                                }
                            }
                        }
                    )
                }

                SimulationMode.WALKING -> {
                    WalkingModeContent(
                        startCoordinateText = startCoordinateText,
                        onStartCoordinateTextChange = { startCoordinateText = it },
                        endCoordinateText = endCoordinateText,
                        onEndCoordinateTextChange = { endCoordinateText = it },
                        speedText = speedText,
                        onSpeedTextChange = { speedText = it },
                        onPasteStartClick = {
                            val clipboardText = getClipboardText(context)

                            if (clipboardText == null) {
                                statusText = "剪貼簿沒有文字"
                            } else {
                                val result = CoordinateParser.parseCoordinate(clipboardText)

                                if (result == null) {
                                    statusText = "剪貼簿格式錯誤"
                                } else {
                                    startCoordinateText = CoordinateParser.formatCoordinate(
                                        result.first,
                                        result.second
                                    )
                                    statusText = "已貼上起點座標"
                                }
                            }
                        },
                        isRoundTrip = isRoundTrip,
                        onRoundTripChange = { isRoundTrip = it },
                        onPasteEndClick = {
                            val clipboardText = getClipboardText(context)

                            if (clipboardText == null) {
                                statusText = "剪貼簿沒有文字"
                            } else {
                                val result = CoordinateParser.parseCoordinate(clipboardText)

                                if (result == null) {
                                    statusText = "剪貼簿格式錯誤"
                                } else {
                                    endCoordinateText = CoordinateParser.formatCoordinate(
                                        result.first,
                                        result.second
                                    )
                                    statusText = "已貼上終點座標"
                                }
                            }
                        },
                        onStartWalkingClick = {
                            val start = CoordinateParser.parseCoordinate(startCoordinateText)
                            val end = CoordinateParser.parseCoordinate(endCoordinateText)
                            val speedKmPerHour = speedText.toDoubleOrNull()

                            if (start == null) {
                                statusText = "起點格式錯誤"
                            } else if (end == null) {
                                statusText = "終點格式錯誤"
                            } else if (speedKmPerHour == null || speedKmPerHour <= 0.0) {
                                statusText = "速度格式錯誤，請輸入大於 0 的數字，例如 19"
                            } else {
                                val speedMetersPerSecond = speedKmPerHour / 3.6

                                val startLat = start.first
                                val startLng = start.second
                                val endLat = end.first
                                val endLng = end.second

                                mockStateText = "步行模擬中"
                                currentMockCoordinateText = CoordinateParser.formatCoordinate(startLat, startLng)
                                statusText = "開始移動 速度 ${speedKmPerHour} km/h"

                                val intent = Intent(context, MockLocationService::class.java).apply {
                                    action = MockLocationService.ACTION_START_WALKING

                                    putExtra(MockLocationService.EXTRA_START_LATITUDE, startLat)
                                    putExtra(MockLocationService.EXTRA_START_LONGITUDE, startLng)
                                    putExtra(MockLocationService.EXTRA_END_LATITUDE, endLat)
                                    putExtra(MockLocationService.EXTRA_END_LONGITUDE, endLng)
                                    putExtra(MockLocationService.EXTRA_SPEED_METERS_PER_SECOND, speedMetersPerSecond)
                                    putExtra(MockLocationService.EXTRA_INTERVAL_MILLIS, selectedIntervalMillis)
                                    putExtra(MockLocationService.EXTRA_IS_ROUND_TRIP, isRoundTrip)
                                }

                                ContextCompat.startForegroundService(context, intent)

                                mockStateText = "步行模擬中"
                                currentMockCoordinateText = CoordinateParser.formatCoordinate(startLat, startLng)
                                statusText = if (isRoundTrip) {
                                    "開始直線步行模擬：來回折返"
                                } else {
                                    "開始直線步行模擬：抵達終點後結束"
                                }
                            }
                        }
                    )
                }
            }

            Text(
                text = statusText,
                modifier = Modifier.fillMaxWidth()
            )
        }

        OutlinedButton(
            onClick = {
                val stopIntent = Intent(context, MockLocationService::class.java)
                context.stopService(stopIntent)

                mockLocationController.stopMockLocation()
                mockStateText = "已停止"
                statusText = "已停止模擬"
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
        ) {
            Text("停止模擬")
        }

    }
}

private fun getClipboardText(context: Context): String? {
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    val clip = clipboard.primaryClip ?: return null

    if (clip.itemCount == 0) {
        return null
    }

    return clip.getItemAt(0).coerceToText(context).toString()
}
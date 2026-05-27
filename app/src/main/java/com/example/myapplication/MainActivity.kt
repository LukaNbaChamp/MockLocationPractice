package com.example.myapplication

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp

import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.Spacer
import androidx.compose.material3.OutlinedButton

import android.content.ClipboardManager
import androidx.compose.foundation.layout.Box

import java.util.Locale

import android.content.Context

import androidx.compose.foundation.layout.Row
import androidx.compose.runtime.Composable


enum class SimulationMode {
    POINT,
    WALKING
}
class MainActivity : ComponentActivity() {

    private lateinit var mockLocationController: MockLocationController

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        mockLocationController = MockLocationController(this)

        setContent {
            var coordinateText by mutableStateOf("25.033,121.564")
            var statusText by mutableStateOf("請輸入座標，例如：25.001,120.002")
            var mockStateText by mutableStateOf("已停止")
            var currentMockCoordinateText by mutableStateOf("-")
            var selectedIntervalMillis by mutableStateOf(2000L)

            var simulationMode by mutableStateOf(SimulationMode.POINT)
            var startCoordinateText by mutableStateOf("25.033,121.564")
            var endCoordinateText by mutableStateOf("25.034,121.565")
            var speedText by mutableStateOf("1.2")

            MaterialTheme {
                Surface(
                    modifier = Modifier.fillMaxSize()
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 32.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .align(Alignment.TopCenter)
                                .padding(top = 170.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "Mock Location Practice",
                                style = MaterialTheme.typography.titleLarge
                            )

                            Text(
                                text = "目前狀態：$mockStateText",
                                modifier = Modifier.padding(top = 16.dp)
                            )

                            Text(
                                text = "目前座標：$currentMockCoordinateText",
                                modifier = Modifier.padding(top = 8.dp)
                            )

                            Text(
                                text = "更新頻率：每 ${selectedIntervalMillis / 1000} 秒",
                                modifier = Modifier.padding(top = 8.dp)
                            )

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 24.dp),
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
                                        selectedIntervalMillis = selectedIntervalMillis,
                                        onIntervalSelected = { selectedIntervalMillis = it },
                                        onPasteClick = {
                                            val clipboardText = getClipboardText()

                                            if (clipboardText == null) {
                                                statusText = "剪貼簿沒有文字"
                                            } else {
                                                val result = parseCoordinate(clipboardText)

                                                if (result == null) {
                                                    statusText = "剪貼簿格式錯誤，請使用：25.001,120.002"
                                                } else {
                                                    val latitude = result.first
                                                    val longitude = result.second

                                                    coordinateText = formatCoordinate(latitude, longitude)
                                                    statusText = "已貼上座標"
                                                }
                                            }
                                        },
                                        onStartClick = {
                                            val result = parseCoordinate(coordinateText)

                                            if (result == null) {
                                                statusText = "格式錯誤，請輸入：25.001,120.002"
                                            } else {
                                                val latitude = result.first
                                                val longitude = result.second

                                                try {
                                                    val formatted = formatCoordinate(latitude, longitude)

                                                    mockLocationController.startMockLocation(
                                                        latitude = latitude,
                                                        longitude = longitude,
                                                        intervalMillis = selectedIntervalMillis
                                                    )

                                                    mockStateText = "模擬中"
                                                    currentMockCoordinateText = formatted
                                                    statusText = "開始持續模擬：$formatted，每 ${selectedIntervalMillis / 1000} 秒更新一次"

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
                                        onStartWalkingClick = {
                                            val start = parseCoordinate(startCoordinateText)
                                            val end = parseCoordinate(endCoordinateText)
                                            val speed = speedText.toDoubleOrNull()

                                            if (start == null) {
                                                statusText = "起點格式錯誤"
                                            } else if (end == null) {
                                                statusText = "終點格式錯誤"
                                            } else if (speed == null || speed <= 0.0) {
                                                statusText = "速度格式錯誤，請輸入大於 0 的數字，例如 1.2"
                                            } else {
                                                val startLat = start.first
                                                val startLng = start.second
                                                val endLat = end.first
                                                val endLng = end.second

                                                mockStateText = "步行模擬中"
                                                currentMockCoordinateText = formatCoordinate(startLat, startLng)
                                                statusText = "開始直線步行模擬"

                                                mockLocationController.startWalkingSimulation(
                                                    startLatitude = startLat,
                                                    startLongitude = startLng,
                                                    endLatitude = endLat,
                                                    endLongitude = endLng,
                                                    speedMetersPerSecond = speed,
                                                    intervalMillis = selectedIntervalMillis,
                                                    onLocationUpdated = { lat, lng ->
                                                        runOnUiThread {
                                                            currentMockCoordinateText = formatCoordinate(lat, lng)
                                                        }
                                                    },
                                                    onArrived = {
                                                        runOnUiThread {
                                                            mockStateText = "已抵達"
                                                            currentMockCoordinateText = formatCoordinate(endLat, endLng)
                                                            statusText = "已抵達終點：${formatCoordinate(endLat, endLng)}"
                                                        }
                                                    }
                                                )
                                            }
                                        }
                                    )
                                }
                            }
                        }

                        OutlinedButton(
                            onClick = {
                                mockLocationController.stopMockLocation()
                                mockStateText = "已停止"
                                statusText = "已停止模擬"
                            },
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .padding(bottom = 48.dp)
                                .fillMaxWidth()
                                .height(56.dp)
                        ) {
                            Text("停止模擬")
                        }
                    }
                }
            }
        }
    }

    private fun parseCoordinate(input: String): Pair<Double, Double>? {
        val text = input.trim()

        // 先嘗試 Decimal Degrees：34.049722, -118.240028
        parseDecimalDegrees(text)?.let {
            return it
        }

        // 再嘗試 DMS：34°02'59.0"N 118°14'24.1"W
        parseDmsCoordinate(text)?.let {
            return it
        }

        return null
    }
    private fun parseDecimalDegrees(input: String): Pair<Double, Double>? {
        val parts = input
            .trim()
            .split(",", " ")
            .filter { it.isNotBlank() }

        if (parts.size != 2) {
            return null
        }

        val latitude = parts[0].toDoubleOrNull()
        val longitude = parts[1].toDoubleOrNull()

        if (latitude == null || longitude == null) {
            return null
        }

        if (latitude !in -90.0..90.0) {
            return null
        }

        if (longitude !in -180.0..180.0) {
            return null
        }

        return Pair(latitude, longitude)
    }
    private fun parseDmsCoordinate(input: String): Pair<Double, Double>? {
        val regex = Regex(
            pattern = """(\d{1,3})[°\s]+(\d{1,2})['’′\s]+(\d{1,2}(?:\.\d+)?)["”″\s]*([NSEW])""",
            option = RegexOption.IGNORE_CASE
        )

        val matches = regex.findAll(input).toList()

        if (matches.size != 2) {
            return null
        }

        val first = dmsMatchToDecimal(matches[0]) ?: return null
        val second = dmsMatchToDecimal(matches[1]) ?: return null

        val latitude = when {
            first.second == "N" || first.second == "S" -> first.first
            second.second == "N" || second.second == "S" -> second.first
            else -> return null
        }

        val longitude = when {
            first.second == "E" || first.second == "W" -> first.first
            second.second == "E" || second.second == "W" -> second.first
            else -> return null
        }

        if (latitude !in -90.0..90.0) {
            return null
        }

        if (longitude !in -180.0..180.0) {
            return null
        }

        return Pair(latitude, longitude)
    }

    private fun dmsMatchToDecimal(match: MatchResult): Pair<Double, String>? {
        val degrees = match.groupValues[1].toDoubleOrNull() ?: return null
        val minutes = match.groupValues[2].toDoubleOrNull() ?: return null
        val seconds = match.groupValues[3].toDoubleOrNull() ?: return null
        val direction = match.groupValues[4].uppercase()

        if (minutes !in 0.0..<60.0) {
            return null
        }

        if (seconds !in 0.0..<60.0) {
            return null
        }

        var decimal = degrees + minutes / 60.0 + seconds / 3600.0

        if (direction == "S" || direction == "W") {
            decimal *= -1
        }

        return Pair(decimal, direction)
    }
    private fun getClipboardText(): String? {
        val clipboard = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        val clip = clipboard.primaryClip ?: return null

        if (clip.itemCount == 0) {
            return null
        }

        return clip.getItemAt(0).coerceToText(this).toString()
    }

    private fun formatCoordinate(latitude: Double, longitude: Double): String {
        return String.format(
            Locale.US,
            "%.3f,%.3f",
            latitude,
            longitude
        )
    }
}
@Composable
fun PointModeContent(
    coordinateText: String,
    onCoordinateTextChange: (String) -> Unit,
    selectedIntervalMillis: Long,
    onIntervalSelected: (Long) -> Unit,
    onPasteClick: () -> Unit,
    onStartClick: () -> Unit
) {
    OutlinedTextField(
        value = coordinateText,
        onValueChange = onCoordinateTextChange,
        label = { Text("緯度,經度") },
        placeholder = { Text("25.001,120.002") },
        singleLine = true,
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 24.dp)
    )

    Text(
        text = "選擇更新頻率",
        modifier = Modifier.padding(top = 16.dp)
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        listOf(
            1000L to "1秒",
            2000L to "2秒",
            5000L to "5秒",
            10000L to "10秒"
        ).forEach { option ->
            OutlinedButton(
                onClick = { onIntervalSelected(option.first) },
                modifier = Modifier.weight(1f)
            ) {
                Text(option.second)
            }
        }
    }

    Button(
        onClick = onPasteClick,
        modifier = Modifier
            .padding(top = 16.dp)
            .fillMaxWidth()
            .height(56.dp)
    ) {
        Text("從剪貼簿貼上")
    }

    Spacer(modifier = Modifier.height(12.dp))

    Button(
        onClick = onStartClick,
        modifier = Modifier
            .padding(top = 16.dp)
            .fillMaxWidth()
            .height(56.dp)
    ) {
        Text("更新並開始模擬")
    }
}

@Composable
fun WalkingModeContent(
    startCoordinateText: String,
    onStartCoordinateTextChange: (String) -> Unit,
    endCoordinateText: String,
    onEndCoordinateTextChange: (String) -> Unit,
    speedText: String,
    onSpeedTextChange: (String) -> Unit,
    onStartWalkingClick: () -> Unit
) {
    OutlinedTextField(
        value = startCoordinateText,
        onValueChange = onStartCoordinateTextChange,
        label = { Text("起點座標") },
        placeholder = { Text("25.033,121.564") },
        singleLine = true,
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 24.dp)
    )

    OutlinedTextField(
        value = endCoordinateText,
        onValueChange = onEndCoordinateTextChange,
        label = { Text("終點座標") },
        placeholder = { Text("25.034,121.565") },
        singleLine = true,
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 12.dp)
    )

    OutlinedTextField(
        value = speedText,
        onValueChange = onSpeedTextChange,
        label = { Text("速度 m/s") },
        placeholder = { Text("1.2") },
        singleLine = true,
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 12.dp)
    )

    Button(
        onClick = onStartWalkingClick,
        modifier = Modifier
            .padding(top = 16.dp)
            .fillMaxWidth()
            .height(56.dp)
    ) {
        Text("開始直線步行")
    }
}
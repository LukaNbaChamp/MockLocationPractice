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

class MainActivity : ComponentActivity() {

    private lateinit var mockLocationController: MockLocationController

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        mockLocationController = MockLocationController(this)

        setContent {
            var coordinateText by mutableStateOf("25.033964,121.564468")
            var statusText by mutableStateOf("請輸入座標，例如：25.001,120.002")

            MaterialTheme {
                Surface(
                    modifier = Modifier.fillMaxSize()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 32.dp),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "Mock Location Practice",
                            style = MaterialTheme.typography.titleLarge
                        )

                        OutlinedTextField(
                            value = coordinateText,
                            onValueChange = { coordinateText = it },
                            label = {
                                Text("緯度,經度")
                            },
                            placeholder = {
                                Text("25.001,120.002")
                            },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Number
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 30.dp)
                        )

                        Button(
                            onClick = {
                                val result = parseCoordinate(coordinateText)

                                if (result == null) {
                                    statusText = "格式錯誤，請輸入：25.001,120.002"
                                    return@Button
                                }

                                val latitude = result.first
                                val longitude = result.second

                                try {
                                    mockLocationController.setMockLocation(
                                        latitude = latitude,
                                        longitude = longitude
                                    )

                                    statusText = "已設定位置：$latitude, $longitude"
                                } catch (e: SecurityException) {
                                    statusText = "權限錯誤：請先在開發人員選項選擇此 App 作為模擬位置 App"
                                } catch (e: Exception) {
                                    statusText = "設定失敗：${e.message}"
                                }
                            },
                            modifier = Modifier
                                .padding(top = 30.dp)
                                .fillMaxWidth()
                                .height(56.dp)

                        ) {
                            Text("設定座標")
                        }
                        Spacer(modifier = Modifier.height(12.dp))

                        OutlinedButton(
                            onClick = {
                                mockLocationController.stopMockLocation()
                                statusText = "已停止模擬位置"
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(56.dp)
                        ) {
                            Text("停止模擬")
                        }

                        Text(
                            text = statusText,
                            modifier = Modifier.padding(top = 16.dp)
                        )
                    }
                }
            }
        }
    }

    private fun parseCoordinate(input: String): Pair<Double, Double>? {
        val cleanedInput = input
            .trim()
            .removePrefix("(")
            .removeSuffix(")")

        val parts = cleanedInput.split(",")

        if (parts.size != 2) {
            return null
        }

        val latitude = parts[0].trim().toDoubleOrNull()
        val longitude = parts[1].trim().toDoubleOrNull()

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
}
package com.example.myapplication.ui

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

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
        placeholder = { Text("24.7941252, 121.0130877") },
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
        label = { Text("移動速度 km/h") },
        placeholder = { Text("19") },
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
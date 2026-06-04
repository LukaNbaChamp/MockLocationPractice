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

import com.example.myapplication.components.ClearableOutlinedTextField
import androidx.compose.ui.text.input.KeyboardType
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
    ClearableOutlinedTextField(
        value = startCoordinateText,
        onValueChange = onStartCoordinateTextChange,
        labelText = "起點座標",
        placeholderText = "24.7941, 121.0130",
        keyboardType = KeyboardType.Decimal,
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 24.dp)
    )
    ClearableOutlinedTextField(
        value = endCoordinateText,
        onValueChange = onEndCoordinateTextChange,
        labelText = "終點座標",
        placeholderText = "25.034,121.565",
        keyboardType = KeyboardType.Decimal,
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 12.dp)
    )

    ClearableOutlinedTextField(
        value = speedText,
        onValueChange = onSpeedTextChange,
        labelText = "移動速度 km/h",
        placeholderText = "19",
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
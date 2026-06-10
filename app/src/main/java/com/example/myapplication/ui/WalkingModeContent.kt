package com.example.myapplication.ui

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.Row

import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.Switch

import androidx.compose.runtime.Composable

import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.Alignment

import com.example.myapplication.components.ClearableOutlinedTextField
import com.example.myapplication.components.CoordinateInputRow

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Arrangement


@Composable
fun WalkingModeContent(
    startCoordinateText: String,
    onStartCoordinateTextChange: (String) -> Unit,
    onPasteStartClick: () -> Unit,
    endCoordinateText: String,
    onEndCoordinateTextChange: (String) -> Unit,
    onPasteEndClick: () -> Unit,
    speedText: String,
    onSpeedTextChange: (String) -> Unit,
    isRoundTrip: Boolean,
    onRoundTripChange: (Boolean) -> Unit,
    onStartWalkingClick: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        CoordinateInputRow(
            value = startCoordinateText,
            onValueChange = onStartCoordinateTextChange,
            labelText = "起點座標",
            placeholderText = "24.794, 121.013",
            onPasteClick = onPasteStartClick
        )

        CoordinateInputRow(
            value = endCoordinateText,
            onValueChange = onEndCoordinateTextChange,
            labelText = "終點座標",
            placeholderText = "23.789, 121.010",
            onPasteClick = onPasteEndClick
        )

        ClearableOutlinedTextField(
            value = speedText,
            onValueChange = onSpeedTextChange,
            labelText = "移動速度 km/h",
            placeholderText = "18",
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp)
        )

        Button(
            onClick = onStartWalkingClick,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
        ) {
            Text("開始直線步行")
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("抵達後來回折返")

            Switch(
                checked = isRoundTrip,
                onCheckedChange = onRoundTripChange
            )
        }
    }
}
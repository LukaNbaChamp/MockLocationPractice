package com.example.myapplication.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton

import androidx.compose.foundation.layout.Box
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.foundation.layout.Column

import com.example.myapplication.components.CoordinateInputRow
import com.example.myapplication.components.ClearableOutlinedTextField
import androidx.compose.ui.text.input.KeyboardType
@Composable
fun PointModeContent(
    coordinateText: String,
    onCoordinateTextChange: (String) -> Unit,
    onClearCoordinateText: () -> Unit,
    selectedIntervalMillis: Long,
    onIntervalSelected: (Long) -> Unit,
    onPasteClick: () -> Unit,
    onStartClick: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        CoordinateInputRow(
            value = coordinateText,
            onValueChange = onCoordinateTextChange,
            labelText = "緯度,經度",
            placeholderText = "24.794,121.013",
            onPasteClick = onPasteClick
        )

        Button(
            onClick = onStartClick,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
        ) {
            Text("更新並開始模擬")
        }

        Spacer(modifier = Modifier.height(12.dp))
        Text("選擇更新頻率")

        // 原本的 DropdownMenu 更新頻率
        var expanded by remember { mutableStateOf(false) }

        val intervalOptions = listOf(
            1000L to "1 秒",
            2000L to "2 秒",
            5000L to "5 秒",
            10000L to "10 秒"
        )

        val selectedLabel = intervalOptions
            .firstOrNull { it.first == selectedIntervalMillis }
            ?.second ?: "${selectedIntervalMillis / 1000} 秒"

        Box(
            modifier = Modifier.fillMaxWidth()
        ) {
            OutlinedButton(
                onClick = { expanded = true },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("更新頻率：$selectedLabel ▼")
            }
            DropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false }
            ) {
                intervalOptions.forEach { option ->
                    DropdownMenuItem(
                        text = { Text(option.second) },
                        onClick = {
                            onIntervalSelected(option.first)
                            expanded = false
                        }
                    )
                }
            }
        }
    }
}
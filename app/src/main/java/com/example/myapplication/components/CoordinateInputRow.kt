package com.example.myapplication.components

import androidx.compose.runtime.Composable

import androidx.compose.material3.Text

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size

import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.unit.dp

import androidx.compose.material3.Button

@Composable
fun CoordinateInputRow(
    value: String,
    onValueChange: (String) -> Unit,
    labelText: String,
    placeholderText: String,
    onPasteClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        ClearableOutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            labelText = labelText,
            placeholderText = placeholderText,
            singleLine = true,
            modifier = Modifier
                .weight(1f)
                .height(64.dp)
        )

        Button(
            onClick = onPasteClick,
            modifier = Modifier
                .size(64.dp)
        ) {
            Text("貼上")
        }
    }
}
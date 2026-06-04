package com.example.myapplication


/*
- MainActivity
- 初始化 MockLocationController
- setContent
- 呼叫 MockLocationScreen()
*/

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.example.myapplication.ui.MockLocationScreen

class MainActivity : ComponentActivity() {

    private lateinit var mockLocationController: MockLocationController

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        mockLocationController = MockLocationController(this)

        setContent {
            MaterialTheme {
                Surface(
                    modifier = Modifier.fillMaxSize()
                ) {
                    MockLocationScreen(
                        mockLocationController = mockLocationController
                    )
                }
            }
        }
    }
}
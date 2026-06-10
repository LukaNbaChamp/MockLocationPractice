package com.example.myapplication.model

enum class WalkingEndMode {
    STOP_AT_END,
    ROUND_TRIP
}
/*
STOP_AT_END：起點 → 終點 → 停止
ROUND_TRIP：起點 → 終點 → 起點 → 終點，直到手動停止
*/
package com.example.myapplication.parser

import java.util.Locale

object CoordinateParser {
    fun parseCoordinate(input: String): Pair<Double, Double>? {
        return parseDecimalDegrees(input) ?: parseDmsCoordinate(input)
    }

    fun formatCoordinate(latitude: Double, longitude: Double): String {
        return String.format(Locale.US, "%.4f, %.4f", latitude, longitude)
    }

    private fun parseDecimalDegrees(input: String): Pair<Double, Double>? {
        // 從原本 MainActivity.kt 搬過來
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
        // 從原本 MainActivity.kt 搬過來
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
        // 從原本 MainActivity.kt 搬過來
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
}
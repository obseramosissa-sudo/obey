package com.example.ethiospot.utils

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Common formatting helpers for Ethiopian phone numbers, currency, and timestamps
 */
object Formatters {
    fun formatEthiopianPhoneNumber(phone: String): String {
        val cleaned = phone.replace(Regex("[^0-9+]"), "")
        return when {
            cleaned.startsWith("+251") && cleaned.length == 13 -> {
                "${cleaned.substring(0, 4)} ${cleaned.substring(4, 6)} ${cleaned.substring(6, 9)} ${cleaned.substring(9)}"
            }
            cleaned.startsWith("09") && cleaned.length == 10 -> {
                "${cleaned.substring(0, 2)} ${cleaned.substring(2, 5)} ${cleaned.substring(5)}"
            }
            cleaned.startsWith("07") && cleaned.length == 10 -> {
                "${cleaned.substring(0, 2)} ${cleaned.substring(2, 5)} ${cleaned.substring(5)}"
            }
            else -> phone
        }
    }

    fun formatPriceLevel(level: Int): String {
        return when (level) {
            1 -> "ETB • Budget"
            2 -> "ETB ETB • Moderate"
            3 -> "ETB ETB ETB • Upscale"
            4 -> "ETB ETB ETB ETB • Premium"
            else -> "Price on request"
        }
    }

    fun formatTimestamp(timestamp: Long): String {
        val sdf = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault())
        return sdf.format(Date(timestamp))
    }
}

package com.example.newsapp.utils

import java.text.SimpleDateFormat
import java.util.*

object DateFormatter {
    fun formatDate(dateString: String): String {
        return try {
            val parser = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.getDefault())
            parser.timeZone = TimeZone.getTimeZone("UTC")
            val date = parser.parse(dateString)

            val formatter = SimpleDateFormat("MMM dd, yyyy • HH:mm", Locale.getDefault())
            date?.let { formatter.format(it) } ?: dateString
        } catch (e: Exception) {
            dateString
        }
    }

    fun getTimeAgo(dateString: String): String {
        return try {
            val parser = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.getDefault())
            parser.timeZone = TimeZone.getTimeZone("UTC")
            val date = parser.parse(dateString) ?: return dateString

            val now = System.currentTimeMillis()
            val diff = now - date.time

            when {
                diff < 60000 -> "ახლახან"
                diff < 3600000 -> "${diff / 60000} წუთის წინ"
                diff < 86400000 -> "${diff / 3600000} საათის წინ"
                diff < 604800000 -> "${diff / 86400000} დღის წინ"
                else -> formatDate(dateString)
            }
        } catch (e: Exception) {
            dateString
        }
    }
}
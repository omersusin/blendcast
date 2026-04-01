package com.caelora.app.util

import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale

object DateUtils {

    private val timeFormatter = DateTimeFormatter.ofPattern("HH:mm", Locale.ENGLISH)
    private val dateFormatter = DateTimeFormatter.ofPattern("MMM d", Locale.ENGLISH)
    private val fullDateFormatter = DateTimeFormatter.ofPattern("EEEE, MMM d", Locale.ENGLISH)

    fun formatTime(isoString: String): String = try {
        val dateTime = parseDateTime(isoString)
        dateTime.format(timeFormatter)
    } catch (e: Exception) {
        isoString.takeLast(5)
    }

    fun formatDate(isoString: String): String = try {
        val dateTime = parseDateTime(isoString)
        dateTime.format(dateFormatter)
    } catch (e: Exception) {
        isoString.take(10)
    }

    fun formatFullDate(isoString: String): String = try {
        val dateTime = parseDateTime(isoString)
        dateTime.format(fullDateFormatter)
    } catch (e: Exception) {
        isoString
    }

    fun getDayName(isoString: String): String = try {
        val date = LocalDate.parse(isoString.take(10))
        val today = LocalDate.now()
        when (date) {
            today -> "Today"
            today.plusDays(1) -> "Tomorrow"
            else -> date.dayOfWeek.getDisplayName(TextStyle.SHORT, Locale.ENGLISH)
        }
    } catch (e: Exception) {
        isoString
    }

    fun getRelativeTime(timestampMs: Long): String {
        val diff = System.currentTimeMillis() - timestampMs
        val minutes = diff / 60_000
        return when {
            minutes < 1 -> "Just now"
            minutes < 60 -> "${minutes}m ago"
            minutes < 1440 -> "${minutes / 60}h ago"
            else -> "${minutes / 1440}d ago"
        }
    }

    fun isNightTime(
        sunriseIso: String? = null,
        sunsetIso: String? = null
    ): Boolean {
        val now = LocalTime.now()
        return if (sunriseIso != null && sunsetIso != null) {
            try {
                val sunrise = parseDateTime(sunriseIso).toLocalTime()
                val sunset = parseDateTime(sunsetIso).toLocalTime()
                now.isBefore(sunrise) || now.isAfter(sunset)
            } catch (e: Exception) {
                now.hour < 6 || now.hour >= 20
            }
        } else {
            now.hour < 6 || now.hour >= 20
        }
    }

    fun currentDateFormatted(): String {
        return LocalDate.now().format(fullDateFormatter)
    }

    private fun parseDateTime(isoString: String): LocalDateTime = try {
        LocalDateTime.parse(isoString, DateTimeFormatter.ISO_DATE_TIME)
    } catch (e: Exception) {
        try {
            val instant = Instant.parse(isoString)
            LocalDateTime.ofInstant(instant, ZoneId.systemDefault())
        } catch (e2: Exception) {
            LocalDateTime.parse(isoString.take(19))
        }
    }
}

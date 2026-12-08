package com.cta.pdrc.sendero.util

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

data class HeatmapDay(
    val isoDate: String,
    val isFuture: Boolean
)

data class HeatmapMonthLabel(
    val weekIndex: Int,
    val label: String
)

data class HeatmapGrid(
    val weeks: List<List<HeatmapDay>>,
    val monthLabels: List<HeatmapMonthLabel>
)

object DateUtils {

    private val spanishLocale = Locale.forLanguageTag("es-ES")
    private val isoFormat: SimpleDateFormat
        get() = SimpleDateFormat("yyyy-MM-dd", Locale.US)

    private val monthShortNames = listOf(
        "Ene", "Feb", "Mar", "Abr", "May", "Jun",
        "Jul", "Ago", "Sep", "Oct", "Nov", "Dic"
    )

    fun todayIsoDate(): String {
        return isoFormat.format(Calendar.getInstance().time)
    }

    fun formatTodaySpanish(): String {
        return formatFullSpanishDate(todayIsoDate())
    }

    fun formatFullSpanishDate(isoDate: String): String {
        return try {
            val date = isoFormat.parse(isoDate) ?: return isoDate
            val formatter = SimpleDateFormat("EEEE, d 'de' MMMM", spanishLocale)
            val raw = formatter.format(date)
            raw.replaceFirstChar { ch ->
                if (ch.isLowerCase()) ch.titlecase(spanishLocale) else ch.toString()
            }
        } catch (_: Exception) {
            isoDate
        }
    }

    fun formatDurationSeconds(totalSeconds: Int): String {
        val safe = totalSeconds.coerceAtLeast(0)
        val minutes = safe / 60
        val seconds = safe % 60
        return String.format(Locale.US, "%d:%02d", minutes, seconds)
    }

    fun buildHeatmapGrid(numWeeks: Int = 12): HeatmapGrid {
        val today = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val todayMillis = today.timeInMillis

        // End of the current week (Sunday)
        val endOfWeek = (today.clone() as Calendar).apply {
            val dayOfWeek = get(Calendar.DAY_OF_WEEK)
            val daysUntilSunday = if (dayOfWeek == Calendar.SUNDAY) 0 else (8 - dayOfWeek)
            add(Calendar.DAY_OF_YEAR, daysUntilSunday)
        }

        // Start of the grid (Monday, numWeeks - 1 weeks earlier)
        val cursor = (endOfWeek.clone() as Calendar).apply {
            add(Calendar.DAY_OF_YEAR, -(numWeeks * 7 - 1))
        }

        val weeks = mutableListOf<List<HeatmapDay>>()
        val monthLabels = mutableListOf<HeatmapMonthLabel>()
        var lastMonth = -1

        for (weekIdx in 0 until numWeeks) {
            val weekDays = mutableListOf<HeatmapDay>()
            val weekMonth = cursor.get(Calendar.MONTH)
            if (weekMonth != lastMonth) {
                monthLabels.add(HeatmapMonthLabel(weekIdx, monthShortNames[weekMonth]))
                lastMonth = weekMonth
            }

            for (dayIdx in 0 until 7) {
                val iso = isoFormat.format(cursor.time)
                val isFuture = cursor.timeInMillis > todayMillis
                weekDays.add(HeatmapDay(isoDate = iso, isFuture = isFuture))
                cursor.add(Calendar.DAY_OF_YEAR, 1)
            }
            weeks.add(weekDays)
        }

        return HeatmapGrid(weeks = weeks, monthLabels = monthLabels)
    }
}

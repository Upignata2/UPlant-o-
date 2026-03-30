package com.example.escalaplantao

import java.time.Duration
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

data class ShiftSchedule(
    val workHours: Int,
    val restHours: Int,
)

data class DutyEntry(
    val start: LocalDateTime,
    val end: LocalDateTime,
)

object ShiftEngine {
    private val formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm", Locale("pt", "BR"))

    fun buildYearPlan(
        schedule: ShiftSchedule,
        firstShiftStart: LocalDateTime,
        year: Int,
    ): List<DutyEntry> {
        require(schedule.workHours > 0) { "Horas de trabalho precisam ser > 0" }
        require(schedule.restHours >= 0) { "Horas de descanso precisam ser >= 0" }

        val result = mutableListOf<DutyEntry>()
        var cursor = firstShiftStart

        val startOfYear = LocalDate.of(year, 1, 1).atStartOfDay()
        val endOfYear = LocalDate.of(year, 12, 31).atTime(23, 59, 59)

        while (cursor <= endOfYear) {
            val shiftEnd = cursor.plusHours(schedule.workHours.toLong())
            if (shiftEnd >= startOfYear) {
                result += DutyEntry(start = cursor, end = shiftEnd)
            }
            cursor = shiftEnd.plusHours(schedule.restHours.toLong())
        }

        return result
    }

    fun label(entry: DutyEntry): String {
        val durationHours = Duration.between(entry.start, entry.end).toHours()
        return "${entry.start.format(formatter)} → ${entry.end.format(formatter)} (${durationHours}h)"
    }
}

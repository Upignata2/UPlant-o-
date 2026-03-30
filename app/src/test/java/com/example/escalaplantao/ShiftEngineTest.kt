package com.example.escalaplantao

import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDateTime

class ShiftEngineTest {
    @Test
    fun createsPlanForWholeYear() {
        val result = ShiftEngine.buildYearPlan(
            schedule = ShiftSchedule(workHours = 24, restHours = 72),
            firstShiftStart = LocalDateTime.of(2026, 1, 1, 7, 0),
            year = 2026,
        )

        assertTrue(result.isNotEmpty())
        assertTrue(result.first().start.year <= 2026)
        assertTrue(result.last().start.year <= 2026)
    }
}

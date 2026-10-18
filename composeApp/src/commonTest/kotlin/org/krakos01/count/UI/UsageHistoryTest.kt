package org.krakos01.count.UI

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlinx.datetime.LocalDate

class UsageHistoryTest {
    @Test
    fun leapYearHasEveryDayExactlyOnceInWeekdayRows() {
        val weeks = calendarWeeks(2024)
        val dates = weeks.flatten().filterNotNull()
        assertEquals(366, dates.size)
        assertEquals(366, dates.toSet().size)
        assertTrue(LocalDate(2024, 2, 29) in dates)
        weeks.forEach { week ->
            assertEquals(7, week.size)
            week.forEachIndexed { index, date ->
                if (date != null) assertEquals(date.dayOfWeek.ordinal, index)
            }
        }
    }

    @Test
    fun sundayStartAndYearEndArePadded() {
        val weeks = calendarWeeks(2023)
        assertEquals(List(6) { null }, weeks.first().take(6))
        assertEquals(LocalDate(2023, 1, 1), weeks.first().last())
        assertEquals(365, weeks.flatten().filterNotNull().size)
        assertEquals(LocalDate(2023, 12, 31), weeks.last().last())
    }
}

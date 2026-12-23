package com.movtery.zalithlauncher.utils.festival

import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate

class SeasonFestivalTest {
    private fun on(year: Int, month: Int, day: Int) =
        getTodayFestivals(LocalDate.of(year, month, day), containsChinese = false)

    @Test
    fun seasonsFollowTheDate() {
        assertEquals(listOf(Festival.CHRISTMAS, Festival.WINTER), on(2026, 12, 1))
        assertEquals(listOf(Festival.RAMADAN), on(2027, 3, 1))
        assertEquals(listOf(Festival.SUMMER), on(2027, 7, 1))
        assertEquals(emptyList<Festival>(), on(2027, 5, 1))
    }
}

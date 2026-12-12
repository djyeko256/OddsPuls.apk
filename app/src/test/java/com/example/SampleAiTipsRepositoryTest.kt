package com.example

import com.example.data.ai.SampleAiTipsRepository
import com.example.model.OddsTarget
import com.example.model.SportFilter
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertTrue
import org.junit.Test

class SampleAiTipsRepositoryTest {
    private val repository = SampleAiTipsRepository()

    @Test
    fun `odd 5 slip reaches at least 5x combined odds across all sports`() = runTest {
        for (sport in SportFilter.entries) {
            val slip = repository.generateDailySlip(
                dateKey = "2026-12-12",
                displayDate = "Sat, Dec 12",
                oddsTarget = OddsTarget.ODD_5,
                sportFilter = sport
            ).getOrThrow()

            assertTrue("Expected sample mode", slip.isSampleMode)
            assertTrue("Expected >= 5.0 odds for $sport, got ${slip.combinedOdds}", slip.combinedOdds >= 5.0)
            assertTrue("Expected 3-4 legs for Odd 5", slip.legs.size in 3..4)
        }
    }

    @Test
    fun `odd 10 slip reaches at least 10x combined odds across all sports`() = runTest {
        for (sport in SportFilter.entries) {
            val slip = repository.generateDailySlip(
                dateKey = "2026-12-12",
                displayDate = "Sat, Dec 12",
                oddsTarget = OddsTarget.ODD_10,
                sportFilter = sport
            ).getOrThrow()

            assertTrue("Expected sample mode", slip.isSampleMode)
            assertTrue("Expected >= 10.0 odds for $sport, got ${slip.combinedOdds}", slip.combinedOdds >= 10.0)
            assertTrue("Expected 5-6 legs for Odd 10", slip.legs.size in 5..6)
        }
    }
}

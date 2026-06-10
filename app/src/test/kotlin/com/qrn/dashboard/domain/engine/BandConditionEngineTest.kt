package com.qrn.dashboard.domain.engine

import com.qrn.dashboard.domain.model.*
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.CsvSource
import java.time.Instant

class BandConditionEngineTest {

    private val engine = BandConditionEngine()

    private fun reading(sfi: Int = 150, kIndex: Int = 2, aIndex: Int = 5, ssn: Int = 100) =
        SolarReading(
            timestamp = Instant.now(),
            sfi = sfi, kIndex = kIndex, aIndex = aIndex, ssn = ssn,
            xrayClass = null, source = DataSource.MERGED,
        )

    @Test
    fun `compute returns one entry per HfBand`() {
        val result = engine.compute(reading(), localHour = 12)
        assertEquals(HfBand.entries.size, result.size)
        assertEquals(HfBand.entries.toSet(), result.map { it.band }.toSet())
    }

    @Test
    fun `all conditions are UNCHANGED delta from engine`() {
        engine.compute(reading(), 12).forEach { assertEquals(ConditionDelta.UNCHANGED, it.delta) }
    }

    @ParameterizedTest
    @CsvSource(
        "200, 0, 12, M10, EXCELLENT",
        "180, 0, 12, M15, EXCELLENT",
        "150, 0,  6, M10, GOOD",
        " 70, 0, 12, M10, FAIR",
        " 50, 5, 12, M10, POOR",
    )
    fun `score maps to correct ConditionLevel`(
        sfi: Int, kIndex: Int, hour: Int, bandName: String, expectedLevel: String,
    ) {
        val band   = HfBand.valueOf(bandName)
        val result = engine.compute(reading(sfi = sfi, kIndex = kIndex), localHour = hour)
        val actual = result.first { it.band == band }.level
        assertEquals(ConditionLevel.valueOf(expectedLevel), actual)
    }

    @Test
    fun `polar path receives 2x K penalty at K=4`() {
        val r      = reading(sfi = 100, kIndex = 4)
        val result = engine.compute(r, localHour = 12)
        val m160   = result.first { it.band == HfBand.M160 }
        val m20    = result.first { it.band == HfBand.M20 }
        // Both start at similar base; M160 gets 2× K penalty so must be lower or equal level
        assertTrue(m160.level.ordinal <= m20.level.ordinal)
    }

    @Test
    fun `K=3 half penalty: M160 worse than K=2 but better than K=4`() {
        val r2 = engine.compute(reading(sfi = 100, kIndex = 2), 3).first { it.band == HfBand.M160 }
        val r3 = engine.compute(reading(sfi = 100, kIndex = 3), 3).first { it.band == HfBand.M160 }
        val r4 = engine.compute(reading(sfi = 100, kIndex = 4), 3).first { it.band == HfBand.M160 }
        assertTrue(r3.level.ordinal <= r2.level.ordinal) // K=3 ≤ K=2 in quality
        assertTrue(r4.level.ordinal <= r3.level.ordinal) // K=4 ≤ K=3 in quality
    }

    @Test
    fun `night hours boost M160`() {
        val night = engine.compute(reading(sfi = 100), localHour = 22).first { it.band == HfBand.M160 }
        val noon  = engine.compute(reading(sfi = 100), localHour = 12).first { it.band == HfBand.M160 }
        assertTrue(night.level.ordinal >= noon.level.ordinal)
    }

    @Test
    fun `midday hours boost M10`() {
        val noon  = engine.compute(reading(sfi = 150), localHour = 12).first { it.band == HfBand.M10 }
        val night = engine.compute(reading(sfi = 150), localHour = 2).first  { it.band == HfBand.M10 }
        assertTrue(noon.level.ordinal >= night.level.ordinal)
    }

    @Test
    fun `reasoning list is non-empty for every band`() {
        engine.compute(reading(), 12).forEach { assertTrue(it.reasoning.isNotEmpty()) }
    }

    @Test
    fun `score boundary 85 maps to EXCELLENT`() {
        // SFI=200 (base 80 for M10) + midday +15 = 95 → EXCELLENT
        val result = engine.compute(reading(sfi = 200, kIndex = 0), localHour = 12)
        assertEquals(ConditionLevel.EXCELLENT, result.first { it.band == HfBand.M10 }.level)
    }

    @Test
    fun `score boundary 60 maps to GOOD`() {
        // M10 at SFI=150: base = (150/200)*80 = 60, no penalty, no time bonus → 60 = GOOD
        val result = engine.compute(reading(sfi = 150, kIndex = 0), localHour = 8)
        assertEquals(ConditionLevel.GOOD, result.first { it.band == HfBand.M10 }.level)
    }
}

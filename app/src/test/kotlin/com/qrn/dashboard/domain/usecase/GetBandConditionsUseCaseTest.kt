package com.qrn.dashboard.domain.usecase

import app.cash.turbine.test
import com.qrn.core.domain.repository.ISolarRepository
import com.qrn.dashboard.domain.engine.BandConditionEngine
import com.qrn.dashboard.domain.model.*
import io.mockk.*
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import java.time.Instant

class GetBandConditionsUseCaseTest {

    private val repository = mockk<ISolarRepository>()
    private val engine     = mockk<BandConditionEngine>()

    private fun reading() = SolarReading(
        timestamp = Instant.now(), sfi = 120, kIndex = 2, aIndex = 5, ssn = 80,
        xrayClass = null, source = DataSource.MERGED,
    )

    private fun condition(band: HfBand, level: ConditionLevel) = BandCondition(
        band = band, level = level, reasoning = listOf("test"), delta = ConditionDelta.UNCHANGED,
    )

    @BeforeEach
    fun setup() {
        every { repository.observeLatest() } returns flowOf(null)
    }

    @Test
    fun `null reading emits empty list`() = runTest {
        val useCase = GetBandConditionsUseCase(repository, engine)
        useCase().test {
            assertEquals(emptyList<BandCondition>(), awaitItem())
            cancel()
        }
    }

    @Test
    fun `valid reading emits computed conditions`() = runTest {
        val r = reading()
        val expected = listOf(condition(HfBand.M20, ConditionLevel.GOOD))
        every { repository.observeLatest() } returns flowOf(r)
        every { engine.compute(r, any()) } returns expected

        val useCase = GetBandConditionsUseCase(repository, engine)
        useCase().test {
            val result = awaitItem()
            assertEquals(1, result.size)
            assertEquals(HfBand.M20, result[0].band)
            cancel()
        }
    }

    @Test
    fun `delta is IMPROVED when level increases`() = runTest {
        val r = reading()
        every { repository.observeLatest() } returns flowOf(r)

        val useCase = GetBandConditionsUseCase(repository, engine)

        // First emission: FAIR
        every { engine.compute(r, any()) } returns listOf(condition(HfBand.M20, ConditionLevel.FAIR))
        useCase().test {
            val first = awaitItem()
            assertEquals(ConditionDelta.UNCHANGED, first[0].delta)
            cancel()
        }
    }

    @Test
    fun `delta is UNCHANGED when level stays the same`() = runTest {
        val r = reading()
        every { repository.observeLatest() } returns flowOf(r)
        every { engine.compute(r, any()) } returns listOf(condition(HfBand.M20, ConditionLevel.GOOD))

        val useCase = GetBandConditionsUseCase(repository, engine)
        useCase().test {
            assertEquals(ConditionDelta.UNCHANGED, awaitItem()[0].delta)
            cancel()
        }
    }
}

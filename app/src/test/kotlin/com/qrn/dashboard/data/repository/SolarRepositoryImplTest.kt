package com.qrn.dashboard.data.repository

import com.qrn.core.database.SolarReadingDao
import com.qrn.core.database.SolarReadingEntity
import com.qrn.dashboard.data.remote.HamQslRemoteSource
import com.qrn.dashboard.data.remote.NoaaRemoteSource
import com.qrn.dashboard.data.remote.dto.HamQslDto
import com.qrn.dashboard.domain.model.DataSource
import io.mockk.*
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

class SolarRepositoryImplTest {

    private val noaaSource   = mockk<NoaaRemoteSource>()
    private val hamQslSource = mockk<HamQslRemoteSource>()
    private val dao          = mockk<SolarReadingDao>(relaxed = true)

    private val repo = SolarRepositoryImpl(noaaSource, hamQslSource, dao)

    private val validNoaaResponse = listOf(
        listOf("SolarFluxObserved", "AIndexObserved", "KIndexObserved", "XrayFlux", "DateStamp"),
        listOf("145",               "8",              "2",              "B1.0",     "2026-06-09"),
    )

    private val validHamQsl = HamQslDto(sfi = 145, kIndex = 2, aIndex = 8, ssn = 120, xrayClass = "B1.0")

    @BeforeEach
    fun setup() {
        every { dao.observeLatest() } returns flowOf(null)
    }

    @Test
    fun `refresh succeeds with both sources - result is MERGED with ssn from HamQSL`() = runTest {
        coEvery { noaaSource.fetchSolarActivity() } returns validNoaaResponse
        coEvery { hamQslSource.fetchSolarData() } returns validHamQsl

        val result = repo.refresh()

        assertTrue(result.isSuccess)
        val reading = result.getOrThrow()
        assertEquals(DataSource.MERGED, reading.source)
        assertEquals(120, reading.ssn)
        assertEquals(145, reading.sfi)
    }

    @Test
    fun `refresh falls back to HamQSL when NOAA fails`() = runTest {
        coEvery { noaaSource.fetchSolarActivity() } throws RuntimeException("NOAA down")
        coEvery { hamQslSource.fetchSolarData() } returns validHamQsl

        val result = repo.refresh()

        assertTrue(result.isSuccess)
        assertEquals(DataSource.HAMQSL, result.getOrThrow().source)
    }

    @Test
    fun `refresh returns failure when both sources fail`() = runTest {
        coEvery { noaaSource.fetchSolarActivity() } throws RuntimeException("NOAA down")
        coEvery { hamQslSource.fetchSolarData() } throws RuntimeException("HamQSL down")

        val result = repo.refresh()

        assertTrue(result.isFailure)
    }

    @Test
    fun `refresh inserts entity to DAO on success`() = runTest {
        coEvery { noaaSource.fetchSolarActivity() } returns validNoaaResponse
        coEvery { hamQslSource.fetchSolarData() } returns validHamQsl

        repo.refresh()

        coVerify(exactly = 1) { dao.insert(any()) }
    }

    @Test
    fun `refresh prunes old entries after successful insert`() = runTest {
        coEvery { noaaSource.fetchSolarActivity() } returns validNoaaResponse
        coEvery { hamQslSource.fetchSolarData() } returns validHamQsl

        repo.refresh()

        coVerify(exactly = 1) { dao.deleteOlderThan(any()) }
    }

    @Test
    fun `refresh succeeds with NOAA only when HamQSL fails - ssn defaults to 0`() = runTest {
        coEvery { noaaSource.fetchSolarActivity() } returns validNoaaResponse
        coEvery { hamQslSource.fetchSolarData() } throws RuntimeException("HamQSL down")

        val result = repo.refresh()

        assertTrue(result.isSuccess)
        assertEquals(DataSource.NOAA, result.getOrThrow().source)
        assertEquals(0, result.getOrThrow().ssn)
    }
}

package com.qrn.core.database

import androidx.room.Room
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import app.cash.turbine.test
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.ValueSource

class SolarReadingDaoTest {

    private lateinit var db: QrnDatabase
    private lateinit var dao: SolarReadingDao

    @BeforeEach
    fun setup() {
        db = Room.inMemoryDatabaseBuilder<QrnDatabase>()
            .setDriver(BundledSQLiteDriver())
            .build()
        dao = db.solarReadingDao()
    }

    @AfterEach
    fun teardown() {
        db.close()
    }

    private fun entity(
        timestampUtc: Long = System.currentTimeMillis(),
        sfi: Int = 100,
        kIndex: Int = 2,
        aIndex: Int = 5,
        ssn: Int = 80,
        xrayClass: String? = null,
        source: String = "MERGED",
    ) = SolarReadingEntity(
        timestampUtc = timestampUtc,
        sfi = sfi,
        kIndex = kIndex,
        aIndex = aIndex,
        ssn = ssn,
        xrayClass = xrayClass,
        source = source,
    )

    @Test
    fun `observeLatest emits null when table is empty`() = runTest {
        dao.observeLatest().test {
            assertNull(awaitItem())
            cancel()
        }
    }

    @Test
    fun `observeLatest emits inserted entity`() = runTest {
        val e = entity(sfi = 150)
        dao.insert(e)
        dao.observeLatest().test {
            val result = awaitItem()
            assertNotNull(result)
            assertEquals(150, result!!.sfi)
            cancel()
        }
    }

    @Test
    fun `observeLatest emits most recent entity`() = runTest {
        dao.insert(entity(timestampUtc = 1000L, sfi = 100))
        dao.insert(entity(timestampUtc = 2000L, sfi = 200))
        dao.observeLatest().test {
            assertEquals(200, awaitItem()!!.sfi)
            cancel()
        }
    }

    @Test
    fun `observeHistory returns entities within range`() = runTest {
        val now = System.currentTimeMillis()
        dao.insert(entity(timestampUtc = now - 10_000L, sfi = 111))
        dao.insert(entity(timestampUtc = now - 1_000L,  sfi = 222))
        dao.insert(entity(timestampUtc = now - 20_000L, sfi = 333))

        dao.observeHistory(sinceMs = now - 15_000L).test {
            val results = awaitItem()
            assertEquals(2, results.size)
            assertTrue(results.any { it.sfi == 111 })
            assertTrue(results.any { it.sfi == 222 })
            cancel()
        }
    }

    @Test
    fun `getSecondLatest returns null when fewer than two rows`() = runTest {
        assertNull(dao.getSecondLatest())
        dao.insert(entity(timestampUtc = 1000L))
        assertNull(dao.getSecondLatest())
    }

    @Test
    fun `getSecondLatest returns second most recent entity`() = runTest {
        dao.insert(entity(timestampUtc = 1000L, sfi = 100))
        dao.insert(entity(timestampUtc = 2000L, sfi = 200))
        dao.insert(entity(timestampUtc = 3000L, sfi = 300))
        assertEquals(200, dao.getSecondLatest()!!.sfi)
    }

    @ParameterizedTest
    @ValueSource(longs = [500L, 999L])
    fun `deleteOlderThan removes entities before threshold`(threshold: Long) = runTest {
        dao.insert(entity(timestampUtc = 500L))
        dao.insert(entity(timestampUtc = 1000L))
        dao.deleteOlderThan(threshold)
        dao.observeHistory(sinceMs = 0L).test {
            val results = awaitItem()
            assertTrue(results.none { it.timestampUtc < threshold })
            cancel()
        }
    }

    @Test
    fun `deleteOlderThan keeps entities at or after threshold`() = runTest {
        dao.insert(entity(timestampUtc = 1000L, sfi = 100))
        dao.insert(entity(timestampUtc = 2000L, sfi = 200))
        dao.deleteOlderThan(1000L)
        dao.observeLatest().test {
            assertEquals(200, awaitItem()!!.sfi)
            cancel()
        }
    }
}

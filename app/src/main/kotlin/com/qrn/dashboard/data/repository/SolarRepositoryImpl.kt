package com.qrn.dashboard.data.repository

import com.qrn.core.database.SolarReadingDao
import com.qrn.core.domain.repository.ISolarRepository
import com.qrn.dashboard.data.remote.HamQslRemoteSource
import com.qrn.dashboard.data.remote.NoaaRemoteSource
import com.qrn.dashboard.domain.model.SolarReading
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.Instant
import java.time.temporal.ChronoUnit
import javax.inject.Inject

class SolarRepositoryImpl @Inject constructor(
    private val noaaSource: NoaaRemoteSource,
    private val hamQslSource: HamQslRemoteSource,
    private val dao: SolarReadingDao,
) : ISolarRepository {

    override fun observeLatest(): Flow<SolarReading?> =
        dao.observeLatest().map { it?.toDomain() }

    override fun observeHistory(days: Int): Flow<List<SolarReading>> {
        val sinceMs = Instant.now().minus(days.toLong(), ChronoUnit.DAYS).toEpochMilli()
        return dao.observeHistory(sinceMs).map { list -> list.map { it.toDomain() } }
    }

    override suspend fun refresh(): Result<SolarReading> = runCatching {
        coroutineScope {
            val noaaDeferred   = async { runCatching { noaaSource.fetchSolarActivity() } }
            val hamQslDeferred = async { runCatching { hamQslSource.fetchSolarData() } }

            val noaaResult   = noaaDeferred.await()
            val hamQslResult = hamQslDeferred.await()

            val reading = when {
                noaaResult.isSuccess && hamQslResult.isSuccess -> {
                    val partial = noaaResult.getOrThrow().toPartialReading()
                        ?: hamQslResult.getOrThrow().toSolarReading()
                    hamQslResult.getOrThrow().mergeInto(partial)
                }
                noaaResult.isSuccess -> {
                    noaaResult.getOrThrow().toPartialReading()
                        ?: error("NOAA response could not be parsed")
                }
                hamQslResult.isSuccess -> hamQslResult.getOrThrow().toSolarReading()
                else -> throw noaaResult.exceptionOrNull()!!
            }

            dao.insert(reading.toEntity())
            val pruneMs = Instant.now().minus(30L, ChronoUnit.DAYS).toEpochMilli()
            dao.deleteOlderThan(pruneMs)

            reading
        }
    }
}

package com.qrn.core.database

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface SolarReadingDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: SolarReadingEntity)

    @Query("SELECT * FROM solar_readings ORDER BY timestampUtc DESC LIMIT 1")
    fun observeLatest(): Flow<SolarReadingEntity?>

    @Query("SELECT * FROM solar_readings WHERE timestampUtc >= :sinceMs ORDER BY timestampUtc ASC")
    fun observeHistory(sinceMs: Long): Flow<List<SolarReadingEntity>>

    @Query("SELECT * FROM solar_readings ORDER BY timestampUtc DESC LIMIT 1 OFFSET 1")
    suspend fun getSecondLatest(): SolarReadingEntity?

    @Query("DELETE FROM solar_readings WHERE timestampUtc < :epochMs")
    suspend fun deleteOlderThan(epochMs: Long)
}

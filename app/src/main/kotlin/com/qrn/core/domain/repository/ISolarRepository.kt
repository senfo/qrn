package com.qrn.core.domain.repository

import com.qrn.dashboard.domain.model.SolarReading
import kotlinx.coroutines.flow.Flow

interface ISolarRepository {
    fun observeLatest(): Flow<SolarReading?>
    fun observeHistory(days: Int): Flow<List<SolarReading>>
    suspend fun refresh(): Result<SolarReading>
}

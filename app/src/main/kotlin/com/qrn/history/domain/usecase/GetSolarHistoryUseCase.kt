package com.qrn.history.domain.usecase

import com.qrn.core.domain.repository.ISolarRepository
import com.qrn.dashboard.domain.model.SolarReading
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetSolarHistoryUseCase @Inject constructor(
    private val repository: ISolarRepository,
) {
    operator fun invoke(): Flow<List<SolarReading>> = repository.observeHistory(days = 7)
}

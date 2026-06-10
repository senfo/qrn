package com.qrn.dashboard.domain.usecase

import com.qrn.core.domain.repository.ISolarRepository
import com.qrn.dashboard.domain.model.SolarReading
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetCurrentSolarDataUseCase @Inject constructor(
    private val repository: ISolarRepository,
) {
    operator fun invoke(): Flow<SolarReading?> = repository.observeLatest()
}

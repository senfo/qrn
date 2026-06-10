package com.qrn.dashboard.domain.usecase

import com.qrn.core.domain.repository.ISolarRepository
import javax.inject.Inject

class RefreshSolarDataUseCase @Inject constructor(
    private val repository: ISolarRepository,
) {
    suspend operator fun invoke(): Result<Unit> =
        repository.refresh().map { }
}

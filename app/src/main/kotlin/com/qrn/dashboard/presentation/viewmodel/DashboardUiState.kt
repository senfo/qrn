package com.qrn.dashboard.presentation.viewmodel

import com.qrn.dashboard.domain.model.BandCondition
import com.qrn.dashboard.domain.model.HfBand
import com.qrn.dashboard.domain.model.SolarReading

data class DashboardUiState(
    val solarReading: SolarReading? = null,
    val bandConditions: List<BandCondition> = emptyList(),
    val isLoading: Boolean = false,
    val isOffline: Boolean = false,
    val isStale: Boolean = false,
    val error: String? = null,
    val selectedBand: HfBand? = null,
)

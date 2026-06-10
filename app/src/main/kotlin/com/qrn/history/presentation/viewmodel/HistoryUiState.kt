package com.qrn.history.presentation.viewmodel

import com.qrn.dashboard.domain.model.BandCondition
import com.qrn.dashboard.domain.model.SolarReading

data class HistoryUiState(
    val readings: List<SolarReading> = emptyList(),
    val selectedReading: SolarReading? = null,
    val bandConditionsAtSelected: List<BandCondition>? = null,
    val isEmpty: Boolean = true,
)

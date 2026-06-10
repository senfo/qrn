package com.qrn.history.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.qrn.dashboard.domain.model.SolarReading
import com.qrn.dashboard.domain.usecase.GetBandConditionsForReadingUseCase
import com.qrn.history.domain.usecase.GetSolarHistoryUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import javax.inject.Inject

@HiltViewModel
class HistoryViewModel @Inject constructor(
    getHistory: GetSolarHistoryUseCase,
    private val getBandConditions: GetBandConditionsForReadingUseCase,
) : ViewModel() {

    private val _selectedReading = MutableStateFlow<SolarReading?>(null)

    val uiState: StateFlow<HistoryUiState> = combine(
        getHistory(),
        _selectedReading,
    ) { readings, selected ->
        val conditions = selected?.let { getBandConditions(it) }
        HistoryUiState(
            readings                = readings,
            selectedReading         = selected,
            bandConditionsAtSelected = conditions,
            isEmpty                 = readings.size < 2,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), HistoryUiState())

    fun selectReading(reading: SolarReading) {
        _selectedReading.value = reading
    }
}

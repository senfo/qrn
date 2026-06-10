package com.qrn.dashboard.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.qrn.core.connectivity.ConnectivityStatus
import com.qrn.core.connectivity.IConnectivityObserver
import com.qrn.dashboard.domain.model.HfBand
import com.qrn.dashboard.domain.usecase.GetBandConditionsUseCase
import com.qrn.dashboard.domain.usecase.GetCurrentSolarDataUseCase
import com.qrn.dashboard.domain.usecase.RefreshSolarDataUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.temporal.ChronoUnit
import javax.inject.Inject

@HiltViewModel
class DashboardViewModel @Inject constructor(
    getSolarData: GetCurrentSolarDataUseCase,
    getBandConditions: GetBandConditionsUseCase,
    private val refresh: RefreshSolarDataUseCase,
    connectivity: IConnectivityObserver,
) : ViewModel() {

    private val _selectedBand = MutableStateFlow<HfBand?>(null)
    private val _error        = MutableStateFlow<String?>(null)
    private val _isLoading    = MutableStateFlow(false)

    val uiState: StateFlow<DashboardUiState> = combine(
        getSolarData(),
        getBandConditions(),
        connectivity.observe(),
        _selectedBand,
        _error,
        _isLoading,
    ) { args ->
        @Suppress("UNCHECKED_CAST")
        val reading     = args[0] as? com.qrn.dashboard.domain.model.SolarReading
        val conditions  = args[1] as? List<*>
        val status      = args[2] as ConnectivityStatus
        val selected    = args[3] as? HfBand
        val error       = args[4] as? String
        val loading     = args[5] as Boolean
        val stale = reading != null &&
            ChronoUnit.HOURS.between(reading.timestamp, Instant.now()) >= 24

        DashboardUiState(
            solarReading   = reading,
            bandConditions = conditions?.filterIsInstance<com.qrn.dashboard.domain.model.BandCondition>() ?: emptyList(),
            isLoading      = loading,
            isOffline      = status == ConnectivityStatus.UNAVAILABLE,
            isStale        = stale,
            error          = error,
            selectedBand   = selected,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), DashboardUiState())

    fun refresh() {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            refresh.invoke().onFailure { _error.value = it.message ?: "Refresh failed" }
            _isLoading.value = false
        }
    }

    fun selectBand(band: HfBand?) {
        _selectedBand.value = band
    }
}

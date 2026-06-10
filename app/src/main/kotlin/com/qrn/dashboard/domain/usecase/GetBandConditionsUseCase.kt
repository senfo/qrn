package com.qrn.dashboard.domain.usecase

import com.qrn.core.domain.repository.ISolarRepository
import com.qrn.dashboard.domain.engine.BandConditionEngine
import com.qrn.dashboard.domain.model.BandCondition
import com.qrn.dashboard.domain.model.ConditionDelta
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import java.time.LocalTime
import javax.inject.Inject

class GetBandConditionsUseCase @Inject constructor(
    private val repository: ISolarRepository,
    private val engine: BandConditionEngine,
) {
    private val previous = MutableStateFlow<List<BandCondition>>(emptyList())

    operator fun invoke(): Flow<List<BandCondition>> =
        combine(repository.observeLatest(), hourFlow()) { reading, hour ->
            if (reading == null) return@combine emptyList()
            val current = engine.compute(reading, hour).map { condition ->
                val prevLevel = previous.value.firstOrNull { it.band == condition.band }?.level
                val delta = when {
                    prevLevel == null                         -> ConditionDelta.UNCHANGED
                    condition.level.ordinal > prevLevel.ordinal -> ConditionDelta.IMPROVED
                    condition.level.ordinal < prevLevel.ordinal -> ConditionDelta.DEGRADED
                    else                                     -> ConditionDelta.UNCHANGED
                }
                condition.copy(delta = delta)
            }
            previous.value = current
            current
        }

    private fun hourFlow(): Flow<Int> = flow {
        while (true) {
            emit(LocalTime.now().hour)
            delay(60_000L)
        }
    }.distinctUntilChanged()
}

package com.qrn.dashboard.domain.usecase

import com.qrn.dashboard.domain.engine.BandConditionEngine
import com.qrn.dashboard.domain.model.BandCondition
import com.qrn.dashboard.domain.model.SolarReading
import java.time.LocalTime
import javax.inject.Inject

class GetBandConditionsForReadingUseCase @Inject constructor(
    private val engine: BandConditionEngine,
) {
    operator fun invoke(
        reading: SolarReading,
        localHour: Int = LocalTime.now().hour,
    ): List<BandCondition> = engine.compute(reading, localHour)
}

package com.qrn.dashboard.domain.model

data class BandCondition(
    val band: HfBand,
    val level: ConditionLevel,
    val reasoning: List<String>,
    val delta: ConditionDelta,
)

package com.qrn.dashboard.domain.model

import java.time.Instant

data class SolarReading(
    val timestamp: Instant,
    val sfi: Int,
    val kIndex: Int,
    val aIndex: Int,
    val ssn: Int,
    val xrayClass: XrayClass?,
    val source: DataSource,
)

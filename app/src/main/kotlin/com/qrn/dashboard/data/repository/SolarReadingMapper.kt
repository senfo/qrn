package com.qrn.dashboard.data.repository

import com.qrn.core.database.SolarReadingEntity
import com.qrn.dashboard.data.remote.dto.HamQslDto
import com.qrn.dashboard.data.remote.dto.NoaaSolarDto
import com.qrn.dashboard.data.remote.toNoaaSolarDto
import com.qrn.dashboard.domain.model.DataSource
import com.qrn.dashboard.domain.model.SolarReading
import com.qrn.dashboard.domain.model.XrayClass
import java.time.Instant

fun SolarReadingEntity.toDomain(): SolarReading = SolarReading(
    timestamp = Instant.ofEpochMilli(timestampUtc),
    sfi       = sfi,
    kIndex    = kIndex,
    aIndex    = aIndex,
    ssn       = ssn,
    xrayClass = xrayClass?.let { XrayClass.parse(it) },
    source    = DataSource.valueOf(source),
)

fun SolarReading.toEntity(): SolarReadingEntity = SolarReadingEntity(
    timestampUtc = timestamp.toEpochMilli(),
    sfi          = sfi,
    kIndex       = kIndex,
    aIndex       = aIndex,
    ssn          = ssn,
    xrayClass    = xrayClass?.name,
    source       = source.name,
)

// Parses NOAA array response. SSN is not provided by NOAA; defaults to 0 (HamQSL fills it).
fun List<List<String>>.toPartialReading(): SolarReading? {
    val dto = toNoaaSolarDto() ?: return null
    return SolarReading(
        timestamp = Instant.now(),
        sfi       = dto.solarFlux?.toIntOrNull() ?: 0,
        kIndex    = dto.kIndex?.toIntOrNull() ?: 0,
        aIndex    = dto.aIndex?.toIntOrNull() ?: 0,
        ssn       = 0,
        xrayClass = dto.xrayFlux?.let { XrayClass.parse(it) },
        source    = DataSource.NOAA,
    )
}

fun HamQslDto.mergeInto(primary: SolarReading): SolarReading = primary.copy(
    sfi       = sfi ?: primary.sfi,
    kIndex    = kIndex ?: primary.kIndex,
    aIndex    = aIndex ?: primary.aIndex,
    ssn       = this.ssn ?: primary.ssn,
    xrayClass = xrayClass?.let { XrayClass.parse(it) } ?: primary.xrayClass,
    source    = DataSource.MERGED,
)

fun HamQslDto.toSolarReading(): SolarReading = SolarReading(
    timestamp = Instant.now(),
    sfi       = sfi ?: 0,
    kIndex    = kIndex ?: 0,
    aIndex    = aIndex ?: 0,
    ssn       = this.ssn ?: 0,
    xrayClass = xrayClass?.let { XrayClass.parse(it) },
    source    = DataSource.HAMQSL,
)

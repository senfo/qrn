package com.qrn.dashboard.data.remote

import com.qrn.dashboard.data.remote.dto.NoaaSolarDto
import retrofit2.http.GET

interface NoaaRemoteSource {
    @GET("products/summary/solar-geophysical-activity.json")
    suspend fun fetchSolarActivity(): List<List<String>>
}

// Extension to map the raw array response to a typed DTO.
// The endpoint returns [[header...], [values...]] format.
fun List<List<String>>.toNoaaSolarDto(): NoaaSolarDto? {
    val headers = getOrNull(0) ?: return null
    val values  = getOrNull(1) ?: return null
    fun field(name: String) = values.getOrNull(headers.indexOf(name))?.takeIf { it.isNotBlank() }
    return NoaaSolarDto(
        solarFlux       = field("SolarFluxObserved") ?: field("Sfi"),
        aIndex          = field("AIndexObserved") ?: field("Aindex"),
        kIndex          = field("KIndexObserved") ?: field("Kindex"),
        xrayFlux        = field("XrayFlux") ?: field("Xray"),
        reportDatetime  = field("DateStamp") ?: field("Issued"),
    )
}

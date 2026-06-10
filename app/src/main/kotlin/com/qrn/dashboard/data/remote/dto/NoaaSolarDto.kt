package com.qrn.dashboard.data.remote.dto

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

// The NOAA solar-geophysical-activity endpoint returns a JSON array where
// index 0 is the header row and index 1 is the most recent data row.
// This DTO represents a single data row after parsing.
@JsonClass(generateAdapter = true)
data class NoaaSolarDto(
    @Json(name = "SolarFluxObserved") val solarFlux: String?,
    @Json(name = "AIndexObserved")    val aIndex: String?,
    @Json(name = "KIndexObserved")    val kIndex: String?,
    @Json(name = "XrayFlux")         val xrayFlux: String?,
    @Json(name = "DateStamp")        val reportDatetime: String?,
)

package com.qrn.core.database

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "solar_readings")
data class SolarReadingEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val timestampUtc: Long,
    val sfi: Int,
    val kIndex: Int,
    val aIndex: Int,
    val ssn: Int,
    val xrayClass: String?,
    val source: String,
)

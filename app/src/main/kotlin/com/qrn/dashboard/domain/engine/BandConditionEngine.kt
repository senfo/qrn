package com.qrn.dashboard.domain.engine

import com.qrn.dashboard.domain.model.*
import javax.inject.Inject

class BandConditionEngine @Inject constructor() {

    private data class BandConfig(
        val peakSfi: Int,
        val isPolarPath: Boolean,
        val nightBoost: Boolean,
        val middayBoost: Boolean,
    )

    private val configs = mapOf(
        HfBand.M160 to BandConfig(peakSfi = 100, isPolarPath = true,  nightBoost = true,  middayBoost = false),
        HfBand.M80  to BandConfig(peakSfi = 100, isPolarPath = true,  nightBoost = true,  middayBoost = false),
        HfBand.M40  to BandConfig(peakSfi = 130, isPolarPath = false, nightBoost = false, middayBoost = false),
        HfBand.M20  to BandConfig(peakSfi = 160, isPolarPath = false, nightBoost = false, middayBoost = false),
        HfBand.M17  to BandConfig(peakSfi = 160, isPolarPath = false, nightBoost = false, middayBoost = false),
        HfBand.M15  to BandConfig(peakSfi = 180, isPolarPath = false, nightBoost = false, middayBoost = true),
        HfBand.M12  to BandConfig(peakSfi = 180, isPolarPath = false, nightBoost = false, middayBoost = true),
        HfBand.M10  to BandConfig(peakSfi = 200, isPolarPath = false, nightBoost = false, middayBoost = true),
    )

    fun compute(reading: SolarReading, localHour: Int): List<BandCondition> =
        HfBand.entries.map { band -> computeBand(band, reading, localHour) }

    private fun computeBand(band: HfBand, reading: SolarReading, localHour: Int): BandCondition {
        val config = configs[band]!!
        val reasoning = mutableListOf<String>()

        val baseScore = ((reading.sfi.toFloat() / config.peakSfi) * 80f)
            .toInt().coerceIn(0, 80)
        reasoning += "SFI ${reading.sfi}: base score $baseScore (peaks at SFI ${config.peakSfi})"

        val rawPenalty = when {
            reading.kIndex >= 4 -> 25
            reading.kIndex == 3 -> 12
            else                -> 0
        }
        val kPenalty = if (config.isPolarPath) rawPenalty * 2 else rawPenalty
        when {
            kPenalty > 0 -> {
                val polarNote = if (config.isPolarPath) " (polar path ×2)" else ""
                reasoning += "K-index ${reading.kIndex}: −$kPenalty pts$polarNote"
            }
            else -> reasoning += "K-index ${reading.kIndex}: no penalty"
        }

        val isNight   = localHour in 20..23 || localHour in 0..6
        val isMidDay  = localHour in 10..14
        val timeBonus = when {
            config.nightBoost && isNight     -> 15
            config.middayBoost && isMidDay   -> 15
            else                             -> 0
        }
        if (timeBonus > 0) {
            val label = if (config.nightBoost) "Night" else "Midday"
            reasoning += "$label hours: +$timeBonus pts"
        }

        val score = (baseScore - kPenalty + timeBonus).coerceIn(0, 100)
        val level = when {
            score >= 85 -> ConditionLevel.EXCELLENT
            score >= 60 -> ConditionLevel.GOOD
            score >= 30 -> ConditionLevel.FAIR
            else        -> ConditionLevel.POOR
        }

        return BandCondition(
            band      = band,
            level     = level,
            reasoning = reasoning,
            delta     = ConditionDelta.UNCHANGED,
        )
    }
}

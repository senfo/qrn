package com.qrn.dashboard.domain.model

enum class SolarIndexLevel {
    GOOD, FAIR, POOR;

    companion object {
        fun forSfi(sfi: Int): SolarIndexLevel = when {
            sfi >= 120 -> GOOD
            sfi >= 80  -> FAIR
            else       -> POOR
        }

        fun forKIndex(k: Int): SolarIndexLevel = when {
            k <= 2 -> GOOD
            k <= 3 -> FAIR
            else   -> POOR
        }

        fun forAIndex(a: Int): SolarIndexLevel = when {
            a <= 7  -> GOOD
            a <= 19 -> FAIR
            else    -> POOR
        }

        fun forSsn(ssn: Int): SolarIndexLevel = when {
            ssn >= 100 -> GOOD
            ssn >= 40  -> FAIR
            else       -> POOR
        }
    }
}

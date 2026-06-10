package com.qrn.dashboard.domain.model

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.CsvSource

class SolarIndexLevelTest {

    @ParameterizedTest(name = "SFI={0} → {1}")
    @CsvSource(
        "79,  POOR",
        "80,  FAIR",
        "119, FAIR",
        "120, GOOD",
        "200, GOOD",
    )
    fun `forSfi maps correctly`(sfi: Int, expected: String) {
        assertEquals(SolarIndexLevel.valueOf(expected), SolarIndexLevel.forSfi(sfi))
    }

    @ParameterizedTest(name = "K={0} → {1}")
    @CsvSource(
        "0, GOOD",
        "2, GOOD",
        "3, FAIR",
        "4, POOR",
        "9, POOR",
    )
    fun `forKIndex maps correctly`(k: Int, expected: String) {
        assertEquals(SolarIndexLevel.valueOf(expected), SolarIndexLevel.forKIndex(k))
    }

    @ParameterizedTest(name = "A={0} → {1}")
    @CsvSource(
        "0,  GOOD",
        "7,  GOOD",
        "8,  FAIR",
        "19, FAIR",
        "20, POOR",
        "100, POOR",
    )
    fun `forAIndex maps correctly`(a: Int, expected: String) {
        assertEquals(SolarIndexLevel.valueOf(expected), SolarIndexLevel.forAIndex(a))
    }

    @ParameterizedTest(name = "SSN={0} → {1}")
    @CsvSource(
        "0,   POOR",
        "39,  POOR",
        "40,  FAIR",
        "99,  FAIR",
        "100, GOOD",
        "300, GOOD",
    )
    fun `forSsn maps correctly`(ssn: Int, expected: String) {
        assertEquals(SolarIndexLevel.valueOf(expected), SolarIndexLevel.forSsn(ssn))
    }
}

package com.plantgar.teatracker.domain.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class TeaStatisticsTest {
    @Test
    fun calculatesAveragesTopVarietiesAndLocations() {
        val entries = listOf(
            teaEntry(name = "Сенча", volume = 200, temperature = 70.0, located = true),
            teaEntry(name = "Сенча", volume = 300, temperature = 80.0),
            teaEntry(name = "Дянь Хун", volume = 400, temperature = 90.0, located = true),
        )

        val stats = calculateTeaStatistics(entries)

        assertEquals(3, stats.totalEntries)
        assertEquals(80.0, stats.averageTemperatureC!!, 0.001)
        assertEquals(300.0, stats.averageVolumeMl!!, 0.001)
        assertEquals(listOf(TeaVarietyCount("Сенча", 2), TeaVarietyCount("Дянь Хун", 1)), stats.topVarieties)
        assertEquals(2, stats.entriesWithLocation)
    }

    @Test
    fun emptyStatisticsHaveNoAveragesOrTopVarieties() {
        val stats = calculateTeaStatistics(emptyList())

        assertEquals(0, stats.totalEntries)
        assertNull(stats.averageTemperatureC)
        assertNull(stats.averageVolumeMl)
        assertEquals(emptyList<TeaVarietyCount>(), stats.topVarieties)
        assertEquals(0, stats.entriesWithLocation)
    }

    private fun teaEntry(
        name: String,
        volume: Int,
        temperature: Double,
        located: Boolean = false,
    ) = TeaEntry(
        name = name,
        type = "Зелёный",
        volumeMl = volume,
        temperatureC = temperature,
        note = "",
        timestampMillis = 0,
        latitude = if (located) 55.75 else null,
        longitude = if (located) 37.61 else null,
    )
}

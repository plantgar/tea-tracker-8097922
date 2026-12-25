package com.plantgar.teatracker.domain.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class TeaEntryValidationTest {
    @Test
    fun rejectsPartialOrOutOfRangeCoordinates() {
        assertEquals(
            "Укажите обе координаты или оставьте оба поля пустыми.",
            validateTeaEntry(validEntry().copy(latitude = 55.75)),
        )
        assertEquals(
            "Широта должна быть от −90 до 90.",
            validateTeaEntry(validEntry().copy(latitude = 91.0, longitude = 30.0)),
        )
    }

    @Test
    fun acceptsValidManualCoordinates() {
        assertNull(validateTeaEntry(validEntry().copy(latitude = 55.75, longitude = 37.61)))
    }

    private fun validEntry() = TeaEntry(
        name = "Сенча",
        type = "Зелёный",
        volumeMl = 250,
        temperatureC = 75.0,
        note = "",
        timestampMillis = 1,
    )
}

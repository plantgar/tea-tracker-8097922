package com.plantgar.teatracker.data.repository

import com.plantgar.teatracker.data.local.TeaEntryDao
import com.plantgar.teatracker.data.local.TeaEntryEntity
import com.plantgar.teatracker.domain.model.TeaEntry
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test

class TeaRepositoryImplTest {
    @Test
    fun observesMappedEntriesAndSavesDomainEntry() = runBlocking {
        val dao = FakeTeaEntryDao()
        val repository = TeaRepositoryImpl(dao)
        val expected = TeaEntry(
            id = 4,
            name = "Те Гуань Инь",
            type = "Улун",
            volumeMl = 250,
            temperatureC = 85.0,
            note = "Орхидейный аромат",
            timestampMillis = 1234,
            latitude = 50.0,
            longitude = 30.0,
        )

        assertEquals(listOf(expected), repository.observeEntries().first())
        repository.save(expected)

        assertEquals(expected, dao.inserted?.let {
            TeaEntry(it.id, it.name, it.type, it.volumeMl, it.temperatureC, it.note, it.timestampMillis, it.latitude, it.longitude)
        })
    }

    private class FakeTeaEntryDao : TeaEntryDao {
        var inserted: TeaEntryEntity? = null

        override fun observeAll(): Flow<List<TeaEntryEntity>> = flowOf(
            listOf(
                TeaEntryEntity(4, "Те Гуань Инь", "Улун", 250, 85.0, "Орхидейный аромат", 1234, 50.0, 30.0),
            ),
        )

        override suspend fun insert(entry: TeaEntryEntity) {
            inserted = entry
        }

        override suspend fun delete(entry: TeaEntryEntity) = Unit
    }
}

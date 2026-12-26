package com.plantgar.teatracker.data.repository

import com.plantgar.teatracker.data.local.TeaEntryDao
import com.plantgar.teatracker.data.local.toDomain
import com.plantgar.teatracker.data.local.toEntity
import com.plantgar.teatracker.domain.model.TeaEntry
import com.plantgar.teatracker.domain.repository.TeaRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class TeaRepositoryImpl(
    private val dao: TeaEntryDao,
) : TeaRepository {
    override fun observeEntries(): Flow<List<TeaEntry>> =
        dao.observeAll().map { entries -> entries.map { it.toDomain() } }

    override suspend fun save(entry: TeaEntry) {
        dao.insert(entry.toEntity())
    }

    override suspend fun delete(entry: TeaEntry) {
        dao.delete(entry.toEntity())
    }
}

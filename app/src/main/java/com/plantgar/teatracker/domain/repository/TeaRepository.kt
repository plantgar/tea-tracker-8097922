package com.plantgar.teatracker.domain.repository

import com.plantgar.teatracker.domain.model.TeaEntry
import kotlinx.coroutines.flow.Flow

interface TeaRepository {
    fun observeEntries(): Flow<List<TeaEntry>>
    suspend fun save(entry: TeaEntry)
    suspend fun delete(entry: TeaEntry)
}

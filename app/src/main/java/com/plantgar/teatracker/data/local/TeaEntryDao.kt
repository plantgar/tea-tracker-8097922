package com.plantgar.teatracker.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface TeaEntryDao {
    @Query("SELECT * FROM tea_entries ORDER BY timestampMillis DESC")
    fun observeAll(): Flow<List<TeaEntryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entry: TeaEntryEntity)

    @Delete
    suspend fun delete(entry: TeaEntryEntity)
}

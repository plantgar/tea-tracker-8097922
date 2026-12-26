package com.plantgar.teatracker.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.plantgar.teatracker.domain.model.TeaEntry

@Entity(tableName = "tea_entries")
data class TeaEntryEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val type: String,
    val volumeMl: Int,
    val temperatureC: Double,
    val note: String,
    val timestampMillis: Long,
    val latitude: Double?,
    val longitude: Double?,
)

fun TeaEntryEntity.toDomain() = TeaEntry(
    id = id,
    name = name,
    type = type,
    volumeMl = volumeMl,
    temperatureC = temperatureC,
    note = note,
    timestampMillis = timestampMillis,
    latitude = latitude,
    longitude = longitude,
)

fun TeaEntry.toEntity() = TeaEntryEntity(
    id = id,
    name = name,
    type = type,
    volumeMl = volumeMl,
    temperatureC = temperatureC,
    note = note,
    timestampMillis = timestampMillis,
    latitude = latitude,
    longitude = longitude,
)

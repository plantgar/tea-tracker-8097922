package com.plantgar.teatracker.domain.model

data class TeaEntry(
    val id: Long = 0,
    val name: String,
    val type: String,
    val volumeMl: Int,
    val temperatureC: Double,
    val note: String,
    val timestampMillis: Long,
    val latitude: Double? = null,
    val longitude: Double? = null,
)

data class TeaVarietyCount(
    val name: String,
    val count: Int,
)

data class TeaStatistics(
    val totalEntries: Int,
    val averageTemperatureC: Double?,
    val averageVolumeMl: Double?,
    val topVarieties: List<TeaVarietyCount>,
    val entriesWithLocation: Int,
)

fun calculateTeaStatistics(entries: List<TeaEntry>): TeaStatistics {
    val topVarieties = entries
        .groupingBy { it.name.trim() }
        .eachCount()
        .map { (name, count) -> TeaVarietyCount(name, count) }
        .sortedWith(compareByDescending<TeaVarietyCount> { it.count }.thenBy { it.name.lowercase() })
        .take(5)

    return TeaStatistics(
        totalEntries = entries.size,
        averageTemperatureC = entries.takeIf { it.isNotEmpty() }
            ?.map { it.temperatureC }
            ?.average(),
        averageVolumeMl = entries.takeIf { it.isNotEmpty() }
            ?.map { it.volumeMl }
            ?.average(),
        topVarieties = topVarieties,
        entriesWithLocation = entries.count { it.latitude != null && it.longitude != null },
    )
}

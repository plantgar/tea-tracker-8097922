package com.plantgar.teatracker.domain.model

fun validateTeaEntry(entry: TeaEntry): String? = when {
    entry.name.isBlank() -> "Укажите сорт или название чая."
    entry.type.isBlank() -> "Укажите тип чая."
    entry.volumeMl <= 0 -> "Объём должен быть больше 0 мл."
    !entry.temperatureC.isFinite() || entry.temperatureC !in 0.0..100.0 ->
        "Температура должна быть от 0 до 100 °C."
    (entry.latitude == null) != (entry.longitude == null) ->
        "Укажите обе координаты или оставьте оба поля пустыми."
    entry.latitude != null && entry.latitude !in -90.0..90.0 ->
        "Широта должна быть от −90 до 90."
    entry.longitude != null && entry.longitude !in -180.0..180.0 ->
        "Долгота должна быть от −180 до 180."
    else -> null
}

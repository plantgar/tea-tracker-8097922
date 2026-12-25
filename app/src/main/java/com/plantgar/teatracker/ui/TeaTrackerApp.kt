package com.plantgar.teatracker.ui

import android.Manifest
import android.app.DatePickerDialog
import android.app.TimePickerDialog
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.plantgar.teatracker.domain.model.TeaEntry
import com.plantgar.teatracker.domain.model.validateTeaEntry
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

private enum class AppPage { LIST, STATISTICS, EDITOR }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TeaTrackerApp(
    viewModel: TeaTrackerViewModel,
    onRequestLocation: (((Pair<Double, Double>?) -> Unit) -> Unit),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    var page by remember { mutableStateOf(AppPage.LIST) }
    var editingEntry by remember { mutableStateOf<TeaEntry?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        when (page) {
                            AppPage.LIST -> "Дневник чая"
                            AppPage.STATISTICS -> "Статистика"
                            AppPage.EDITOR -> if (editingEntry == null) "Новая запись" else "Изменить запись"
                        },
                    )
                },
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
            if (page != AppPage.EDITOR) {
                NavigationBar {
                    NavigationBarItem(
                        selected = page == AppPage.LIST,
                        onClick = { page = AppPage.LIST },
                        icon = { Icon(Icons.AutoMirrored.Filled.List, contentDescription = null) },
                        label = { Text("Записи") },
                    )
                    NavigationBarItem(
                        selected = page == AppPage.STATISTICS,
                        onClick = { page = AppPage.STATISTICS },
                        icon = { Icon(Icons.Default.BarChart, contentDescription = null) },
                        label = { Text("Статистика") },
                    )
                }
            }
        },
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding)) {
            state.errorMessage?.let { message ->
                Text(
                    text = message,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                )
            }
            when (page) {
                AppPage.LIST -> TeaListScreen(
                    state = state,
                    onSearch = viewModel::updateSearchQuery,
                    onTypeSelected = viewModel::updateTypeFilter,
                    onAdd = {
                        editingEntry = null
                        viewModel.clearError()
                        page = AppPage.EDITOR
                    },
                    onEdit = { entry ->
                        editingEntry = entry
                        viewModel.clearError()
                        page = AppPage.EDITOR
                    },
                    onDelete = { entry ->
                        scope.launch {
                            if (viewModel.deleteEntry(entry)) {
                                val result = snackbarHostState.showSnackbar(
                                    message = "Запись удалена",
                                    actionLabel = "Отменить",
                                    withDismissAction = true,
                                )
                                if (result == androidx.compose.material3.SnackbarResult.ActionPerformed) {
                                    viewModel.saveEntry(entry)
                                }
                            }
                        }
                    },
                )

                AppPage.STATISTICS -> TeaStatisticsScreen(state.statistics)

                AppPage.EDITOR -> TeaEntryEditor(
                    entry = editingEntry,
                    onRequestLocation = onRequestLocation,
                    onCancel = { page = AppPage.LIST },
                    onSave = { entry ->
                        val saved = viewModel.saveEntry(entry)
                        if (saved) page = AppPage.LIST
                        saved
                    },
                )
            }
        }
    }
}

@Composable
private fun TeaListScreen(
    state: TeaTrackerUiState,
    onSearch: (String) -> Unit,
    onTypeSelected: (String?) -> Unit,
    onAdd: () -> Unit,
    onEdit: (TeaEntry) -> Unit,
    onDelete: (TeaEntry) -> Unit,
) {
    Column(Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
        OutlinedTextField(
            value = state.searchQuery,
            onValueChange = onSearch,
            modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
            label = { Text("Поиск по названию, типу или заметке") },
            singleLine = true,
        )
        val types = state.entries.map { it.type }.distinct().sorted()
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.padding(vertical = 8.dp),
        ) {
            item {
                FilterChip(
                    selected = state.selectedType == null,
                    onClick = { onTypeSelected(null) },
                    label = { Text("Все") },
                )
            }
            items(types) { type ->
                FilterChip(
                    selected = state.selectedType.equals(type, ignoreCase = true),
                    onClick = {
                        onTypeSelected(if (state.selectedType.equals(type, ignoreCase = true)) null else type)
                    },
                    label = { Text(type) },
                )
            }
        }
        if (state.entries.isEmpty()) {
            Text(
                "Пока нет записей. Добавьте первую чашку чая.",
                modifier = Modifier.weight(1f).padding(top = 24.dp),
                style = MaterialTheme.typography.bodyLarge,
            )
        } else if (state.visibleEntries.isEmpty()) {
            Text(
                "Записей по выбранному запросу нет.",
                modifier = Modifier.weight(1f).padding(top = 24.dp),
                style = MaterialTheme.typography.bodyLarge,
            )
        } else {
            LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(state.visibleEntries, key = { it.id }) { entry ->
                    TeaEntryCard(entry, onEdit = { onEdit(entry) }, onDelete = { onDelete(entry) })
                }
            }
        }
        Button(
            onClick = onAdd,
            modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
        ) {
            Icon(Icons.Default.Add, contentDescription = null)
            Text("Добавить чашку")
        }
    }
}

@Composable
private fun TeaEntryCard(
    entry: TeaEntry,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
) {
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp)) {
            Text(entry.name, style = MaterialTheme.typography.titleMedium)
            Text("${entry.type} · ${entry.volumeMl} мл · ${entry.temperatureC} °C")
            Text(formatTimestamp(entry.timestampMillis), style = MaterialTheme.typography.bodySmall)
            if (entry.note.isNotBlank()) Text(entry.note, modifier = Modifier.padding(top = 4.dp))
            if (entry.latitude != null && entry.longitude != null) {
                Text(
                    "Координаты: ${entry.latitude}, ${entry.longitude}",
                    style = MaterialTheme.typography.bodySmall,
                )
            }
            Row {
                TextButton(onClick = onEdit) {
                    Icon(Icons.Default.Edit, contentDescription = null)
                    Text("Изменить")
                }
                TextButton(onClick = onDelete) {
                    Icon(Icons.Default.Delete, contentDescription = null)
                    Text("Удалить")
                }
            }
        }
    }
}

@Composable
private fun TeaStatisticsScreen(statistics: com.plantgar.teatracker.domain.model.TeaStatistics) {
    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item { StatisticCard("Всего записей", statistics.totalEntries.toString()) }
        item {
            StatisticCard(
                "Средняя температура",
                statistics.averageTemperatureC?.let { "%.1f °C".format(Locale.getDefault(), it) } ?: "—",
            )
        }
        item {
            StatisticCard(
                "Средний объём",
                statistics.averageVolumeMl?.let { "%.1f мл".format(Locale.getDefault(), it) } ?: "—",
            )
        }
        item { StatisticCard("Записей с геолокацией", statistics.entriesWithLocation.toString()) }
        item {
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp)) {
                    Text("Популярные сорта", style = MaterialTheme.typography.titleMedium)
                    if (statistics.topVarieties.isEmpty()) {
                        Text("Пока нет данных.")
                    } else {
                        statistics.topVarieties.forEachIndexed { index, variety ->
                            Text("${index + 1}. ${variety.name} — ${variety.count}")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StatisticCard(title: String, value: String) {
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp)) {
            Text(title, style = MaterialTheme.typography.titleSmall)
            Text(value, style = MaterialTheme.typography.headlineSmall)
        }
    }
}

@Composable
private fun TeaEntryEditor(
    entry: TeaEntry?,
    onRequestLocation: (((Pair<Double, Double>?) -> Unit) -> Unit),
    onCancel: () -> Unit,
    onSave: suspend (TeaEntry) -> Boolean,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var name by remember(entry?.id) { mutableStateOf(entry?.name.orEmpty()) }
    var type by remember(entry?.id) { mutableStateOf(entry?.type.orEmpty()) }
    var volume by remember(entry?.id) { mutableStateOf(entry?.volumeMl?.toString().orEmpty()) }
    var temperature by remember(entry?.id) { mutableStateOf(entry?.temperatureC?.toString().orEmpty()) }
    var note by remember(entry?.id) { mutableStateOf(entry?.note.orEmpty()) }
    var timestamp by remember(entry?.id) { mutableLongStateOf(entry?.timestampMillis ?: System.currentTimeMillis()) }
    var latitude by remember(entry?.id) { mutableStateOf(entry?.latitude?.toString().orEmpty()) }
    var longitude by remember(entry?.id) { mutableStateOf(entry?.longitude?.toString().orEmpty()) }
    var validationError by remember { mutableStateOf<String?>(null) }
    var locationMessage by remember { mutableStateOf<String?>(null) }

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions(),
    ) { permissions ->
        if (permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        ) {
            onRequestLocation { coordinates ->
                if (coordinates == null) {
                    locationMessage = "Местоположение недоступно. Введите координаты вручную."
                } else {
                    latitude = coordinates.first.toString()
                    longitude = coordinates.second.toString()
                    locationMessage = "Координаты получены."
                }
            }
        } else {
            locationMessage = "Доступ к геолокации не предоставлен. Можно ввести координаты вручную."
        }
    }

    Column(Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            item {
                OutlinedTextField(
                    name,
                    { name = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Сорт или название") },
                    singleLine = true,
                )
            }
            item {
                OutlinedTextField(
                    type,
                    { type = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Тип чая (зелёный, чёрный, улун...)") },
                    singleLine = true,
                )
            }
            item {
                OutlinedTextField(
                    volume,
                    { volume = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Объём, мл") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                )
            }
            item {
                OutlinedTextField(
                    temperature,
                    { temperature = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Температура, °C") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                )
            }
            item {
                OutlinedTextField(
                    note,
                    { note = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Заметка") },
                    minLines = 2,
                )
            }
            item {
                Text("Дата и время: ${formatTimestamp(timestamp)}")
                TextButton(
                    onClick = {
                        val calendar = Calendar.getInstance().apply { timeInMillis = timestamp }
                        DatePickerDialog(
                            context,
                            { _, year, month, day ->
                                calendar.set(Calendar.YEAR, year)
                                calendar.set(Calendar.MONTH, month)
                                calendar.set(Calendar.DAY_OF_MONTH, day)
                                TimePickerDialog(
                                    context,
                                    { _, hour, minute ->
                                        calendar.set(Calendar.HOUR_OF_DAY, hour)
                                        calendar.set(Calendar.MINUTE, minute)
                                        timestamp = calendar.timeInMillis
                                    },
                                    calendar.get(Calendar.HOUR_OF_DAY),
                                    calendar.get(Calendar.MINUTE),
                                    true,
                                ).show()
                            },
                            calendar.get(Calendar.YEAR),
                            calendar.get(Calendar.MONTH),
                            calendar.get(Calendar.DAY_OF_MONTH),
                        ).show()
                    },
                ) {
                    Text("Изменить дату и время")
                }
            }
            item {
                Button(
                    onClick = {
                        locationPermissionLauncher.launch(
                            arrayOf(
                                Manifest.permission.ACCESS_FINE_LOCATION,
                                Manifest.permission.ACCESS_COARSE_LOCATION,
                            ),
                        )
                    },
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Icon(Icons.Default.MyLocation, contentDescription = null)
                    Text("Получить местоположение")
                }
            }
            item {
                OutlinedTextField(
                    latitude,
                    { latitude = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Широта (необязательно)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                )
            }
            item {
                OutlinedTextField(
                    longitude,
                    { longitude = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Долгота (необязательно)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                )
                locationMessage?.let { Text(it, style = MaterialTheme.typography.bodySmall) }
            }
            item {
                validationError?.let {
                    Text(it, color = MaterialTheme.colorScheme.error)
                }
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
            horizontalArrangement = Arrangement.End,
        ) {
            TextButton(onClick = onCancel) { Text("Отмена") }
            Spacer(Modifier.width(8.dp))
            Button(
                onClick = {
                    val latitudeValue = latitude.toCoordinateOrNull()
                    val longitudeValue = longitude.toCoordinateOrNull()
                    val entryToSave = TeaEntry(
                        id = entry?.id ?: 0,
                        name = name.trim(),
                        type = type.trim(),
                        volumeMl = volume.toIntOrNull() ?: 0,
                        temperatureC = temperature.replace(',', '.').toDoubleOrNull() ?: Double.NaN,
                        note = note.trim(),
                        timestampMillis = timestamp,
                        latitude = latitudeValue,
                        longitude = longitudeValue,
                    )
                    validationError = when {
                        latitude.isNotBlank() && latitudeValue == null -> "Проверьте формат широты."
                        longitude.isNotBlank() && longitudeValue == null -> "Проверьте формат долготы."
                        else -> validateTeaEntry(entryToSave)
                    }
                    if (validationError == null) {
                        scope.launch {
                            if (onSave(entryToSave)) onCancel()
                        }
                    }
                },
            ) {
                Text("Сохранить")
            }
        }
    }
}

private fun String.toCoordinateOrNull(): Double? =
    takeIf { it.isNotBlank() }?.replace(',', '.')?.toDoubleOrNull()

private fun formatTimestamp(timestampMillis: Long): String =
    SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault()).format(Date(timestampMillis))

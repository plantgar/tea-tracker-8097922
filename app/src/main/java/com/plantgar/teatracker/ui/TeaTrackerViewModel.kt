package com.plantgar.teatracker.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.plantgar.teatracker.domain.model.TeaEntry
import com.plantgar.teatracker.domain.model.TeaStatistics
import com.plantgar.teatracker.domain.model.calculateTeaStatistics
import com.plantgar.teatracker.domain.model.validateTeaEntry
import com.plantgar.teatracker.domain.repository.TeaRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

data class TeaTrackerUiState(
    val entries: List<TeaEntry> = emptyList(),
    val visibleEntries: List<TeaEntry> = emptyList(),
    val searchQuery: String = "",
    val selectedType: String? = null,
    val statistics: TeaStatistics = calculateTeaStatistics(emptyList()),
    val errorMessage: String? = null,
)

class TeaTrackerViewModel(
    private val repository: TeaRepository,
) : ViewModel() {
    private val searchQuery = MutableStateFlow("")
    private val selectedType = MutableStateFlow<String?>(null)
    private val errorMessage = MutableStateFlow<String?>(null)

    val state: StateFlow<TeaTrackerUiState> = combine(
        repository.observeEntries(),
        searchQuery,
        selectedType,
        errorMessage,
    ) { entries, query, type, error ->
        val visibleEntries = entries.filter { entry ->
            val matchesQuery = query.isBlank() ||
                listOf(entry.name, entry.type, entry.note).any { it.contains(query, ignoreCase = true) }
            val matchesType = type == null || entry.type.equals(type, ignoreCase = true)
            matchesQuery && matchesType
        }
        TeaTrackerUiState(
            entries = entries,
            visibleEntries = visibleEntries,
            searchQuery = query,
            selectedType = type,
            statistics = calculateTeaStatistics(entries),
            errorMessage = error,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), TeaTrackerUiState())

    fun updateSearchQuery(query: String) {
        searchQuery.value = query
    }

    fun updateTypeFilter(type: String?) {
        selectedType.value = type
    }

    fun clearError() {
        errorMessage.value = null
    }

    suspend fun saveEntry(entry: TeaEntry): Boolean {
        validateTeaEntry(entry)?.let {
            errorMessage.value = it
            return false
        }
        return runRepositoryOperation("Не удалось сохранить запись") {
            repository.save(entry)
        }
    }

    suspend fun deleteEntry(entry: TeaEntry): Boolean =
        runRepositoryOperation("Не удалось удалить запись") {
            repository.delete(entry)
        }

    private suspend fun runRepositoryOperation(
        message: String,
        operation: suspend () -> Unit,
    ): Boolean = try {
        operation()
        errorMessage.value = null
        true
    } catch (cancelled: CancellationException) {
        throw cancelled
    } catch (error: Exception) {
        Log.e(TAG, message, error)
        errorMessage.value = "$message: ${error.localizedMessage ?: "ошибка базы данных"}."
        false
    }

    class Factory(
        private val repository: TeaRepository,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (!modelClass.isAssignableFrom(TeaTrackerViewModel::class.java)) {
                throw IllegalArgumentException("Неизвестный тип ViewModel: ${modelClass.name}")
            }
            return TeaTrackerViewModel(repository) as T
        }
    }

    companion object {
        private const val TAG = "TeaTrackerViewModel"
    }
}

package com.collection_app.ui.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.collection_app.data.model.Task
import com.collection_app.data.repository.TaskRepository
import com.collection_app.ui.mock.MockProvider
import com.collection_app.domain.usecase.GetPendingTasksUseCase
import com.collection_app.domain.usecase.GetDaySummaryUseCase
import com.collection_app.ui.common.UiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch

/**
 * Datos del resumen financiero del día.
 */
data class DaySummary(
    val dayTarget: Double = 0.0,
    val collected: Double = 0.0
) {
    val remaining: Double get() = dayTarget - collected
    val percentage: Int
        get() = if (dayTarget > 0) ((collected / dayTarget) * 100).toInt().coerceIn(0, 100)
        else 0
}

/**
 * ViewModel para el dashboard principal.
 * Carga actividades pendientes y el resumen financiero del día.
 */
class DashboardViewModel : ViewModel() {

    // Dependencias manuales
    private val repository = TaskRepository()
    private val getPendingTasksUseCase = GetPendingTasksUseCase(repository)
    private val getDaySummaryUseCase = GetDaySummaryUseCase(repository)

    // Estado de actividades
    private val _tasksState = MutableStateFlow<UiState<List<Task>>>(UiState.Loading)
    val tasksState: StateFlow<UiState<List<Task>>> = _tasksState.asStateFlow()

    // Estado del resumen
    private val _summaryState = MutableStateFlow(DaySummary())
    val summaryState: StateFlow<DaySummary> = _summaryState.asStateFlow()

    init {
        loadTasks()
        loadSummary()
        insertDemoData()
    }

    /**
     * Carga las actividades pendientes de forma reactiva.
     */
    private fun loadTasks() {
        viewModelScope.launch {
            _tasksState.value = UiState.Loading
            try {
                getPendingTasksUseCase()
                    .catch { e ->
                        _tasksState.value = UiState.Error(
                            e.message ?: "Error al cargar actividades"
                        )
                    }
                    .collect { tasks ->
                        _tasksState.value = UiState.Success(tasks)
                        // Actualizar resumen cuando cambian las actividades
                        updateSummary()
                    }
            } catch (e: Exception) {
                _tasksState.value = UiState.Error(
                    e.message ?: "Error al cargar actividades"
                )
            }
        }
    }

    /**
     * Carga el resumen financiero del día.
     */
    private fun loadSummary() {
        viewModelScope.launch {
            try {
                val (target, collected) = getDaySummaryUseCase()
                _summaryState.value = DaySummary(target, collected)
            } catch (e: Exception) {
                // Mantener valores por defecto en caso de error
            }
        }
    }

    /**
     * Actualiza el resumen financiero.
     */
    private fun updateSummary() {
        viewModelScope.launch {
            try {
                val (target, collected) = getDaySummaryUseCase()
                _summaryState.value = DaySummary(target, collected)
            } catch (e: Exception) {
                // Ignorar error de actualización
            }
        }
    }

    /**
     * Inserta datos de demostración si la base de datos está vacía.
     * Solo se ejecuta en la primera instalación (count == 0).
     */
    private fun insertDemoData() {
        viewModelScope.launch {
            try {
                if (repository.countAll() == 0L) {
                    repository.insertAll(MockProvider.tasksDemo)
                }
            } catch (e: Exception) {
                android.util.Log.e("DashboardViewModel", "Error al insertar datos demo", e)
            }
        }
    }
}

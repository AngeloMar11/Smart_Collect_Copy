package com.collection_app.domain.usecase

import com.collection_app.data.model.Task
import com.collection_app.data.repository.TaskRepository
import kotlinx.coroutines.flow.Flow

/**
 * Caso de uso para obtener las actividades pendientes del día.
 */
class GetPendingTasksUseCase(private val repository: TaskRepository) {
    operator fun invoke(): Flow<List<Task>> = repository.getPending()
}

/**
 * Caso de uso para obtener el resumen financiero del día.
 */
class GetDaySummaryUseCase(private val repository: TaskRepository) {

    /**
     * Retorna un par con (metaDelDia, recaudado).
     */
    suspend operator fun invoke(): Pair<Double, Double> {
        val target = repository.getDayTarget()
        val collected = repository.getCollected()
        return Pair(target, collected)
    }
}

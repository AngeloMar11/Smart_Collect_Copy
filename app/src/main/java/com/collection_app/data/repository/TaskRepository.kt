package com.collection_app.data.repository

import com.collection_app.data.model.Task
import com.collection_app.data.model.Task_
import com.collection_app.data.objectbox.ObjectBoxManager
import io.objectbox.Box
import io.objectbox.kotlin.flow
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext

/**
 * Repositorio para operaciones CRUD asíncronas sobre la entidad Actividad.
 */
class TaskRepository {

    private val box: Box<Task> = ObjectBoxManager.getStore().boxFor(Task::class.java)

    /**
     * Inserta o actualiza una actividad.
     */
    suspend fun insert(task: Task): Long = withContext(Dispatchers.IO) {
        box.put(task)
    }

    /**
     * Inserta múltiples actividades.
     */
    suspend fun insertAll(tasks: List<Task>) = withContext(Dispatchers.IO) {
        box.put(tasks)
    }

    /**
     * Obtiene todas las actividades como Flow reactivo, ordenadas por timestamp.
     */
    @OptIn(ExperimentalCoroutinesApi::class)
    fun getAll(): Flow<List<Task>> {
        val query = box.query()
            .orderDesc(Task_.timestamp)
            .build()
        return query.flow()
    }

    /**
     * Obtiene actividades pendientes como Flow reactivo.
     */
    @OptIn(ExperimentalCoroutinesApi::class)
    fun getPending(): Flow<List<Task>> {
        val query = box.query(
            Task_.status.equal(Task.STATUS_PENDING)
        ).orderDesc(Task_.timestamp)
            .build()
        return query.flow()
    }

    /**
     * Actualiza el estado de una actividad.
     */
    suspend fun updateStatus(taskId: Long, newStatus: String) = withContext(Dispatchers.IO) {
        val task = box.get(taskId)
        task?.let {
            it.status = newStatus
            box.put(it)
        }
    }

    /**
     * Elimina una actividad por ID.
     */
    suspend fun delete(taskId: Long): Boolean = withContext(Dispatchers.IO) {
        box.remove(taskId)
    }

    /**
     * Obtiene el total de monto de todas las actividades pendientes (meta del día).
     */
    suspend fun getDayTarget(): Double = withContext(Dispatchers.IO) {
        box.query(Task_.status.equal(Task.STATUS_PENDING))
            .build()
            .find()
            .sumOf { it.amount } +
        box.query(Task_.status.equal(Task.STATUS_COMPLETED))
            .build()
            .find()
            .sumOf { it.amount }
    }

    /**
     * Obtiene el total recaudado (actividades completadas).
     */
    suspend fun getCollected(): Double = withContext(Dispatchers.IO) {
        box.query(Task_.status.equal(Task.STATUS_COMPLETED))
            .build()
            .find()
            .sumOf { it.amount }
    }

    /**
     * Obtiene el conteo total de actividades.
     */
    suspend fun countAll(): Long = withContext(Dispatchers.IO) {
        box.count()
    }
}

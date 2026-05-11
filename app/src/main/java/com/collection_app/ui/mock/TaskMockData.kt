package com.collection_app.ui.mock

import com.collection_app.data.model.Task

/**
 * Datos de demostración para el Dashboard cuando la base de datos está vacía.
 * Estos datos se insertan en ObjectBox solo en la primera ejecución.
 * PENDIENTE DE MIGRACIÓN: eliminar cuando el backend provea datos reales.
 */
object TaskMockData {
    val tasksDemo = listOf(
        Task(
            name = "Suministros Industriales",
            detail = "Zona Industrial Norte, Bodega 4",
            amount = 4500.00,
            status = Task.STATUS_PENDING,
            type = Task.TYPE_INDUSTRIAL
        ),
        Task(
            name = "Carlos Méndez",
            detail = "10:30 AM - Visita programada",
            amount = 1250.00,
            status = Task.STATUS_PENDING,
            type = Task.TYPE_PERSON
        ),
        Task(
            name = "Ferretería El Puente",
            detail = "Av. Reforma #405",
            amount = 2800.00,
            status = Task.STATUS_PENDING,
            type = Task.TYPE_STORE
        ),
        Task(
            name = "Taller Central",
            detail = "Calle 12 Sur #89",
            amount = 6850.00,
            status = Task.STATUS_PENDING,
            type = Task.TYPE_WORKSHOP
        )
    )
}

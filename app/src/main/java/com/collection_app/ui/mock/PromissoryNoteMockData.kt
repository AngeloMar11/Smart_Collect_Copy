package com.collection_app.ui.mock

import com.collection_app.data.model.PromissoryNote

/**
 * Datos de presentación mock para la pantalla de acuses de pagarés.
 * PENDIENTE DE MIGRACIÓN: reemplazar por GetPromissoryNotesUseCase cuando
 * PromissoryNote esté conectada a ObjectBox.
 */
object PromissoryNoteMockData {
    val notes = listOf(
        PromissoryNote(
            code = "#AC-2023-891",
            recipient = "Juan Pérez",
            company = "Distribuidora Norte",
            date = 0L,
            quantity = 5,
            assignedAmount = 15400.00
        ),
        PromissoryNote(
            code = "#AC-2023-892",
            recipient = "Maria Lopez",
            company = "Comercial Sur",
            date = 0L,
            quantity = 3,
            assignedAmount = 8200.00
        ),
        PromissoryNote(
            code = "#AC-2023-893",
            recipient = "Carlos Ruiz",
            company = "Logística Centro",
            date = 0L,
            quantity = 12,
            assignedAmount = 45000.00
        )
    )
}

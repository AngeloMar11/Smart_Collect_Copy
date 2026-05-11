package com.collection_app.ui.printing

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class PrintPreviewState(
    val issueDate: String = "29/7/2025, 2:23:25 p. m.",
    val collector: String = "Juan Pérez",
    val quantity: Int = 0,
    val cashGs: Double = 1500000.0,
    val cashUsd: Double = 200.0,
    val checkCount: Int = 0,
    val upToDate: Int = 0,
    val difference: Int = 0
)

class PrintPreviewViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(PrintPreviewState())
    val uiState: StateFlow<PrintPreviewState> = _uiState.asStateFlow()
}

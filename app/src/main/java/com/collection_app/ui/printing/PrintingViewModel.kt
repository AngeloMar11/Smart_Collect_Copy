package com.collection_app.ui.printing

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class PrintingViewModel : ViewModel() {

    private val _selectedDocumentType = MutableStateFlow<String?>(null)
    val selectedDocumentType: StateFlow<String?> = _selectedDocumentType.asStateFlow()

    private val _selectedDate = MutableStateFlow<String>("12 Oct, 2023") // Mockup default
    val selectedDate: StateFlow<String> = _selectedDate.asStateFlow()

    fun setDocumentType(type: String) {
        _selectedDocumentType.value = type
    }

    fun setDate(date: String) {
        _selectedDate.value = date
    }
}

package com.collection_app.ui.promissorynotes

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.collection_app.data.model.PromissoryNote
import com.collection_app.ui.common.UiState
import com.collection_app.ui.mock.MockProvider
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class PromissoryNotesViewModel : ViewModel() {

    private val _uiState = MutableStateFlow<UiState<List<PromissoryNote>>>(UiState.Loading)
    val uiState: StateFlow<UiState<List<PromissoryNote>>> = _uiState.asStateFlow()

    private var allNotes: List<PromissoryNote> = emptyList()

    init {
        loadData()
    }

    fun loadData() {
        viewModelScope.launch {
            _uiState.value = UiState.Loading
            delay(1000) // Simular red o base de datos
            allNotes = MockProvider.promissoryNotes
            _uiState.value = UiState.Success(allNotes)
        }
    }

    fun filter(query: String) {
        if (allNotes.isNotEmpty()) {
            if (query.isBlank()) {
                _uiState.value = UiState.Success(allNotes)
            } else {
                val filtered = allNotes.filter {
                    it.recipient.contains(query, ignoreCase = true) ||
                    it.code.contains(query, ignoreCase = true) ||
                    it.company.contains(query, ignoreCase = true)
                }
                _uiState.value = UiState.Success(filtered)
            }
        }
    }

    fun returnNote(note: PromissoryNote) {
        viewModelScope.launch {
            _uiState.value = UiState.Loading
            delay(800) // Simular delay
            allNotes = allNotes.filterNot { it.id == note.id }
            _uiState.value = UiState.Success(allNotes)
        }
    }
}

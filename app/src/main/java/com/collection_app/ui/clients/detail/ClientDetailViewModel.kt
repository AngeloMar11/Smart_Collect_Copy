package com.collection_app.ui.clients.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.collection_app.ui.common.UiState
import com.collection_app.ui.mock.CollectionMockData
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class ClientDetailViewModel : ViewModel() {

    private val _collectionsState = MutableStateFlow<UiState<List<CollectionMock>>>(UiState.Loading)
    val collectionsState: StateFlow<UiState<List<CollectionMock>>> = _collectionsState.asStateFlow()

    init {
        fetchDetails()
    }

    private fun fetchDetails() {
        viewModelScope.launch {
            _collectionsState.value = UiState.Loading
            delay(800) // Simular petición a Use Case / Repositorio
            try {
                _collectionsState.value = UiState.Success(CollectionMockData.collections)
            } catch (e: Exception) {
                _collectionsState.value = UiState.Error(e.message ?: "Error desconocido")
            }
        }
    }
}

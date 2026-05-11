package com.collection_app.ui.jmccobros.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.collection_app.ui.common.UiState
import com.collection_app.ui.mock.JMCCobroCollectionMockData
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class JMCCobroDetailViewModel : ViewModel() {

    private val _collectionsState = MutableStateFlow<UiState<List<JMCCobroCollectionMock>>>(UiState.Loading)
    val collectionsState: StateFlow<UiState<List<JMCCobroCollectionMock>>> = _collectionsState.asStateFlow()

    init {
        fetchDetails()
    }

    private fun fetchDetails() {
        viewModelScope.launch {
            _collectionsState.value = UiState.Loading
            delay(800)
            try {
                _collectionsState.value = UiState.Success(JMCCobroCollectionMockData.collections)
            } catch (e: Exception) {
                _collectionsState.value = UiState.Error(e.message ?: "Error desconocido")
            }
        }
    }
}

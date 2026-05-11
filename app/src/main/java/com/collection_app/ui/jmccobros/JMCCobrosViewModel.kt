package com.collection_app.ui.jmccobros

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.collection_app.ui.common.UiState
import com.collection_app.ui.mock.MockProvider
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class JMCCobrosViewModel : ViewModel() {

    private val _allItems = MutableStateFlow<List<JMCCobroMock>>(emptyList())
    private val _searchQuery = MutableStateFlow("")
    private val _isLoading = MutableStateFlow(true)
    private val _loadError = MutableStateFlow<String?>(null)

    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    val jmcCobrosState: StateFlow<UiState<List<JMCCobroMock>>> = combine(
        _isLoading,
        _loadError,
        _allItems,
        _searchQuery
    ) { loading, error, all, query ->
        when {
            loading -> UiState.Loading
            error != null -> UiState.Error(error)
            query.isBlank() -> UiState.Success(all)
            else -> UiState.Success(
                all.filter { item ->
                    item.name.contains(query, ignoreCase = true) ||
                        item.taxId.contains(query, ignoreCase = true) ||
                        item.contact.contains(query, ignoreCase = true)
                }
            )
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = UiState.Loading
    )

    init {
        loadItems()
    }

    private fun loadItems() {
        viewModelScope.launch {
            _isLoading.value = true
            delay(600)
            try {
                _allItems.value = MockProvider.jmcCobros
                _isLoading.value = false
            } catch (e: Exception) {
                _loadError.value = e.message ?: "Error al cargar JMC Cobros"
                _isLoading.value = false
            }
        }
    }

    fun onSearchQueryChanged(query: String) {
        _searchQuery.value = query
    }

    fun clearSearch() {
        _searchQuery.value = ""
    }
}

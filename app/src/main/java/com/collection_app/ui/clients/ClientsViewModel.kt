package com.collection_app.ui.clients

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.collection_app.domain.usecase.GetClientsUseCase
import com.collection_app.ui.common.UiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ClientsViewModel(
    private val getClientsUseCase: GetClientsUseCase = GetClientsUseCase()
) : ViewModel() {

    private val _allClients = MutableStateFlow<List<ClientMock>>(emptyList())
    private val _searchQuery = MutableStateFlow("")
    private val _isLoading = MutableStateFlow(true)
    private val _loadError = MutableStateFlow<String?>(null)

    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    val clientsState: StateFlow<UiState<List<ClientMock>>> = combine(
        _isLoading,
        _loadError,
        _allClients,
        _searchQuery
    ) { loading, error, all, query ->
        when {
            loading -> UiState.Loading
            error != null -> UiState.Error(error)
            query.isBlank() -> UiState.Success(all)
            else -> UiState.Success(
                all.filter { client ->
                    client.name.contains(query, ignoreCase = true) ||
                        client.taxId.contains(query, ignoreCase = true) ||
                        client.contact.contains(query, ignoreCase = true)
                }
            )
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = UiState.Loading
    )

    init {
        loadClients()
    }

    private fun loadClients() {
        viewModelScope.launch {
            _isLoading.value = true
            _loadError.value = null
            try {
                _allClients.value = getClientsUseCase()
                _isLoading.value = false
            } catch (e: Exception) {
                _loadError.value = e.message ?: "Error al cargar clientes"
                _isLoading.value = false
            }
        }
    }

    fun retry() {
        loadClients()
    }

    fun onSearchQueryChanged(query: String) {
        _searchQuery.value = query
    }

    fun clearSearch() {
        _searchQuery.value = ""
    }
}

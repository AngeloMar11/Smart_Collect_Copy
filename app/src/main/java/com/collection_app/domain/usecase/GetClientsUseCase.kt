package com.collection_app.domain.usecase

import com.collection_app.data.repository.ClientRepository
import com.collection_app.ui.clients.ClientMock

class GetClientsUseCase(
    private val repository: ClientRepository = ClientRepository()
) {
    suspend operator fun invoke(): List<ClientMock> = repository.getClients()
}

package com.collection_app.domain.usecase

import com.collection_app.data.model.JMCCobro
import com.collection_app.data.repository.JMCCobroRepository
import kotlinx.coroutines.flow.Flow

class GetJMCCobrosUseCase(private val repository: JMCCobroRepository) {
    operator fun invoke(): Flow<List<JMCCobro>> = repository.getAll()
}

class InsertJMCCobroUseCase(private val repository: JMCCobroRepository) {
    suspend operator fun invoke(jmcCobro: JMCCobro): Long = repository.insert(jmcCobro)
}

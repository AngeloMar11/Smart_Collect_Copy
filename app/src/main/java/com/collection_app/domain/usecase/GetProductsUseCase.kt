package com.collection_app.domain.usecase

import com.collection_app.data.model.Product
import com.collection_app.data.repository.ProductRepository
import kotlinx.coroutines.flow.Flow

/**
 * Caso de uso para obtener todos los productos.
 * Encapsula la lógica de negocio de obtener la lista completa de productos.
 *
 * @param repository Repositorio de productos inyectado por constructor
 */
class GetProductsUseCase(private val repository: ProductRepository) {

    /**
     * Ejecuta el caso de uso.
     *
     * @return Flow reactivo con la lista de productos
     */
    operator fun invoke(): Flow<List<Product>> = repository.getAll()
}

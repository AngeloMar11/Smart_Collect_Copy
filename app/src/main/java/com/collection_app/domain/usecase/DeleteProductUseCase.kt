package com.collection_app.domain.usecase

import com.collection_app.data.repository.ProductRepository

/**
 * Caso de uso para eliminar un producto por su ID.
 *
 * @param repository Repositorio de productos inyectado por constructor
 */
class DeleteProductUseCase(private val repository: ProductRepository) {

    /**
     * Ejecuta el caso de uso.
     *
     * @param productId ID del producto a eliminar
     * @return true si se eliminó correctamente
     */
    suspend operator fun invoke(productId: Long): Boolean {
        return repository.delete(productId)
    }
}

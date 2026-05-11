package com.collection_app.domain.usecase

import com.collection_app.data.model.Product
import com.collection_app.data.repository.ProductRepository

/**
 * Caso de uso para insertar un nuevo producto.
 * Valida los datos antes de delegar al repositorio.
 *
 * @param repository Repositorio de productos inyectado por constructor
 */
class InsertProductUseCase(private val repository: ProductRepository) {

    /**
     * Ejecuta el caso de uso.
     *
     * @param product Producto a insertar
     * @return ID del producto insertado
     * @throws IllegalArgumentException si el nombre está vacío o el precio es negativo
     */
    suspend operator fun invoke(product: Product): Long {
        require(product.nombre.isNotBlank()) { "El nombre del producto no puede estar vacío" }
        require(product.precio >= 0) { "El precio no puede ser negativo" }
        return repository.insert(product)
    }
}

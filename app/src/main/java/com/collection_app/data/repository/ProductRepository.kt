package com.collection_app.data.repository

import com.collection_app.data.model.Product
import com.collection_app.data.model.Product_
import com.collection_app.data.objectbox.ObjectBoxManager
import io.objectbox.Box
import io.objectbox.kotlin.flow
import io.objectbox.query.QueryBuilder
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext

/**
 * Repositorio para operaciones CRUD asíncronas sobre la entidad Product.
 * Todas las operaciones de I/O se ejecutan en Dispatchers.IO.
 */
class ProductRepository {

    private val box: Box<Product> = ObjectBoxManager.getStore().boxFor(Product::class.java)

    /**
     * Inserta o actualiza un producto en la base de datos.
     *
     * @param product Producto a insertar/actualizar
     * @return ID del producto insertado
     */
    suspend fun insert(product: Product): Long = withContext(Dispatchers.IO) {
        box.put(product)
    }

    /**
     * Obtiene todos los productos como un Flow reactivo.
     * Se actualiza automáticamente cuando hay cambios en la base de datos.
     *
     * @return Flow con la lista de productos ordenados por timestamp descendente
     */
    @OptIn(ExperimentalCoroutinesApi::class)
    fun getAll(): Flow<List<Product>> {
        val query = box.query()
            .orderDesc(Product_.timestamp)
            .build()
        return query.flow()
    }

    /**
     * Elimina un producto de la base de datos por su ID.
     *
     * @param productId ID del producto a eliminar
     * @return true si se eliminó correctamente
     */
    suspend fun delete(productId: Long): Boolean = withContext(Dispatchers.IO) {
        box.remove(productId)
    }

    /**
     * Elimina todos los productos de la base de datos.
     */
    suspend fun deleteAll() = withContext(Dispatchers.IO) {
        box.removeAll()
    }

    /**
     * Obtiene un producto por su ID.
     *
     * @param productId ID del producto
     * @return Producto encontrado o null
     */
    suspend fun getById(productId: Long): Product? = withContext(Dispatchers.IO) {
        box.get(productId)
    }
}

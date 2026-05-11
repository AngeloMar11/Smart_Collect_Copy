package com.collection_app.ui.product

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.collection_app.data.model.Product
import com.collection_app.data.repository.ProductRepository
import com.collection_app.domain.usecase.DeleteProductUseCase
import com.collection_app.domain.usecase.GetProductsUseCase
import com.collection_app.domain.usecase.InsertProductUseCase
import com.collection_app.ui.common.UiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch

/**
 * ViewModel para la pantalla de productos.
 * Gestiona el estado de la UI y coordina las operaciones CRUD.
 */
class ProductViewModel : ViewModel() {

    // Dependencias - inyección manual
    private val repository = ProductRepository()
    private val getProductsUseCase = GetProductsUseCase(repository)
    private val insertProductUseCase = InsertProductUseCase(repository)
    private val deleteProductUseCase = DeleteProductUseCase(repository)

    // Estado de la lista de productos
    private val _productsState = MutableStateFlow<UiState<List<Product>>>(UiState.Loading)
    val productsState: StateFlow<UiState<List<Product>>> = _productsState.asStateFlow()

    // Estado de operaciones individuales (insertar/eliminar)
    private val _operationState = MutableStateFlow<UiState<String>?>(null)
    val operationState: StateFlow<UiState<String>?> = _operationState.asStateFlow()

    init {
        loadProducts()
    }

    /**
     * Carga la lista de productos de forma reactiva.
     * Se actualiza automáticamente cuando hay cambios en la base de datos.
     */
    fun loadProducts() {
        viewModelScope.launch {
            _productsState.value = UiState.Loading
            try {
                getProductsUseCase()
                    .catch { e ->
                        _productsState.value = UiState.Error(
                            e.message ?: "Error desconocido al cargar productos"
                        )
                    }
                    .collect { products ->
                        _productsState.value = UiState.Success(products)
                    }
            } catch (e: Exception) {
                _productsState.value = UiState.Error(
                    e.message ?: "Error desconocido al cargar productos"
                )
            }
        }
    }

    /**
     * Inserta un nuevo producto con validación.
     *
     * @param nombre Nombre del producto
     * @param precio Precio del producto
     */
    fun insertProduct(nombre: String, precio: Double) {
        viewModelScope.launch {
            _operationState.value = UiState.Loading
            try {
                val product = Product(
                    nombre = nombre,
                    precio = precio
                )
                insertProductUseCase(product)
                _operationState.value = UiState.Success("Producto agregado correctamente")
            } catch (e: IllegalArgumentException) {
                _operationState.value = UiState.Error(e.message ?: "Datos inválidos")
            } catch (e: Exception) {
                _operationState.value = UiState.Error(
                    e.message ?: "Error al insertar producto"
                )
            }
        }
    }

    /**
     * Elimina un producto por su ID.
     *
     * @param productId ID del producto a eliminar
     */
    fun deleteProduct(productId: Long) {
        viewModelScope.launch {
            try {
                val deleted = deleteProductUseCase(productId)
                if (deleted) {
                    _operationState.value = UiState.Success("Producto eliminado")
                } else {
                    _operationState.value = UiState.Error("No se pudo eliminar el producto")
                }
            } catch (e: Exception) {
                _operationState.value = UiState.Error(
                    e.message ?: "Error al eliminar producto"
                )
            }
        }
    }

    /**
     * Limpia el estado de operación después de mostrar un mensaje.
     */
    fun clearOperationState() {
        _operationState.value = null
    }
}

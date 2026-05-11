package com.collection_app.ui.product

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import com.collection_app.data.model.Product
import com.collection_app.databinding.DialogAddProductBinding
import com.collection_app.databinding.FragmentProductListBinding
import com.collection_app.ui.common.UiState
import com.collection_app.utils.showToast
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import kotlinx.coroutines.launch

/**
 * Fragmento principal que muestra la lista de productos.
 * Observa el estado del ViewModel y actualiza la UI de forma reactiva.
 */
class ProductFragment : Fragment() {

    private var _binding: FragmentProductListBinding? = null
    private val binding get() = _binding!!

    private val viewModel: ProductViewModel by viewModels()
    private lateinit var productAdapter: ProductAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentProductListBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupRecyclerView()
        setupFab()
        observeState()
    }

    /**
     * Configura el RecyclerView con el adaptador y layout manager.
     */
    private fun setupRecyclerView() {
        productAdapter = ProductAdapter { product ->
            mostrarDialogoConfirmacionEliminar(product)
        }
        binding.rvProducts.apply {
            adapter = productAdapter
            layoutManager = LinearLayoutManager(requireContext())
            setHasFixedSize(true)
        }
    }

    /**
     * Configura el FloatingActionButton para agregar productos.
     */
    private fun setupFab() {
        binding.fabAddProduct.setOnClickListener {
            mostrarDialogoAgregarProducto()
        }
    }

    /**
     * Observa los estados del ViewModel y actualiza la UI.
     */
    private fun observeState() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                // Observar estado de la lista de productos
                launch {
                    viewModel.productsState.collect { state ->
                        when (state) {
                            is UiState.Loading -> mostrarLoading()
                            is UiState.Success -> mostrarProductos(state.data)
                            is UiState.Error -> mostrarError(state.message)
                        }
                    }
                }

                // Observar estado de operaciones
                launch {
                    viewModel.operationState.collect { state ->
                        when (state) {
                            is UiState.Success -> {
                                requireContext().showToast(state.data)
                                viewModel.clearOperationState()
                            }
                            is UiState.Error -> {
                                requireContext().showToast(state.message)
                                viewModel.clearOperationState()
                            }
                            else -> { /* No action needed */ }
                        }
                    }
                }
            }
        }
    }

    /**
     * Muestra el indicador de carga.
     */
    private fun mostrarLoading() {
        binding.apply {
            progressBar.visibility = View.VISIBLE
            rvProducts.visibility = View.GONE
            tvEmptyState.visibility = View.GONE
            tvError.visibility = View.GONE
        }
    }

    /**
     * Muestra la lista de productos o el estado vacío.
     */
    private fun mostrarProductos(products: List<Product>) {
        binding.apply {
            progressBar.visibility = View.GONE
            tvError.visibility = View.GONE

            if (products.isEmpty()) {
                rvProducts.visibility = View.GONE
                tvEmptyState.visibility = View.VISIBLE
            } else {
                rvProducts.visibility = View.VISIBLE
                tvEmptyState.visibility = View.GONE
                productAdapter.submitList(products)
            }
        }
    }

    /**
     * Muestra el mensaje de error.
     */
    private fun mostrarError(message: String) {
        binding.apply {
            progressBar.visibility = View.GONE
            rvProducts.visibility = View.GONE
            tvEmptyState.visibility = View.GONE
            tvError.visibility = View.VISIBLE
            tvError.text = message
        }
    }

    /**
     * Muestra un diálogo Material Design para agregar un nuevo producto.
     */
    private fun mostrarDialogoAgregarProducto() {
        val dialogBinding = DialogAddProductBinding.inflate(layoutInflater)

        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Agregar Producto")
            .setView(dialogBinding.root)
            .setPositiveButton("Guardar") { _, _ ->
                val nombre = dialogBinding.etProductName.text.toString().trim()
                val precioText = dialogBinding.etProductPrice.text.toString().trim()

                if (nombre.isNotBlank() && precioText.isNotBlank()) {
                    val precio = precioText.toDoubleOrNull() ?: 0.0
                    viewModel.insertProduct(nombre, precio)
                } else {
                    requireContext().showToast("Por favor, completa todos los campos")
                }
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }

    /**
     * Muestra un diálogo de confirmación para eliminar un producto.
     */
    private fun mostrarDialogoConfirmacionEliminar(product: Product) {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Eliminar Producto")
            .setMessage("¿Estás seguro de que deseas eliminar \"${product.nombre}\"?")
            .setPositiveButton("Eliminar") { _, _ ->
                viewModel.deleteProduct(product.id)
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}

package com.collection_app.ui.product

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.collection_app.data.model.Product
import com.collection_app.databinding.ItemProductBinding
import com.collection_app.utils.formatPrecio

/**
 * Adaptador de RecyclerView para la lista de productos.
 * Usa ListAdapter con DiffUtil para actualizaciones eficientes.
 *
 * @param onDeleteClick Callback cuando se presiona el botón eliminar
 */
class ProductAdapter(
    private val onDeleteClick: (Product) -> Unit
) : ListAdapter<Product, ProductAdapter.ProductViewHolder>(ProductDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ProductViewHolder {
        val binding = ItemProductBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return ProductViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ProductViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    /**
     * ViewHolder que gestiona la vista de un item de producto.
     */
    inner class ProductViewHolder(
        private val binding: ItemProductBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(product: Product) {
            binding.apply {
                tvProductName.text = product.nombre
                tvProductPrice.text = product.formatPrecio()
                btnDelete.setOnClickListener {
                    onDeleteClick(product)
                }
            }
        }
    }

    /**
     * DiffUtil.ItemCallback para comparar productos de forma eficiente.
     */
    class ProductDiffCallback : DiffUtil.ItemCallback<Product>() {
        override fun areItemsTheSame(oldItem: Product, newItem: Product): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: Product, newItem: Product): Boolean {
            return oldItem == newItem
        }
    }
}

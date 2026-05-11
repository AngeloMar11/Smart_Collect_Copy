package com.collection_app.ui.clients.detail

import android.content.res.ColorStateList
import android.graphics.Typeface
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.collection_app.R
import com.collection_app.databinding.ItemCobranzaBinding

class CollectionAdapter(
    private val onItemClick: (CollectionMock) -> Unit
) : ListAdapter<CollectionMock, CollectionAdapter.CollectionViewHolder>(DiffCallback) {

    inner class CollectionViewHolder(private val binding: ItemCobranzaBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(item: CollectionMock) {
            val context = binding.root.context

            // Textos y colores base
            binding.tvTitle.text = item.title
            binding.ivIcon.setImageResource(item.iconRes)

            // Colorear el icono y su fondo
            val iconTintColor = ContextCompat.getColor(context, item.iconTint)
            val bgTintColor = ContextCompat.getColor(context, item.bgTint)

            binding.ivIcon.imageTintList = ColorStateList.valueOf(iconTintColor)
            binding.flIconBg.backgroundTintList = ColorStateList.valueOf(bgTintColor)

            // Dinamizar lista de totales
            binding.llTotales.removeAllViews()
            item.amounts.forEach { amount ->
                val tvTotal = TextView(context).apply {
                    layoutParams = LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.WRAP_CONTENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                    ).apply {
                        topMargin = if (binding.llTotales.childCount > 0) 4 else 0
                    }
                    text = "Total (${amount.currency}): ${amount.formattedAmount}"
                    setTextColor(ContextCompat.getColor(context, R.color.ficha_link_text))
                    textSize = 13f
                    typeface = Typeface.create("sans-serif", Typeface.NORMAL)
                }
                binding.llTotales.addView(tvTotal)
            }

            // Listener para abrir el BottomSheet
            binding.root.setOnClickListener {
                onItemClick(item)
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CollectionViewHolder {
        val binding = ItemCobranzaBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return CollectionViewHolder(binding)
    }

    override fun onBindViewHolder(holder: CollectionViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    companion object {
        private val DiffCallback = object : DiffUtil.ItemCallback<CollectionMock>() {
            override fun areItemsTheSame(oldItem: CollectionMock, newItem: CollectionMock): Boolean {
                return oldItem.id == newItem.id
            }

            override fun areContentsTheSame(oldItem: CollectionMock, newItem: CollectionMock): Boolean {
                return oldItem == newItem
            }
        }
    }
}

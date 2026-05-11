package com.collection_app.ui.payments

import android.content.res.ColorStateList
import android.graphics.Color
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.collection_app.R
import com.collection_app.databinding.ItemPagoAgregadoBinding
import java.text.NumberFormat
import java.util.Locale

class AddedPaymentAdapter(
    private val onEditClick: (AddedPayment) -> Unit,
    private val onDeleteClick: (String) -> Unit
) : ListAdapter<AddedPayment, AddedPaymentAdapter.ViewHolder>(DiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemPagoAgregadoBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class ViewHolder(private val binding: ItemPagoAgregadoBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(item: AddedPayment) {
            val format = NumberFormat.getCurrencyInstance(Locale.US)

            binding.tvMetodo.text = item.type.name
            binding.tvMonto.text = "${format.format(item.amount).replace("$", "$ ")} USD"

            // Style Icon
            when (item.type) {
                is PaymentMethodType.Efectivo -> {
                    binding.ivIcon.setImageResource(R.drawable.ic_cash)
                    binding.ivIcon.setColorFilter(Color.parseColor("#10B981"))
                    binding.flIconBg.backgroundTintList = ColorStateList.valueOf(Color.parseColor("#DCFCE7"))
                }
                is PaymentMethodType.Cheque -> {
                    binding.ivIcon.setImageResource(R.drawable.ic_cheque)
                    binding.ivIcon.setColorFilter(ContextCompat.getColor(itemView.context, R.color.ficha_tab_selected))
                    binding.flIconBg.backgroundTintList = ColorStateList.valueOf(Color.parseColor("#E0E7FF"))
                }
                else -> {
                    // Fallback
                    binding.ivIcon.setImageResource(R.drawable.ic_cash)
                }
            }

            binding.btnEdit.setOnClickListener { onEditClick(item) }
            binding.btnDelete.setOnClickListener { onDeleteClick(item.id) }
        }
    }

    class DiffCallback : DiffUtil.ItemCallback<AddedPayment>() {
        override fun areItemsTheSame(oldItem: AddedPayment, newItem: AddedPayment): Boolean {
            return oldItem.id == newItem.id
        }
        override fun areContentsTheSame(oldItem: AddedPayment, newItem: AddedPayment): Boolean {
            return oldItem == newItem
        }
    }
}

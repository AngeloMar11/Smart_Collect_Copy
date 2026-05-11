package com.collection_app.ui.promissorynotes

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.collection_app.data.model.PromissoryNote
import com.collection_app.databinding.ItemAcusePagareBinding
import java.text.NumberFormat
import java.util.Locale

class PromissoryNoteAdapter(
    private val onReturnClick: (PromissoryNote) -> Unit
) : ListAdapter<PromissoryNote, PromissoryNoteAdapter.NoteViewHolder>(NoteDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): NoteViewHolder {
        val binding = ItemAcusePagareBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return NoteViewHolder(binding)
    }

    override fun onBindViewHolder(holder: NoteViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class NoteViewHolder(
        private val binding: ItemAcusePagareBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(note: PromissoryNote) {
            binding.apply {
                tvDestinatario.text = note.recipient
                tvEmpresa.text = note.company
                tvNoAcuse.text = note.code
                tvFecha.text = note.date.toString()
                tvCantidad.text = "${note.quantity} pagarés"

                // Formatear a moneda (ej: $15,400.00)
                val format = NumberFormat.getCurrencyInstance(Locale("es", "MX"))
                tvMontoAsignado.text = format.format(note.assignedAmount)

                btnDevolver.setOnClickListener {
                    onReturnClick(note)
                }
            }
        }
    }
}

class NoteDiffCallback : DiffUtil.ItemCallback<PromissoryNote>() {
    override fun areItemsTheSame(oldItem: PromissoryNote, newItem: PromissoryNote): Boolean {
        return oldItem.id == newItem.id
    }

    override fun areContentsTheSame(oldItem: PromissoryNote, newItem: PromissoryNote): Boolean {
        return oldItem == newItem
    }
}

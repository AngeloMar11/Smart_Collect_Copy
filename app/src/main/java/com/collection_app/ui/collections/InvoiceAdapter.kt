package com.collection_app.ui.collections

import android.content.res.ColorStateList
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.collection_app.R
import com.collection_app.databinding.ItemFacturaBinding
import com.collection_app.utils.toCurrency

class InvoiceAdapter(
    private val onCheckChanged: (String, Boolean) -> Unit,
    private val onEditClick: (String) -> Unit,
    private val onCancelEdit: (String) -> Unit,
    private val onSaveEdit: (String, Double, Double, Int?) -> Unit,
    private val onCreditNoteClick: (String, Int?) -> Unit
) : ListAdapter<InvoiceUiModel, InvoiceAdapter.InvoiceViewHolder>(InvoiceDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): InvoiceViewHolder {
        val binding = ItemFacturaBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return InvoiceViewHolder(binding)
    }

    override fun onBindViewHolder(holder: InvoiceViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class InvoiceViewHolder(private val binding: ItemFacturaBinding) : RecyclerView.ViewHolder(binding.root) {

        fun bind(invoice: InvoiceUiModel) {
            // Header Content
            binding.tvFacturaNumero.text = invoice.number

            // Type Styling (Blue for Venta, Orange for Cargo)
            val isCargo = invoice.documentType.contains("Cargo", ignoreCase = true)
            val iconBgColor = ContextCompat.getColor(
                itemView.context,
                if (isCargo) R.color.factura_icon_bg_orange else R.color.factura_icon_bg_blue
            )
            val iconTintColor = ContextCompat.getColor(
                itemView.context,
                if (isCargo) R.color.factura_icon_orange else R.color.factura_icon_blue
            )

            binding.flIconBg.backgroundTintList = ColorStateList.valueOf(iconBgColor)
            binding.ivIcon.setColorFilter(iconTintColor)

            // Checkbox State without triggering listener
            binding.cbFactura.setOnCheckedChangeListener(null)
            binding.cbFactura.isChecked = invoice.isChecked

            // Selected outline effect
            if (invoice.isChecked) {
                binding.cardFactura.setCardBackgroundColor(ContextCompat.getColor(itemView.context, R.color.factura_card_selected))
                binding.cardFactura.strokeColor = ContextCompat.getColor(itemView.context, R.color.factura_card_stroke_selected)
            } else {
                binding.cardFactura.setCardBackgroundColor(ContextCompat.getColor(itemView.context, R.color.factura_card_unselected))
                binding.cardFactura.strokeColor = ContextCompat.getColor(itemView.context, R.color.card_stroke)
            }

            binding.cbFactura.setOnCheckedChangeListener { _, isChecked ->
                onCheckChanged(invoice.id, isChecked)
            }

            // Body
            binding.tvVencimiento.text = invoice.dueDate
            binding.tvTipoDocumento.text = invoice.documentType
            binding.tvObservaciones.text = invoice.notes
            binding.tvPartida.text = invoice.batch

            // Editing State Toggle
            if (invoice.isEditing) {
                binding.clNormalBottom.visibility = View.GONE
                binding.llEditBottom.visibility = View.VISIBLE

                // Pre-fill edits if available
                binding.etMonto.setText((invoice.editAmountDue ?: invoice.totalDue).toString())
                binding.etInteres.setText((invoice.editInterestDue ?: 0.0).toString())

                val ncText = if (invoice.editCreditNotePct != null) {
                    "${invoice.editCreditNotePct}% NOTA CRÉDITO"
                } else {
                    itemView.context.getString(R.string.pago_facturas_btn_nota_credito).replace("%%", "%")
                }
                binding.btnNotaCredito.text = ncText

            } else {
                binding.clNormalBottom.visibility = View.VISIBLE
                binding.llEditBottom.visibility = View.GONE

                val displayAmount = if (invoice.editAmountDue != null) {
                    val base = invoice.editAmountDue ?: 0.0
                    val interest = invoice.editInterestDue ?: 0.0
                    var sum = base + interest
                    if (invoice.editCreditNotePct != null) {
                        sum -= sum * (invoice.editCreditNotePct!! / 100.0)
                    }
                    sum
                } else {
                    invoice.totalDue
                }

                binding.tvTotalPagar.text = displayAmount.toCurrency()
            }

            // Click Listeners
            binding.btnEditar.setOnClickListener { onEditClick(invoice.id) }
            binding.btnCancelarEdit.setOnClickListener { onCancelEdit(invoice.id) }
            binding.btnGuardarEdit.setOnClickListener {
                val m = binding.etMonto.text.toString().toDoubleOrNull() ?: invoice.totalDue
                val i = binding.etInteres.text.toString().toDoubleOrNull() ?: 0.0
                onSaveEdit(invoice.id, m, i, invoice.editCreditNotePct)
            }

            binding.btnNotaCredito.setOnClickListener {
                onCreditNoteClick(invoice.id, invoice.editCreditNotePct)
            }
        }
    }
}

class InvoiceDiffCallback : DiffUtil.ItemCallback<InvoiceUiModel>() {
    override fun areItemsTheSame(oldItem: InvoiceUiModel, newItem: InvoiceUiModel): Boolean {
        return oldItem.id == newItem.id
    }

    override fun areContentsTheSame(oldItem: InvoiceUiModel, newItem: InvoiceUiModel): Boolean {
        return oldItem == newItem
    }
}

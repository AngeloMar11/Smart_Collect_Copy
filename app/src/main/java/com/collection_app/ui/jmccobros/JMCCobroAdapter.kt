package com.collection_app.ui.jmccobros

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import coil.load
import coil.transform.RoundedCornersTransformation
import com.collection_app.R
import com.google.android.material.button.MaterialButton

class JMCCobroAdapter(
    private var jmcCobros: List<JMCCobroMock>,
    private val onViewDetailClick: (JMCCobroMock) -> Unit,
    private val onCallClick: (JMCCobroMock) -> Unit
) : RecyclerView.Adapter<JMCCobroAdapter.JMCCobroViewHolder>() {

    inner class JMCCobroViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val ivClientePhoto: ImageView = itemView.findViewById(R.id.ivClientePhoto)
        val tvClienteNombre: TextView = itemView.findViewById(R.id.tvClienteNombre)
        val tvClienteNit: TextView = itemView.findViewById(R.id.tvClienteNit)
        val tvClienteContacto: TextView = itemView.findViewById(R.id.tvClienteContacto)
        val btnVerDetalles: MaterialButton = itemView.findViewById(R.id.btnVerDetalles)
        val btnLlamar: ImageView = itemView.findViewById(R.id.btnLlamar)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): JMCCobroViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_jmc_cobro, parent, false)
        return JMCCobroViewHolder(view)
    }

    override fun onBindViewHolder(holder: JMCCobroViewHolder, position: Int) {
        val item = jmcCobros[position]

        holder.tvClienteNombre.text = item.name
        holder.tvClienteNit.text = "NIT: ${item.taxId}"
        holder.tvClienteContacto.text = item.contact

        holder.ivClientePhoto.load(item.imageUrl) {
            crossfade(true)
            placeholder(R.drawable.ic_industrial)
            error(R.drawable.ic_industrial)
            transformations(RoundedCornersTransformation(16f))
        }

        holder.btnVerDetalles.setOnClickListener { onViewDetailClick(item) }
        holder.btnLlamar.setOnClickListener { onCallClick(item) }
    }

    override fun getItemCount(): Int = jmcCobros.size

    fun updateItems(newList: List<JMCCobroMock>) {
        jmcCobros = newList
        notifyDataSetChanged()
    }
}

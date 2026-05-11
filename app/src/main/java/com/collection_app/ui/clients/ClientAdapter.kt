package com.collection_app.ui.clients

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

/**
 * Adapter para la lista de clientes.
 * Usa Coil para cargar imágenes desde URLs.
 */
class ClientAdapter(
    private var clients: List<ClientMock>,
    private val onViewDetailClick: (ClientMock) -> Unit,
    private val onCallClick: (ClientMock) -> Unit
) : RecyclerView.Adapter<ClientAdapter.ClientViewHolder>() {

    inner class ClientViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val ivClientePhoto: ImageView = itemView.findViewById(R.id.ivClientePhoto)
        val tvClienteNombre: TextView = itemView.findViewById(R.id.tvClienteNombre)
        val tvClienteNit: TextView = itemView.findViewById(R.id.tvClienteNit)
        val tvClienteContacto: TextView = itemView.findViewById(R.id.tvClienteContacto)
        val btnVerDetalles: MaterialButton = itemView.findViewById(R.id.btnVerDetalles)
        val btnLlamar: ImageView = itemView.findViewById(R.id.btnLlamar)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ClientViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_cliente, parent, false)
        return ClientViewHolder(view)
    }

    override fun onBindViewHolder(holder: ClientViewHolder, position: Int) {
        val client = clients[position]

        holder.tvClienteNombre.text = client.name
        holder.tvClienteNit.text = "NIT: ${client.taxId}"
        holder.tvClienteContacto.text = client.contact

        holder.ivClientePhoto.load(client.imageUrl) {
            crossfade(true)
            placeholder(R.drawable.ic_industrial)
            error(R.drawable.ic_industrial)
            transformations(RoundedCornersTransformation(16f))
        }

        holder.btnVerDetalles.setOnClickListener { onViewDetailClick(client) }
        holder.btnLlamar.setOnClickListener { onCallClick(client) }
    }

    override fun getItemCount(): Int = clients.size

    fun updateClients(newList: List<ClientMock>) {
        clients = newList
        notifyDataSetChanged()
    }
}
